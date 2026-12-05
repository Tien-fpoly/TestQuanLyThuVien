package DAO;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import Utils.JpaUtils;
import jakarta.persistence.EntityManager;

// DAO tổng hợp số liệu cho trang Thống kê (chỉ đọc, không có transaction ghi).
// Mọi số liệu đều truy vấn trực tiếp từ dữ liệu thật (CuonSach, PhieuMuon,
// HoaDon...) theo khoảng [dauThang, cuoiThang] truyền vào - không có số liệu
// giả lập, nên khi có thao tác mượn/mua/thêm sách mới thì số liệu tự cập nhật.
public class ThongKeDAO {

    // Số cuốn sách (bản in vật lý) được thêm mới trong khoảng thời gian
    public long demSachThemTrongThang(LocalDate dauThang, LocalDate cuoiThang) {

        EntityManager em = JpaUtils.getEntityManager();

        try {
            String jpql = "SELECT COUNT(c) FROM CuonSach c "
                    + "WHERE c.ngayTao BETWEEN :dau AND :cuoi";

            return em.createQuery(jpql, Long.class)
                    .setParameter("dau", dauThang)
                    .setParameter("cuoi", cuoiThang)
                    .getSingleResult();

        } finally {
            em.close();
        }
    }

    // Số cuốn sách đã được cho mượn trong khoảng thời gian
    public long demSachDaMuonTrongThang(LocalDate dauThang, LocalDate cuoiThang) {

        EntityManager em = JpaUtils.getEntityManager();

        try {
            String jpql = "SELECT COUNT(ct) FROM ChiTietPhieuMuon ct "
                    + "WHERE ct.phieuMuon.ngayMuon BETWEEN :dau AND :cuoi";

            return em.createQuery(jpql, Long.class)
                    .setParameter("dau", dauThang)
                    .setParameter("cuoi", cuoiThang)
                    .getSingleResult();

        } finally {
            em.close();
        }
    }

    // Số cuốn sách đã bán trong khoảng thời gian
    // Tính cả 2 loại hóa đơn đã hoàn tất: "Đã xác nhận" (bán tại quầy) và
    // "Đã giao" (đặt online, độc giả đã nhận hàng + thanh toán xong).
    // Lưu ý: chuỗi tiếng Việt PHẢI truyền qua setParameter, không được viết literal
    // thẳng trong JPQL - literal bị Hibernate gửi thiếu tiền tố N'' xuống SQL Server,
    // khiến ký tự có dấu bị hỏng và không bao giờ so khớp được.
    public long demSachDaBanTrongThang(LocalDate dauThang, LocalDate cuoiThang) {

        EntityManager em = JpaUtils.getEntityManager();

        try {
            String jpql = "SELECT COALESCE(SUM(ct.soLuong), 0) FROM HoaDonChiTiet ct "
                    + "WHERE ct.hoaDon.ngayLap BETWEEN :dau AND :cuoi "
                    + "AND ct.hoaDon.trangThai IN (:trangThai1, :trangThai2)";

            return em.createQuery(jpql, Long.class)
                    .setParameter("dau", dauThang)
                    .setParameter("cuoi", cuoiThang)
                    .setParameter("trangThai1", "Đã xác nhận")
                    .setParameter("trangThai2", "Đã giao")
                    .getSingleResult();

        } finally {
            em.close();
        }
    }

    // Doanh thu tổng trong khoảng thời gian
    // Tính cả 2 loại hóa đơn đã hoàn tất: "Đã xác nhận" (bán tại quầy) và
    // "Đã giao" (đặt online, độc giả đã nhận hàng + thanh toán xong).
    public BigDecimal doanhThuTrongThang(LocalDate dauThang, LocalDate cuoiThang) {

        EntityManager em = JpaUtils.getEntityManager();

        try {
            String jpql = "SELECT COALESCE(SUM(h.tongTien), 0) FROM HoaDon h "
                    + "WHERE h.ngayLap BETWEEN :dau AND :cuoi "
                    + "AND h.trangThai IN (:trangThai1, :trangThai2)";

            return em.createQuery(jpql, BigDecimal.class)
                    .setParameter("dau", dauThang)
                    .setParameter("cuoi", cuoiThang)
                    .setParameter("trangThai1", "Đã xác nhận")
                    .setParameter("trangThai2", "Đã giao")
                    .getSingleResult();

        } finally {
            em.close();
        }
    }

