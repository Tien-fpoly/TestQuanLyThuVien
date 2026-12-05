package DAO;

import java.util.List;

import Model.DocGia;
import Utils.JpaUtils;
import jakarta.persistence.EntityManager;

public class DocGiaDAO extends BaseDAO<DocGia, String> {

    public DocGiaDAO() {
        super(DocGia.class);
    }

    // Ghi đè loadAll() của BaseDAO: JOIN FETCH sẵn LoaiDocGia để tránh
    // LazyInitializationException khi JSP đọc item.loaiDocGia.tenLoaiDG sau khi
    // EntityManager đã đóng (loaiDocGia là quan hệ FetchType.LAZY).
    @Override
    public List<DocGia> loadAll() {

        EntityManager em = JpaUtils.getEntityManager();

        try {

            String jpql = "SELECT d FROM DocGia d JOIN FETCH d.loaiDocGia";

            return em.createQuery(jpql, DocGia.class).getResultList();

        } finally {
            em.close();
        }

    }

    @Override
    public List<DocGia> findByName(String keyword) {

        EntityManager em = JpaUtils.getEntityManager();

        try {

            String jpql = "SELECT d FROM DocGia d JOIN FETCH d.loaiDocGia WHERE d.tenDG LIKE :keyword";

            return em.createQuery(jpql, DocGia.class)
                    .setParameter("keyword", "%" + keyword + "%")
                    .getResultList();

        } finally {
            em.close();
        }

    }

    /**
     * Tìm độc giả theo Email
     */
    public DocGia findByEmail(String email) {

        EntityManager em = JpaUtils.getEntityManager();

        try {

            String jpql = "SELECT d FROM DocGia d WHERE d.email = :email";

            List<DocGia> list = em.createQuery(jpql, DocGia.class)
                    .setParameter("email", email)
                    .getResultList();

            return list.isEmpty() ? null : list.get(0);

        } finally {
            em.close();
        }

    }

    // Dùng cho trang chi tiết (detail.jsp đọc loaiDocGia.tenLoaiDG, không phải
    // chỉ ID, nên cần JOIN FETCH thay vì findById() thường của BaseDAO)
    public DocGia findByIdWithLoai(String maDG) {

        EntityManager em = JpaUtils.getEntityManager();

        try {

            String jpql = "SELECT d FROM DocGia d JOIN FETCH d.loaiDocGia WHERE d.maDG = :maDG";

            List<DocGia> list = em.createQuery(jpql, DocGia.class)
                    .setParameter("maDG", maDG)
                    .getResultList();

            return list.isEmpty() ? null : list.get(0);

        } finally {
            em.close();
        }

    }

}