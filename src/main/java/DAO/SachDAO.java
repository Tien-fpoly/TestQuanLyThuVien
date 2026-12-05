package DAO;

import java.util.List;

import Model.Sach;
import Utils.JpaUtils;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.TypedQuery;

public class SachDAO extends BaseDAO<Sach, String> {

    public SachDAO() {
        super(Sach.class);
    }

    @Override
    public List<Sach> findByName(String keyword) {

        EntityManager em = JpaUtils.getEntityManager();

        try {

            String jpql = """
                    SELECT s
                    FROM Sach s
                    WHERE s.tenSach LIKE :keyword
                    ORDER BY s.tenSach
                    """;

            return em.createQuery(jpql, Sach.class)
                    .setParameter("keyword", "%" + keyword + "%")
                    .getResultList();

        } finally {

            em.close();

        }

    }

    /**
     * Lấy đầy đủ thông tin của 1 cuốn sách
     */
    public Sach findDetailById(String maSach) {

        EntityManager em = JpaUtils.getEntityManager();

        try {

            String jpql = """
                    SELECT s
                    FROM Sach s
                    LEFT JOIN FETCH s.theLoai
                    LEFT JOIN FETCH s.ngonNgu
                    LEFT JOIN FETCH s.nhaXuatBan
                    LEFT JOIN FETCH s.tacGia
                    WHERE s.maSach = :maSach
                    """;

            TypedQuery<Sach> query = em.createQuery(jpql, Sach.class);
            query.setParameter("maSach", maSach);

            return query.getSingleResult();

        } catch (NoResultException e) {

            return null;

        } finally {

            em.close();

        }

    }

    /**
     * Danh sách sách theo thể loại
     */
    public List<Sach> findByTheLoai(String maTheLoai) {

        EntityManager em = JpaUtils.getEntityManager();

        try {

            String jpql = """
                    SELECT s
                    FROM Sach s
                    LEFT JOIN FETCH s.theLoai
                    WHERE s.theLoai.maTheLoai = :maTheLoai
                    ORDER BY s.tenSach
                    """;

            return em.createQuery(jpql, Sach.class)
                    .setParameter("maTheLoai", maTheLoai)
                    .getResultList();

        } finally {

            em.close();

        }

    }

    /**
     * Sách mới
     */
    public List<Sach> findTop(int limit) {

        EntityManager em = JpaUtils.getEntityManager();

        try {

            String jpql = """
                    SELECT s
                    FROM Sach s
                    ORDER BY s.maSach DESC
                    """;

            return em.createQuery(jpql, Sach.class)
                    .setMaxResults(limit)
                    .getResultList();

        } finally {

            em.close();

        }

    }

}