package DAO;

import java.time.LocalDate;
import java.util.List;

import Model.ChiTietPhieuMuon;
import Model.ChiTietPhieuMuonId;
import Model.CuonSach;
import Model.DocGia;
import Model.NhanVien;
import Model.PhieuMuon;
import Model.Sach;
import Model.YeuCauMuon;
import Utils.JpaUtils;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;

public class YeuCauMuonDAO extends BaseDAO<YeuCauMuon, String> {

	public YeuCauMuonDAO() {
		super(YeuCauMuon.class);
	}

	// Ghi đè loadAll() của BaseDAO: JOIN FETCH sẵn sach, docGia để
	// list.jsp đọc item.docGia.tenDG / item.sach.tenSach mà không bị
	// LazyInitializationException (dùng khi xem tất cả yêu cầu, không lọc trạng thái).
	@Override
	public List<YeuCauMuon> loadAll() {
		EntityManager em = JpaUtils.getEntityManager();
		try {
			String jpql = "SELECT y FROM YeuCauMuon y JOIN FETCH y.sach JOIN FETCH y.docGia";
			return em.createQuery(jpql, YeuCauMuon.class).getResultList();
		} finally {
			em.close();
		}
	}

	@Override
	public List<YeuCauMuon> findByName(String keyword) {
		EntityManager em = JpaUtils.getEntityManager();
		try {
			String jpql = "SELECT y FROM YeuCauMuon y WHERE y.maYeuCau LIKE :keyword";
			return em.createQuery(jpql, YeuCauMuon.class).setParameter("keyword", "%" + keyword + "%").getResultList();
		} finally {
			em.close();
		}
	}

	// Tìm theo độc giả
	// JOIN FETCH sach (và docGia) để cua-toi.jsp đọc item.sach.tenSach mà
	// không bị LazyInitializationException (2 quan hệ đều nullable=false nên
	// dùng JOIN FETCH thường, theo đúng convention DocGiaDAO/HinhAnhDAO).
	public List<YeuCauMuon> findByDocGia(String maDG) {
		EntityManager em = JpaUtils.getEntityManager();
		try {
			String jpql = "SELECT y FROM YeuCauMuon y JOIN FETCH y.sach JOIN FETCH y.docGia WHERE y.docGia.maDG = :maDG";
			return em.createQuery(jpql, YeuCauMuon.class).setParameter("maDG", maDG).getResultList();
		} finally {
			em.close();
		}
	}

	// Tìm theo trạng thái ("Chờ duyệt", "Đã duyệt", "Từ chối", "Đã hủy")
	// JOIN FETCH sach, docGia để list.jsp đọc item.docGia.tenDG /
	// item.sach.tenSach mà không bị LazyInitializationException.
	public List<YeuCauMuon> findByTrangThai(String trangThai) {
		EntityManager em = JpaUtils.getEntityManager();
		try {
			String jpql = "SELECT y FROM YeuCauMuon y JOIN FETCH y.sach JOIN FETCH y.docGia WHERE y.trangThai = :trangThai";
			return em.createQuery(jpql, YeuCauMuon.class).setParameter("trangThai", trangThai).getResultList();
		} finally {
			em.close();
		}
	}

	// Tìm theo sách
	public List<YeuCauMuon> findBySach(String maSach) {
		EntityManager em = JpaUtils.getEntityManager();
		try {
			String jpql = "SELECT y FROM YeuCauMuon y WHERE y.sach.maSach = :maSach";
			return em.createQuery(jpql, YeuCauMuon.class).setParameter("maSach", maSach).getResultList();
		} finally {
			em.close();
		}
	}

	// Cập nhật trạng thái + gộp ghi chú/lý do (không ghi đè ghi chú liên hệ đã có khi gửi yêu cầu)
	public boolean updateTrangThai(String maYeuCau, String trangThai, String ghiChu, boolean appendGhiChu) {
		EntityManager em = JpaUtils.getEntityManager();
		EntityTransaction trans = em.getTransaction();
		try {
			trans.begin();
			YeuCauMuon yc = em.find(YeuCauMuon.class, maYeuCau);
			if (yc == null)
				return false;
			yc.setTrangThai(trangThai);
			if (ghiChu != null && !ghiChu.trim().isEmpty()) {
				if (appendGhiChu && yc.getGhiChu() != null && !yc.getGhiChu().trim().isEmpty()) {
					yc.setGhiChu(yc.getGhiChu() + " | " + ghiChu);
				} else {
					yc.setGhiChu(ghiChu);
				}
			}
			em.merge(yc);
			trans.commit();
			return true;
		} catch (Exception e) {
			if (trans.isActive())
				trans.rollback();
			e.printStackTrace();
			return false;
		} finally {
			em.close();
		}
	}

