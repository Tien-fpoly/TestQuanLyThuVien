package DAO;

import java.time.LocalDate;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import Model.CartItem;
import Model.DocGia;
import Model.DonHangCho;
import Model.HoaDon;
import Model.HoaDonChiTiet;
import Model.HoaDonChiTietId;
import Model.LichSuVi;
import Model.NhanVien;
import Model.Sach;
import Utils.JpaUtils;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import org.json.JSONArray;
import org.json.JSONObject;

public class HoaDonDAO extends BaseDAO<HoaDon, String> {

    public HoaDonDAO() {
        super(HoaDon.class);
    }

    // ==========================
    // Thanh toán giỏ hàng:
    // tạo HoaDon + toàn bộ HoaDonChiTiet + trừ tồn kho Sach
    // trong CÙNG 1 transaction (atomic)
    // ==========================
    public String checkout(String maDG, List<CartItem> cartItems,
            String hoTenNguoiNhan, String soDienThoai, String diaChiNhan, String phuongThucThanhToan) {

        EntityManager em = JpaUtils.getEntityManager();
        EntityTransaction trans = em.getTransaction();

        try {

            trans.begin();

            DocGia docGia = em.find(DocGia.class, maDG);

            if (docGia == null) {
                throw new IllegalStateException("Không tìm thấy độc giả!");
            }

            // Bước 1: kiểm tra tồn kho TRƯỚC khi trừ, tránh trừ dở dang
            for (CartItem item : cartItems) {

                Sach sach = em.find(Sach.class, item.getSach().getMaSach());

                if (sach == null) {
                    throw new IllegalStateException("Sách không tồn tại: " + item.getSach().getMaSach());
                }

                if (sach.getSoLuong() < item.getSoLuong()) {
                    throw new IllegalStateException(
                            "Sách \"" + sach.getTenSach() + "\" chỉ còn " + sach.getSoLuong() + " quyển!");
                }

            }

            // Nếu thanh toán bằng ví: kiểm tra đủ số dư TRƯỚC khi tạo đơn
            // (trừ tiền thật sự thực hiện sau khi tính xong tổng tiền bên dưới)
            if ("Ví điện tử".equals(phuongThucThanhToan)) {

                BigDecimal tongTamTinh = BigDecimal.ZERO;
                for (CartItem item : cartItems) {
                    tongTamTinh = tongTamTinh.add(
                            item.getSach().getDonGia().multiply(BigDecimal.valueOf(item.getSoLuong())));
                }

                BigDecimal soDuHienTai = docGia.getSoDuVi() != null ? docGia.getSoDuVi() : BigDecimal.ZERO;

                if (soDuHienTai.compareTo(tongTamTinh) < 0) {
                    throw new IllegalStateException(
                            "Số dư ví không đủ! Ví hiện có " + soDuHienTai + " VNĐ, cần " + tongTamTinh + " VNĐ.");
                }

            }

            // Bước 2: tạo hóa đơn
            String maHoaDon = "HD" + UUID.randomUUID().toString().substring(0, 10).toUpperCase();

            HoaDon hoaDon = new HoaDon();
            hoaDon.setMaHoaDon(maHoaDon);
            hoaDon.setNgayLap(LocalDate.now());
            hoaDon.setDocGia(docGia);
            hoaDon.setNhanVien(null); // độc giả tự đặt online, chưa có nhân viên xử lý
            hoaDon.setTenNguoiNhan(hoTenNguoiNhan);
            hoaDon.setSoDienThoai(soDienThoai);
            hoaDon.setDiaChi(diaChiNhan);
            hoaDon.setTrangThai("Chờ xác nhận"); // chờ thủ thư duyệt đơn
            hoaDon.setPhuongThucThanhToan(phuongThucThanhToan);

            em.persist(hoaDon);

            BigDecimal tongTien = BigDecimal.ZERO;

            // Bước 3: tạo chi tiết hóa đơn + trừ tồn kho
            for (CartItem item : cartItems) {

                Sach sach = em.find(Sach.class, item.getSach().getMaSach());

                sach.setSoLuong(sach.getSoLuong() - item.getSoLuong());

                HoaDonChiTietId id = new HoaDonChiTietId(maHoaDon, sach.getMaSach());
                HoaDonChiTiet chiTiet = new HoaDonChiTiet(id, hoaDon, sach, item.getSoLuong(), sach.getDonGia());
                chiTiet.setPhuongThucThanhToan(phuongThucThanhToan);

                em.persist(chiTiet);

                tongTien = tongTien.add(sach.getDonGia().multiply(BigDecimal.valueOf(item.getSoLuong())));

            }

            hoaDon.setTongTien(tongTien);

            // Trừ ví ngay lúc đặt hàng nếu thanh toán bằng ví (đã kiểm tra
            // đủ số dư ở trên)
            if ("Ví điện tử".equals(phuongThucThanhToan)) {

                BigDecimal soDuHienTai = docGia.getSoDuVi() != null ? docGia.getSoDuVi() : BigDecimal.ZERO;
                docGia.setSoDuVi(soDuHienTai.subtract(tongTien));
                em.merge(docGia);

                LichSuVi lichSu = new LichSuVi(docGia, tongTien.negate(), "Thanh toán bằng ví", maHoaDon);
                em.persist(lichSu);

            }

            trans.commit();

            return maHoaDon;

        } catch (Exception e) {

            if (trans.isActive()) {
                trans.rollback();
            }

            throw new RuntimeException(e.getMessage(), e);

        } finally {

            em.close();

        }

    }