    // Số cuốn sách bị đánh dấu "Hỏng" trong khoảng thời gian
    public long demSachHongTrongThang(LocalDate dauThang, LocalDate cuoiThang) {

        EntityManager em = JpaUtils.getEntityManager();

        try {
            String jpql = "SELECT COUNT(c) FROM CuonSach c "
                    + "WHERE c.tinhTrang = :tinhTrang AND c.ngayCapNhat BETWEEN :dau AND :cuoi";

            return em.createQuery(jpql, Long.class)
                    .setParameter("dau", dauThang)
                    .setParameter("cuoi", cuoiThang)
                    .setParameter("tinhTrang", "Hỏng")
                    .getSingleResult();

        } finally {
            em.close();
        }
    }

    // Số cuốn sách bị đánh dấu "Mất" trong khoảng thời gian
    public long demSachMatTrongThang(LocalDate dauThang, LocalDate cuoiThang) {

        EntityManager em = JpaUtils.getEntityManager();

        try {
            String jpql = "SELECT COUNT(c) FROM CuonSach c "
                    + "WHERE c.trangThai = :trangThai AND c.ngayCapNhat BETWEEN :dau AND :cuoi";

            return em.createQuery(jpql, Long.class)
                    .setParameter("dau", dauThang)
                    .setParameter("cuoi", cuoiThang)
                    .setParameter("trangThai", "Mất")
                    .getSingleResult();

        } finally {
            em.close();
        }
    }

    // Độc giả hoạt động nhiều nhất trong tháng = tổng (số phiếu mượn + số hóa đơn)
    public DocGiaHoatDong docGiaHoatDongNhieuNhat(LocalDate dauThang, LocalDate cuoiThang) {

        EntityManager em = JpaUtils.getEntityManager();

        Map<String, DocGiaHoatDong> gop = new HashMap<>();

        try {
            String jpqlMuon = "SELECT pm.docGia.maDG, pm.docGia.tenDG, COUNT(pm) "
                    + "FROM PhieuMuon pm "
                    + "WHERE pm.ngayMuon BETWEEN :dau AND :cuoi "
                    + "GROUP BY pm.docGia.maDG, pm.docGia.tenDG";

            List<Object[]> dsMuon = em.createQuery(jpqlMuon, Object[].class)
                    .setParameter("dau", dauThang)
                    .setParameter("cuoi", cuoiThang)
                    .getResultList();

            for (Object[] row : dsMuon) {
                String maDG = (String) row[0];
                String tenDG = (String) row[1];
                long soLan = (Long) row[2];

                DocGiaHoatDong dto = gop.computeIfAbsent(maDG, k -> new DocGiaHoatDong(maDG, tenDG));
                dto.soLanMuon = soLan;
            }

            String jpqlMua = "SELECT h.docGia.maDG, h.docGia.tenDG, COUNT(h) "
                    + "FROM HoaDon h "
                    + "WHERE h.ngayLap BETWEEN :dau AND :cuoi "
                    + "AND h.docGia IS NOT NULL "
                    + "GROUP BY h.docGia.maDG, h.docGia.tenDG";

            List<Object[]> dsMua = em.createQuery(jpqlMua, Object[].class)
                    .setParameter("dau", dauThang)
                    .setParameter("cuoi", cuoiThang)
                    .getResultList();

            for (Object[] row : dsMua) {
                String maDG = (String) row[0];
                String tenDG = (String) row[1];
                long soLan = (Long) row[2];

                DocGiaHoatDong dto = gop.computeIfAbsent(maDG, k -> new DocGiaHoatDong(maDG, tenDG));
                dto.soLanMua = soLan;
            }

        } finally {
            em.close();
        }

        DocGiaHoatDong topDocGia = null;

        for (DocGiaHoatDong dto : gop.values()) {
            if (topDocGia == null || dto.getTongHoatDong() > topDocGia.getTongHoatDong()) {
                topDocGia = dto;
            }
        }

        return topDocGia;
    }

    public static class DocGiaHoatDong {

        private final String maDG;
        private final String tenDG;
        private long soLanMuon = 0;
        private long soLanMua = 0;

        public DocGiaHoatDong(String maDG, String tenDG) {
            this.maDG = maDG;
            this.tenDG = tenDG;
        }

        public String getMaDG() { return maDG; }
        public String getTenDG() { return tenDG; }
        public long getSoLanMuon() { return soLanMuon; }
        public long getSoLanMua() { return soLanMua; }
        public long getTongHoatDong() { return soLanMuon + soLanMua; }
    }
}