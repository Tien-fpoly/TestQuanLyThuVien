package DAO;

import java.math.BigDecimal;
import java.util.List;

import Model.DocGia;
import Model.LichSuVi;
import Utils.JpaUtils;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;

// DAO quản lý ví điện tử của độc giả: cộng tiền (hoàn tiền hủy đơn
// chuyển khoản), trừ tiền (thanh toán bằng ví), và lịch sử giao dịch.
public class ViDAO {

    // Cộng tiền vào ví (dùng khi hoàn tiền hủy đơn chuyển khoản)
    public boolean congTien(String maDG, BigDecimal soTien, String loaiGiaoDich, String maHoaDonLienQuan) {

        EntityManager em = JpaUtils.getEntityManager();
        EntityTransaction trans = em.getTransaction();

        try {
            trans.begin();

            DocGia dg = em.find(DocGia.class, maDG);

            if (dg == null) {
                trans.rollback();
                return false;
            }

            BigDecimal soDuHienTai = dg.getSoDuVi() != null ? dg.getSoDuVi() : BigDecimal.ZERO;
            dg.setSoDuVi(soDuHienTai.add(soTien));
            em.merge(dg);

            LichSuVi lichSu = new LichSuVi(dg, soTien, loaiGiaoDich, maHoaDonLienQuan);
            em.persist(lichSu);

            trans.commit();
            return true;

        } catch (Exception e) {
            if (trans.isActive()) trans.rollback();
            e.printStackTrace();
            return false;

        } finally {
            em.close();
        }

    }

    // Trừ tiền trong ví (dùng khi thanh toán bằng ví). Trả về false nếu
    // không đủ số dư hoặc không tìm thấy độc giả.
    public boolean truTien(String maDG, BigDecimal soTien, String loaiGiaoDich, String maHoaDonLienQuan) {

        EntityManager em = JpaUtils.getEntityManager();
        EntityTransaction trans = em.getTransaction();

        try {
            trans.begin();

            DocGia dg = em.find(DocGia.class, maDG);

            if (dg == null) {
                trans.rollback();
                return false;
            }

            BigDecimal soDuHienTai = dg.getSoDuVi() != null ? dg.getSoDuVi() : BigDecimal.ZERO;

            if (soDuHienTai.compareTo(soTien) < 0) {
                trans.rollback();
                return false; // không đủ tiền
            }

            dg.setSoDuVi(soDuHienTai.subtract(soTien));
            em.merge(dg);

            LichSuVi lichSu = new LichSuVi(dg, soTien.negate(), loaiGiaoDich, maHoaDonLienQuan);
            em.persist(lichSu);

            trans.commit();
            return true;

        } catch (Exception e) {
            if (trans.isActive()) trans.rollback();
            e.printStackTrace();
            return false;

        } finally {
            em.close();
        }

    }

    public BigDecimal laySoDu(String maDG) {

        EntityManager em = JpaUtils.getEntityManager();

        try {
            DocGia dg = em.find(DocGia.class, maDG);
            return dg != null && dg.getSoDuVi() != null ? dg.getSoDuVi() : BigDecimal.ZERO;

        } finally {
            em.close();
        }

    }

    public List<LichSuVi> layLichSu(String maDG) {

        EntityManager em = JpaUtils.getEntityManager();

        try {
            String jpql = "SELECT l FROM LichSuVi l WHERE l.docGia.maDG = :maDG ORDER BY l.thoiGian DESC";

            return em.createQuery(jpql, LichSuVi.class)
                    .setParameter("maDG", maDG)
                    .getResultList();

        } finally {
            em.close();
        }

    }

}