    // ==========================
    // Sau khi SePay webhook xác nhận thanh toán thành công: parse lại giỏ
    // hàng đã lưu tạm trong DonHangCho (JSON) rồi tạo HoaDon thật, dùng
    // lại đúng logic checkout() ở trên (trừ tồn kho, tạo chi tiết...).
    // ==========================
    public String taoHoaDonTuDonHangCho(DonHangCho donHangCho) {

        try {
            JSONArray arr = new JSONArray(donHangCho.getNoiDungGioHang());
            List<CartItem> cartItems = new java.util.ArrayList<>();

            SachDAO sachDAO = new SachDAO();

            for (int i = 0; i < arr.length(); i++) {
                JSONObject obj = arr.getJSONObject(i);
                String maSach = obj.getString("maSach");
                int soLuong = obj.getInt("soLuong");

                Sach sach = sachDAO.findById(maSach);
                if (sach == null) {
                    throw new IllegalStateException("Sách không tồn tại: " + maSach);
                }

                cartItems.add(new CartItem(sach, soLuong));
            }

            return checkout(donHangCho.getMaDG(), cartItems,
                    donHangCho.getTenNguoiNhan(), donHangCho.getSoDienThoai(), donHangCho.getDiaChi(),
                    "Chuyển khoản");

        } catch (Exception e) {
            throw new RuntimeException("Lỗi tạo hóa đơn từ đơn hàng chờ SePay: " + e.getMessage(), e);
        }

    }

    @Override
    public List<HoaDon> findByName(String keyword) {

        EntityManager em = JpaUtils.getEntityManager();

        try {

            String jpql = "SELECT h FROM HoaDon h WHERE h.maHoaDon LIKE :keyword";

            return em.createQuery(jpql, HoaDon.class)
                    .setParameter("keyword", "%" + keyword + "%")
                    .getResultList();

        } finally {
            em.close();
        }

    }

    public List<HoaDon> findByDocGia(String maDG) {

        EntityManager em = JpaUtils.getEntityManager();

        try {

            String jpql = "SELECT h FROM HoaDon h WHERE h.docGia.maDG = :maDG";

            return em.createQuery(jpql, HoaDon.class)
                    .setParameter("maDG", maDG)
                    .getResultList();

        } finally {
            em.close();
        }

    }

    public List<HoaDon> findByNhanVien(String maNV) {

        EntityManager em = JpaUtils.getEntityManager();

        try {

            String jpql = "SELECT h FROM HoaDon h WHERE h.nhanVien.maNV = :maNV";

            return em.createQuery(jpql, HoaDon.class)
                    .setParameter("maNV", maNV)
                    .getResultList();

        } finally {
            em.close();
        }

    }

