package DAO;

import java.util.List;

import Model.HinhAnh;
import Utils.JpaUtils;
import jakarta.persistence.EntityManager;

public class HinhAnhDAO extends BaseDAO<HinhAnh, String> {

    public HinhAnhDAO() {
        super(HinhAnh.class);
    }

    // Ghi đè loadAll() của BaseDAO: JOIN FETCH sẵn Sach để tránh
    // LazyInitializationException khi JSP đọc item.sach.tenSach sau khi
    // EntityManager đã đóng (sach là quan hệ FetchType.LAZY).
    @Override
    public List<HinhAnh> loadAll() {

        EntityManager em = JpaUtils.getEntityManager();

        try {

            String jpql = "SELECT h FROM HinhAnh h JOIN FETCH h.sach";

            return em.createQuery(jpql, HinhAnh.class).getResultList();

        } finally {
            em.close();
        }
    }

    @Override
    public List<HinhAnh> findByName(String keyword) {

        EntityManager em = JpaUtils.getEntityManager();

        try {

            String jpql = "SELECT h FROM HinhAnh h JOIN FETCH h.sach WHERE h.tenHinhAnh LIKE :keyword";

            return em.createQuery(jpql, HinhAnh.class)
                    .setParameter("keyword", "%" + keyword + "%")
                    .getResultList();

        } finally {
            em.close();
        }
    }

    public List<HinhAnh> findBySach(String maSach) {

        EntityManager em = JpaUtils.getEntityManager();

        try {

            String jpql = "SELECT h FROM HinhAnh h JOIN FETCH h.sach WHERE h.sach.maSach = :maSach";

            return em.createQuery(jpql, HinhAnh.class)
                    .setParameter("maSach", maSach)
                    .getResultList();

        } finally {
            em.close();
        }
    }

}