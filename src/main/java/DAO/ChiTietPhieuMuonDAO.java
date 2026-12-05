package DAO;

import java.util.List;

import Model.ChiTietPhieuMuon;
import Model.ChiTietPhieuMuonId;
import Utils.JpaUtils;
import jakarta.persistence.EntityManager;

public class ChiTietPhieuMuonDAO extends BaseDAO<ChiTietPhieuMuon, ChiTietPhieuMuonId> {

    public ChiTietPhieuMuonDAO() {
        super(ChiTietPhieuMuon.class);
    }

    @Override
    public List<ChiTietPhieuMuon> findByName(String keyword) {

        EntityManager em = JpaUtils.getEntityManager();

        try {

            String jpql =
                    "SELECT c FROM ChiTietPhieuMuon c WHERE c.id.soPhieu LIKE :keyword";

            return em.createQuery(jpql, ChiTietPhieuMuon.class)
                    .setParameter("keyword", "%" + keyword + "%")
                    .getResultList();

        } finally {

            em.close();

        }

    }

    public List<ChiTietPhieuMuon> findBySoPhieu(String soPhieu) {

        EntityManager em = JpaUtils.getEntityManager();

        try {

            String jpql =
                    "SELECT c FROM ChiTietPhieuMuon c JOIN FETCH c.cuonSach cs JOIN FETCH cs.sach WHERE c.phieuMuon.soPhieu = :soPhieu";

            return em.createQuery(jpql, ChiTietPhieuMuon.class)
                    .setParameter("soPhieu", soPhieu)
                    .getResultList();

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

            String jpql =
                    "SELECT c FROM ChiTietPhieuMuon c " +
                    "JOIN FETCH c.phieuMuon pm " +
                    "JOIN FETCH c.cuonSach cs " +
                    "JOIN FETCH cs.sach " +
                    "WHERE pm.docGia.maDG = :maDG AND c.ngayTra IS NULL " +
                    "ORDER BY pm.ngayHetHan ASC";

            return em.createQuery(jpql, ChiTietPhieuMuon.class)
                    .setParameter("maDG", maDG)
                    .getResultList();

        } finally {

            em.close();

        }

    }

}