    public List<HoaDon> findByNgayLap(LocalDate ngayLap) {

        EntityManager em = JpaUtils.getEntityManager();

        try {

            String jpql = "SELECT h FROM HoaDon h WHERE h.ngayLap = :ngay";

            return em.createQuery(jpql, HoaDon.class)
                    .setParameter("ngay", ngayLap)
                    .getResultList();

        } finally {
            em.close();
        }

    }

    // ==========================
    // Các hàm bên dưới JOIN FETCH sẵn docGia/nhanVien
    // để JSP đọc được hoaDon.docGia.tenDG, hoaDon.nhanVien.tenNV
    // mà không bị LazyInitializationException (vì EntityManager đã đóng)
    // ==========================

    public List<HoaDon> loadAllWithDetails() {

        EntityManager em = JpaUtils.getEntityManager();

        try {

            String jpql = "SELECT h FROM HoaDon h "
                    + "LEFT JOIN FETCH h.docGia "
                    + "LEFT JOIN FETCH h.nhanVien "
                    + "ORDER BY h.ngayLap DESC";

            return em.createQuery(jpql, HoaDon.class).getResultList();

        } finally {
            em.close();
        }

    }

    public List<HoaDon> searchWithDetails(String keyword) {

        EntityManager em = JpaUtils.getEntityManager();

        try {

            String jpql = "SELECT h FROM HoaDon h "
                    + "LEFT JOIN FETCH h.docGia "
                    + "LEFT JOIN FETCH h.nhanVien "
                    + "WHERE h.maHoaDon LIKE :keyword "
                    + "ORDER BY h.ngayLap DESC";

            return em.createQuery(jpql, HoaDon.class)
                    .setParameter("keyword", "%" + keyword + "%")
                    .getResultList();

        } finally {
            em.close();
        }

    }

    public HoaDon findByIdWithDetails(String maHoaDon) {

        EntityManager em = JpaUtils.getEntityManager();

        try {

            String jpql = "SELECT h FROM HoaDon h "
                    + "LEFT JOIN FETCH h.docGia "
                    + "LEFT JOIN FETCH h.nhanVien "
                    + "WHERE h.maHoaDon = :maHoaDon";

            List<HoaDon> list = em.createQuery(jpql, HoaDon.class)
                    .setParameter("maHoaDon", maHoaDon)
                    .getResultList();

            return list.isEmpty() ? null : list.get(0);

        } finally {
            em.close();
        }

    }

    public List<HoaDon> findByDocGiaWithDetails(String maDG) {

        EntityManager em = JpaUtils.getEntityManager();

        try {

            String jpql = "SELECT h FROM HoaDon h "
                    + "LEFT JOIN FETCH h.nhanVien "
                    + "WHERE h.docGia.maDG = :maDG "
                    + "ORDER BY h.ngayLap DESC";

            return em.createQuery(jpql, HoaDon.class)
                    .setParameter("maDG", maDG)
                    .getResultList();

        } finally {
            em.close();
        }

    }
    
 // Độc giả tự xác nhận đã nhận hàng + đã thanh toán tiền mặt.
    // Chỉ cho phép khi: hóa đơn thuộc đúng độc giả đang đăng nhập, và đang ở
    // trạng thái "Đang giao" (shipper đã lấy hàng đi giao).
    public boolean xacNhanDaGiao(String maHoaDon, String maDG) {

        EntityManager em = JpaUtils.getEntityManager();
        EntityTransaction trans = em.getTransaction();

        try {

            trans.begin();

            HoaDon hd = em.find(HoaDon.class, maHoaDon);

            if (hd == null || hd.getDocGia() == null || !hd.getDocGia().getMaDG().equals(maDG)) {
                trans.rollback();
                return false;
            }

            if (!"Đang giao".equals(hd.getTrangThai())) {
                trans.rollback();
                return false;
            }

            hd.setTrangThai("Đã giao");
            em.merge(hd);

            trans.commit();
            return true;

        } catch (Exception e) {

            if (trans.isActive()) {
                trans.rollback();
            }
            e.printStackTrace();
            return false;

        } finally {
            em.close();
        }

    }