	// Cập nhật trạng thái (dùng nội bộ)
	public boolean updateTrangThai(String maYeuCau, String trangThai, String ghiChu) {
		EntityManager em = JpaUtils.getEntityManager();
		EntityTransaction trans = em.getTransaction();
		try {
			trans.begin();
			YeuCauMuon yc = em.find(YeuCauMuon.class, maYeuCau);
			if (yc == null)
				return false;
			yc.setTrangThai(trangThai);
			if (ghiChu != null) {
				yc.setGhiChu(ghiChu);
			}
			em.merge(yc);
			trans.commit();
			return true;
		} catch (Exception e) {
			if (trans.isActive())
				trans.rollback();
			e.printStackTrace();
			return false;
		} finally {
			em.close();
		}
	}

	// Duyệt yêu cầu (thủ thư): tạo PhieuMuon + ChiTietPhieuMuon thật,
	// gán 1 cuốn sách đang "Có sẵn" và chuyển nó sang "Đang mượn".
	// maNV: mã nhân viên (thủ thư) đang thực hiện duyệt.
	public boolean duyetYeuCau(String maYeuCau, String maNV) {

		EntityManager em = JpaUtils.getEntityManager();
		EntityTransaction trans = em.getTransaction();

		try {
			trans.begin();

			YeuCauMuon yc = em.find(YeuCauMuon.class, maYeuCau);

			if (yc == null || !"Chờ duyệt".equals(yc.getTrangThai())) {
				trans.rollback();
				return false;
			}

			DocGia dgKiemTra = yc.getDocGia();

			// Kiểm tra giới hạn số sách được mượn cùng lúc (LoaiDocGia.SoSachToiDa)
			if (dgKiemTra.getLoaiDocGia() != null && dgKiemTra.getLoaiDocGia().getSoSachToiDa() != null) {
				Integer soSachToiDa = dgKiemTra.getLoaiDocGia().getSoSachToiDa();

				Long soSachDangMuon = em
						.createQuery("SELECT COUNT(ct) FROM ChiTietPhieuMuon ct "
								+ "WHERE ct.phieuMuon.docGia.maDG = :maDG AND ct.ngayTra IS NULL", Long.class)
						.setParameter("maDG", dgKiemTra.getMaDG()).getSingleResult();

				if (soSachToiDa > 0 && soSachDangMuon >= soSachToiDa) {
					trans.rollback();
					throw new DuyetYeuCauException(
							"Độc giả \"" + dgKiemTra.getTenDG() + "\" đã mượn đủ số sách tối đa (" + soSachToiDa
									+ " cuốn) cho phép theo loại độc giả, chưa thể duyệt thêm!");
				}
			}

			// Tìm 1 cuốn sách còn "Có sẵn" của đúng đầu sách được yêu cầu
			String maSach = yc.getSach().getMaSach();
			List<CuonSach> dsCuonSach = em
			        .createQuery("SELECT c FROM CuonSach c WHERE c.sach.maSach = :maSach AND c.trangThai = :trangThai",
			                CuonSach.class)
			        .setParameter("maSach", maSach)
			        .setParameter("trangThai", "Có sẵn")
			        .setMaxResults(1).getResultList();

			if (dsCuonSach.isEmpty()) {
				// Hết cuốn sách "Có sẵn" -> không thể duyệt
				trans.rollback();
				return false;
			}

			CuonSach cuonSach = dsCuonSach.get(0);
			DocGia dg = yc.getDocGia();
			NhanVien nv = em.find(NhanVien.class, maNV);

			// Số ngày mượn: ưu tiên số ngày độc giả đã yêu cầu khi gửi đơn,
			// nếu không có thì lấy theo loại độc giả (mặc định 14 nếu chưa cấu hình)
			Integer soNgay = yc.getSoNgayMuon() != null ? yc.getSoNgayMuon()
					: (dg.getLoaiDocGia() != null && dg.getLoaiDocGia().getSoNgayToiDa() != null)
							? dg.getLoaiDocGia().getSoNgayToiDa()
							: 14;

			LocalDate ngayMuon = LocalDate.now();
			LocalDate ngayHetHan = ngayMuon.plusDays(soNgay);

			// Tiền cọc = tiền cọc đã ghi trên yêu cầu (đơn giá sách lúc gửi yêu cầu),
			// nếu vì lý do gì chưa có thì lấy đơn giá sách hiện tại làm mặc định
			java.math.BigDecimal tienCoc = yc.getTienCoc() != null ? yc.getTienCoc() : yc.getSach().getDonGia();

			PhieuMuon pm = new PhieuMuon();
			pm.setSoPhieu("PM" + System.currentTimeMillis());
			pm.setNgayMuon(ngayMuon);
			pm.setNgayHetHan(ngayHetHan);
			pm.setNhanVien(nv);
			pm.setDocGia(dg);
			pm.setTienCoc(tienCoc);
			// Thanh toán tiền mặt tại quầy: thủ thư sẽ bấm "Xác nhận đã nhận cọc"
			// khi độc giả đến quầy đưa tiền, nên mặc định là "Chưa nhận cọc".
			pm.setTrangThaiCoc("Chưa nhận cọc");
			em.persist(pm);

			ChiTietPhieuMuon ct = new ChiTietPhieuMuon();
			ct.setId(new ChiTietPhieuMuonId(cuonSach.getId().getMaCuonSach(), cuonSach.getId().getMaSach(),
					pm.getSoPhieu()));
			ct.setPhieuMuon(pm);
			ct.setCuonSach(cuonSach);
			em.persist(ct);

			// Cập nhật trạng thái cuốn sách -> Đang mượn
			cuonSach.setTrangThai("Đang mượn");
			em.merge(cuonSach);

			// Đồng bộ lại Sach.SoLuong = số cuốn còn "Có sẵn" sau khi vừa cho mượn 1 cuốn,
			// để trang chi tiết sách không hiển thị sai số lượng còn khả dụng
			Sach sachEntity = em.find(Sach.class, maSach);
			long soConLai = em.createQuery(
			        "SELECT COUNT(c) FROM CuonSach c WHERE c.sach.maSach = :maSach AND c.trangThai = :trangThai",
			        Long.class)
			        .setParameter("maSach", maSach)
			        .setParameter("trangThai", "Có sẵn")
			        .getSingleResult();
			sachEntity.setSoLuong((int) soConLai);
			em.merge(sachEntity);

			// Cập nhật yêu cầu -> Đã duyệt
			yc.setTrangThai("Đã duyệt");
			em.merge(yc);

			trans.commit();
			return true;

		}

		catch (DuyetYeuCauException e) {
			if (trans.isActive())
				trans.rollback();
			throw e;
		} catch (Exception e) {
			if (trans.isActive())
				trans.rollback();
			e.printStackTrace();
			return false;
		} finally {
			em.close();
		}
	}

	// Từ chối yêu cầu (thủ thư)
	public boolean tuChoiYeuCau(String maYeuCau, String ghiChu) {
		return updateTrangThai(maYeuCau, "Từ chối", ghiChu);
	}

	// Hủy yêu cầu (độc giả tự hủy hoặc thủ thư hủy thay), kèm lý do hủy
	public boolean huyYeuCau(String maYeuCau, String lyDoHuy) {
		return updateTrangThai(maYeuCau, "Đã hủy", lyDoHuy, true);
	}

	// Đếm yêu cầu đang chờ duyệt
	public long countChoDuyet() {
		EntityManager em = JpaUtils.getEntityManager();
		try {
			return em.createQuery("SELECT COUNT(y) FROM YeuCauMuon y WHERE y.trangThai = 'Chờ duyệt'", Long.class)
					.getSingleResult();
		} finally {
			em.close();
		}
	}
}