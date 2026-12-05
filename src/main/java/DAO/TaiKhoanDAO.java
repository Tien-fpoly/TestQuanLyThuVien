package DAO;

import java.util.List;

import Model.TaiKhoan;
import Utils.JpaUtils;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;

public class TaiKhoanDAO extends BaseDAO<TaiKhoan,String>{

    public TaiKhoanDAO() {
        super(TaiKhoan.class);
    }

    // Ghi đè loadAll() của BaseDAO: LEFT JOIN FETCH sẵn DocGia và NhanVien
    // để tránh LazyInitializationException khi JSP đọc item.docGia.tenDG /
    // item.nhanVien.tenNV sau khi EntityManager đã đóng (cả 2 quan hệ đều LAZY).
    // Dùng LEFT JOIN vì 1 tài khoản chỉ có docGia HOẶC nhanVien, không phải cả 2.
    @Override
    public List<TaiKhoan> loadAll(){

        EntityManager em = JpaUtils.getEntityManager();

        try{

            String jpql =
                    "SELECT t FROM TaiKhoan t LEFT JOIN FETCH t.docGia LEFT JOIN FETCH t.nhanVien";

            return em.createQuery(jpql,TaiKhoan.class).getResultList();

        }finally{
            em.close();
        }

    }

    @Override
    public List<TaiKhoan> findByName(String keyword){

        EntityManager em = JpaUtils.getEntityManager();

        try{

            String jpql =
                    "SELECT t FROM TaiKhoan t LEFT JOIN FETCH t.docGia LEFT JOIN FETCH t.nhanVien WHERE t.tenDangNhap LIKE :keyword";

            return em.createQuery(jpql,TaiKhoan.class)
                    .setParameter("keyword","%"+keyword+"%")
                    .getResultList();

        }finally{
            em.close();
        }

    }

    public TaiKhoan findByUsername(String username){

        EntityManager em = JpaUtils.getEntityManager();

        try{

            String jpql =
                    "SELECT t FROM TaiKhoan t WHERE t.tenDangNhap = :username";

            List<TaiKhoan> list = em.createQuery(jpql,TaiKhoan.class)
                    .setParameter("username",username)
                    .getResultList();

            return list.isEmpty() ? null : list.get(0);

        }finally{
            em.close();
        }

    }

    // Dùng cho TaiKhoanServlet.showFormEdit() -> form.jsp đọc
    // taiKhoan.docGia.maDG / taiKhoan.nhanVien.maNV. findById() gốc của
    // BaseDAO không fetch 2 quan hệ LAZY này nên sẽ bị LazyInitializationException.
    @Override
    public TaiKhoan findById(String maTK){
 
        EntityManager em = JpaUtils.getEntityManager();
 
        try{
 
            String jpql =
                    "SELECT t FROM TaiKhoan t LEFT JOIN FETCH t.docGia LEFT JOIN FETCH t.nhanVien WHERE t.maTK = :maTK";
 
            List<TaiKhoan> list = em.createQuery(jpql,TaiKhoan.class)
                    .setParameter("maTK",maTK)
                    .getResultList();
 
            return list.isEmpty() ? null : list.get(0);
 
        }finally{
            em.close();
        }
 
    }
 
    public TaiKhoan login(String username,String password){

        EntityManager em = JpaUtils.getEntityManager();

        try{

            String jpql = """
                    SELECT t
                    FROM TaiKhoan t
                    LEFT JOIN FETCH t.docGia
                    LEFT JOIN FETCH t.nhanVien
                    WHERE t.tenDangNhap = :username
                    AND t.matKhau = :password
                    AND t.trangThai = 'HoatDong'
                    """;

            List<TaiKhoan> list = em.createQuery(jpql,TaiKhoan.class)
                    .setParameter("username",username)
                    .setParameter("password",password)
                    .getResultList();

            return list.isEmpty() ? null : list.get(0);

        }finally{
            em.close();
        }

    }

    public boolean changePassword(String maTK,String newPassword){

        EntityManager em = JpaUtils.getEntityManager();
        EntityTransaction trans = em.getTransaction();

        try{

            trans.begin();

            TaiKhoan tk = em.find(TaiKhoan.class,maTK);

            if(tk==null) return false;

            tk.setMatKhau(newPassword);

            em.merge(tk);

            trans.commit();

            return true;

        }catch(Exception e){

            if(trans.isActive())
                trans.rollback();

            e.printStackTrace();

            return false;

        }finally{

            em.close();

        }

    }
    
    public TaiKhoan findByDocGia(String maDG) {

        EntityManager em = JpaUtils.getEntityManager();

        try {

            String jpql =
                    "SELECT t FROM TaiKhoan t LEFT JOIN FETCH t.docGia LEFT JOIN FETCH t.nhanVien WHERE t.docGia.maDG = :maDG";

            List<TaiKhoan> list = em.createQuery(jpql,TaiKhoan.class)
                    .setParameter("maDG",maDG)
                    .getResultList();

            return list.isEmpty() ? null : list.get(0);

        }finally{
            em.close();
        }

    }

}