    // Thủ thư/admin duyệt đơn hàng. Chỉ cho phép khi đang ở "Chờ xác nhận".
    public boolean duyetDon(String maHoaDon, String maNV) {

        EntityManager em = JpaUtils.getEntityManager();
        EntityTransaction trans = em.getTransaction();

        try {

            trans.begin();

            HoaDon hd = em.find(HoaDon.class, maHoaDon);

            if (hd == null || !"Chờ xác nhận".equals(hd.getTrangThai())) {
                trans.rollback();
                return false;
            }

            hd.setTrangThai("Đã duyệt");

            if (maNV != null && hd.getNhanVien() == null) {
                NhanVien nv = em.find(NhanVien.class, maNV);
                hd.setNhanVien(nv);
            }

            em.merge(hd);

            trans.commit();
            return true;

        } catch (Exception e) {

            if (trans.isActive()) {
                trans.rollback();
            }
            e.printStackTrace();
            return false;

        } finally {
            em.close();
        }

    }

    // Thủ thư/admin đánh dấu "đã lấy hàng" khi shipper đến lấy sách.
    // Chỉ cho phép khi đang ở "Đã duyệt".
    public boolean danhDauDaLayHang(String maHoaDon) {

        EntityManager em = JpaUtils.getEntityManager();
        EntityTransaction trans = em.getTransaction();

        try {

            trans.begin();

            HoaDon hd = em.find(HoaDon.class, maHoaDon);

            if (hd == null || !"Đã duyệt".equals(hd.getTrangThai())) {
                trans.rollback();
                return false;
            }

            hd.setTrangThai("Đang giao");
            em.merge(hd);

            trans.commit();
            return true;

        } catch (Exception e) {

            if (trans.isActive()) {
                trans.rollback();
            }
            e.printStackTrace();
            return false;

        } finally {
            em.close();
        }

    }

    // Độc giả tự hủy đơn hàng của mình. Chỉ cho phép khi đơn CHƯA được giao
    // cho shipper, tức đang ở "Chờ xác nhận" hoặc "Đã duyệt".
    //
    // - Đơn "Tiền mặt": chưa thu tiền -> hủy ngay, hoàn kho ngay, không có
    //   gì để hoàn tiền.
    // - Đơn "Ví điện tử": tiền đã trừ thẳng từ ví lúc đặt hàng -> hủy ngay,
    //   hoàn kho ngay VÀ hoàn tiền lại vào ví ngay (nội bộ, không cần duyệt).
    // - Đơn "Chuyển khoản (SePay)": tiền thật đã qua ngân hàng -> KHÔNG hủy
    //   ngay, chỉ chuyển sang "Chờ duyệt hủy", chờ thủ thư xác nhận rồi mới
    //   hoàn kho + hoàn tiền vào ví (xem duyetHuyDon()).
    public boolean huyDon(String maHoaDon, String maDG, String lyDoHuy) {

        EntityManager em = JpaUtils.getEntityManager();
        EntityTransaction trans = em.getTransaction();

        try {

            trans.begin();

            HoaDon hd = em.find(HoaDon.class, maHoaDon);

            if (hd == null || hd.getDocGia() == null || !hd.getDocGia().getMaDG().equals(maDG)) {
                trans.rollback();
                return false;
            }

            String trangThai = hd.getTrangThai();
            if (!"Chờ xác nhận".equals(trangThai) && !"Đã duyệt".equals(trangThai)) {
                trans.rollback();
                return false;
            }

            boolean laChuyenKhoan = hd.getPhuongThucThanhToan() != null
                    && hd.getPhuongThucThanhToan().startsWith("Chuyển khoản");

            if (laChuyenKhoan) {
                // Chưa hoàn kho, chưa hoàn tiền - chờ thủ thư duyệt
                hd.setTrangThai("Chờ duyệt hủy");
                hd.setLyDoHuy(lyDoHuy);
                em.merge(hd);

                trans.commit();
                return true;
            }

            // Tiền mặt hoặc Ví điện tử: hủy ngay + hoàn kho ngay
            hoanKhoChoHoaDon(em, maHoaDon);

            hd.setTrangThai("Đã hủy");
            hd.setLyDoHuy(lyDoHuy);
            em.merge(hd);

            // Ví điện tử: tiền đã trừ lúc đặt hàng -> hoàn lại ngay
            if ("Ví điện tử".equals(hd.getPhuongThucThanhToan())) {

                DocGia dg = em.find(DocGia.class, maDG);
                if (dg != null) {
                    BigDecimal soDuHienTai = dg.getSoDuVi() != null ? dg.getSoDuVi() : BigDecimal.ZERO;
                    dg.setSoDuVi(soDuHienTai.add(hd.getTongTien()));
                    em.merge(dg);

                    LichSuVi lichSu = new LichSuVi(dg, hd.getTongTien(), "Hoàn tiền hủy đơn", maHoaDon);
                    em.persist(lichSu);
                }
            }

            trans.commit();
            return true;

        } catch (Exception e) {

            if (trans.isActive()) {
                trans.rollback();
            }
            e.printStackTrace();
            return false;

        } finally {
            em.close();
        }

    }

