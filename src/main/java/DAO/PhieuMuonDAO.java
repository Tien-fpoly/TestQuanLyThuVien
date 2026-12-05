package DAO;

import java.util.List;

import Model.ChiTietPhieuMuon;
import Model.PhieuMuon;
import Utils.JpaUtils;
import jakarta.persistence.EntityManager;

public class PhieuMuonDAO extends BaseDAO<PhieuMuon, String> {

	public PhieuMuonDAO() {
		super(PhieuMuon.class);
	}

	// Ghi đè loadAll() của BaseDAO: JOIN FETCH sẵn docGia, nhanVien để
		// list.jsp đọc item.docGia.tenDG / item.nhanVien.tenNV mà không bị
		// LazyInitializationException.
		@Override
		public List<PhieuMuon> loadAll() {
			EntityManager em = JpaUtils.getEntityManager();
			try {
				String jpql = "SELECT p FROM PhieuMuon p JOIN FETCH p.docGia JOIN FETCH p.nhanVien";
				return em.createQuery(jpql, PhieuMuon.class).getResultList();
			} finally {
				em.close();
			}
		}
		
		// Lấy 1 phiếu mượn kèm JOIN FETCH docGia, nhanVien để detail.jsp đọc
		// pm.docGia.tenDG / pm.nhanVien.tenNV mà không bị LazyInitializationException.
		public PhieuMuon findByIdWithDetails(String soPhieu) {
			EntityManager em = JpaUtils.getEntityManager();
			try {
				String jpql = "SELECT p FROM PhieuMuon p JOIN FETCH p.docGia JOIN FETCH p.nhanVien WHERE p.soPhieu = :soPhieu";
				List<PhieuMuon> ds = em.createQuery(jpql, PhieuMuon.class).setParameter("soPhieu", soPhieu).getResultList();
				return ds.isEmpty() ? null : ds.get(0);
			} finally {
				em.close();
			}
		}
	
		@Override
		public List<PhieuMuon> findByName(String keyword) {

			EntityManager em = JpaUtils.getEntityManager();

			try {

				String jpql = "SELECT p FROM PhieuMuon p JOIN FETCH p.docGia JOIN FETCH p.nhanVien WHERE p.soPhieu LIKE :keyword";

				return em.createQuery(jpql, PhieuMuon.class).setParameter("keyword", "%" + keyword + "%").getResultList();

			} finally {
				em.close();
			}
		}

	// Thủ thư xác nhận đã nhận tiền cọc (tiền mặt) tại quầy khi độc giả đến nhận sách
	public boolean xacNhanCoc(String soPhieu) {

		EntityManager em = JpaUtils.getEntityManager();
		jakarta.persistence.EntityTransaction trans = em.getTransaction();

		try {
			trans.begin();
			PhieuMuon pm = em.find(PhieuMuon.class, soPhieu);
			if (pm == null) {
				trans.rollback();
				return false;
			}
			pm.setTrangThaiCoc("Đã nhận cọc");
			em.merge(pm);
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

	public List<PhieuMuon> findByDocGia(String maDG) {

		EntityManager em = JpaUtils.getEntityManager();

		try {

			String jpql = "SELECT p FROM PhieuMuon p JOIN FETCH p.docGia JOIN FETCH p.nhanVien WHERE p.docGia.maDG = :maDG";

			return em.createQuery(jpql, PhieuMuon.class).setParameter("maDG", maDG).getResultList();

		} finally {
			em.close();
		}
	}

	public List<PhieuMuon> findByNhanVien(String maNV) {

		EntityManager em = JpaUtils.getEntityManager();

		try {

			String jpql = "SELECT p FROM PhieuMuon p WHERE p.nhanVien.maNV = :maNV";

			return em.createQuery(jpql, PhieuMuon.class).setParameter("maNV", maNV).getResultList();

		} finally {
			em.close();
		}
	}

	public List<String> findSoPhieuQuaHan() {
		EntityManager em = JpaUtils.getEntityManager();
		try {
			String jpql = "SELECT DISTINCT ct.phieuMuon.soPhieu FROM ChiTietPhieuMuon ct "
					+ "WHERE ct.ngayTra IS NULL AND ct.phieuMuon.ngayHetHan < :homNay";
			return em.createQuery(jpql, String.class).setParameter("homNay", java.time.LocalDate.now()).getResultList();
		} finally {
			em.close();
		}
	}

	public List<ChiTietPhieuMuon> findBySoPhieu(String soPhieu) {

		EntityManager em = JpaUtils.getEntityManager();

		try {

			String jpql = "SELECT c FROM ChiTietPhieuMuon c WHERE c.phieuMuon.soPhieu = :soPhieu";

			return em.createQuery(jpql, ChiTietPhieuMuon.class).setParameter("soPhieu", soPhieu).getResultList();

		} finally {

			em.close();

		}

	}

	// Danh sách sách đang mượn (chưa trả) của 1 độc giả - dùng cho trang
	// "Sách tôi đang mượn". JOIN FETCH để lấy sẵn Sach/PhieuMuon, tránh
	// LazyInitializationException khi JSP truy cập sau khi EntityManager đã đóng.
	public List<ChiTietPhieuMuon> findDangMuonByDocGia(String maDG) {

		EntityManager em = JpaUtils.getEntityManager();

		try {

			String jpql = "SELECT c FROM ChiTietPhieuMuon c " + "JOIN FETCH c.phieuMuon pm "
					+ "JOIN FETCH c.cuonSach cs " + "JOIN FETCH cs.sach "
					+ "WHERE pm.docGia.maDG = :maDG AND c.ngayTra IS NULL " + "ORDER BY pm.ngayHetHan ASC";

			return em.createQuery(jpql, ChiTietPhieuMuon.class).setParameter("maDG", maDG).getResultList();

		} finally {

			em.close();

		}

	}

}
