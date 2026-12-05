package DAO;

import Model.DonHangCho;
import Utils.JpaUtils;
import jakarta.persistence.EntityManager;

public class DonHangChoDAO {

    public boolean insert(DonHangCho don) {

        EntityManager em = JpaUtils.getEntityManager();

        try {
            em.getTransaction().begin();
            em.persist(don);
            em.getTransaction().commit();
            return true;

        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            e.printStackTrace();
            return false;

        } finally {
            em.close();
        }

    }

    public DonHangCho findById(String maGiaoDich) {

        EntityManager em = JpaUtils.getEntityManager();

        try {
            return em.find(DonHangCho.class, maGiaoDich);

        } finally {
            em.close();
        }

    }

    // Cập nhật trạng thái sau khi xử lý IPN (Thanh cong / That bai), kèm
    // mã hóa đơn thật đã tạo ra (nếu thành công)
    public boolean capNhatTrangThai(String maGiaoDich, String trangThai, String maHoaDon) {

        EntityManager em = JpaUtils.getEntityManager();

        try {
            em.getTransaction().begin();

            DonHangCho don = em.find(DonHangCho.class, maGiaoDich);

            if (don == null) {
                em.getTransaction().rollback();
                return false;
            }

            don.setTrangThai(trangThai);
            if (maHoaDon != null) {
                don.setMaHoaDon(maHoaDon);
            }

            em.merge(don);
            em.getTransaction().commit();
            return true;

        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            e.printStackTrace();
            return false;

        } finally {
            em.close();
        }

    }

}