    // Thủ thư/admin duyệt yêu cầu hủy đơn CHUYỂN KHOẢN (chỉ cho phép khi
    // đang ở "Chờ duyệt hủy"). Hoàn kho + hoàn tiền vào ví độc giả, giống
    // cơ chế hoàn tiền vào "ví TikTok" chứ không hoàn thẳng về ngân hàng.
    public boolean duyetHuyDon(String maHoaDon) {

        EntityManager em = JpaUtils.getEntityManager();
        EntityTransaction trans = em.getTransaction();

        try {

            trans.begin();

            HoaDon hd = em.find(HoaDon.class, maHoaDon);

            if (hd == null || !"Chờ duyệt hủy".equals(hd.getTrangThai())) {
                trans.rollback();
                return false;
            }

            hoanKhoChoHoaDon(em, maHoaDon);

            hd.setTrangThai("Đã hủy");
            em.merge(hd);

            if (hd.getDocGia() != null && hd.getTongTien() != null) {

                DocGia dg = em.find(DocGia.class, hd.getDocGia().getMaDG());

                if (dg != null) {
                    BigDecimal soDuHienTai = dg.getSoDuVi() != null ? dg.getSoDuVi() : BigDecimal.ZERO;
                    dg.setSoDuVi(soDuHienTai.add(hd.getTongTien()));
                    em.merge(dg);

                    LichSuVi lichSu = new LichSuVi(dg, hd.getTongTien(), "Hoàn tiền hủy đơn", maHoaDon);
                    em.persist(lichSu);
                }
            }

            trans.commit();
            return true;

        } catch (Exception e) {

            if (trans.isActive()) {
                trans.rollback();
            }
            e.printStackTrace();
            return false;

        } finally {
            em.close();
        }

    }

    // Hoàn lại tồn kho cho từng sách trong 1 hóa đơn (dùng chung cho cả
    // huyDon() và duyetHuyDon()). PHẢI gọi bên trong 1 transaction đang mở.
    private void hoanKhoChoHoaDon(EntityManager em, String maHoaDon) {

        String jpql = "SELECT ct FROM HoaDonChiTiet ct WHERE ct.id.maHoaDon = :maHoaDon";
        List<HoaDonChiTiet> chiTietList = em.createQuery(jpql, HoaDonChiTiet.class)
                .setParameter("maHoaDon", maHoaDon)
                .getResultList();

        for (HoaDonChiTiet ct : chiTietList) {
            Sach sach = em.find(Sach.class, ct.getId().getMaSach());
            if (sach != null) {
                sach.setSoLuong(sach.getSoLuong() + ct.getSoLuong());
            }
        }

    }
}