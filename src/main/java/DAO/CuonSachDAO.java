package DAO;
 
import java.time.LocalDate;
import java.util.List;
import Model.CuonSachId;
import Model.CuonSach;
import Model.Sach;
import Utils.JpaUtils;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
 
public class CuonSachDAO extends BaseDAO<CuonSach, CuonSachId> {
 
    public CuonSachDAO() {
        super(CuonSach.class);
    }
 
    // Ghi đè loadAll() của BaseDAO: JOIN FETCH sẵn Sach để list.jsp đọc
    // item.sach.tenSach mà không bị LazyInitializationException.
    @Override
    public List<CuonSach> loadAll(){
 
        EntityManager em = JpaUtils.getEntityManager();
 
        try{
 
            String jpql = "SELECT c FROM CuonSach c JOIN FETCH c.sach";
 
            return em.createQuery(jpql,CuonSach.class).getResultList();
 
        }finally{
 
            em.close();
 
        }
 
    }
 
    @Override
    public List<CuonSach> findByName(String keyword){
 
        EntityManager em = JpaUtils.getEntityManager();
 
        try{
 
            String jpql="""
                    SELECT c
                    FROM CuonSach c
                    JOIN FETCH c.sach
                    WHERE c.id.maCuonSach LIKE :keyword
                    """;
 
            return em.createQuery(jpql,CuonSach.class)
                    .setParameter("keyword","%"+keyword+"%")
                    .getResultList();
 
        }finally{
 
            em.close();
 
        }
 
    }
 
    // JOIN FETCH sach để list.jsp đọc item.sach.tenSach mà không bị
    // LazyInitializationException khi lọc theo trạng thái.
    public List<CuonSach> findByTrangThai(String trangThai){
 
        EntityManager em = JpaUtils.getEntityManager();
 
        try{
 
            String jpql =
                    "SELECT c FROM CuonSach c JOIN FETCH c.sach WHERE c.trangThai = :tt";
 
            return em.createQuery(jpql,CuonSach.class)
                    .setParameter("tt",trangThai)
                    .getResultList();
 
        }finally{
 
            em.close();
 
        }
 
    }
 
    // Đếm tổng số cuốn (CuonSach) hiện có của 1 đầu sách, dùng để đồng bộ
    // lại Sach.SoLuong mỗi khi thêm/xóa cuốn trong CuonSachServlet.
    public long countBySach(String maSach){
 
        EntityManager em = JpaUtils.getEntityManager();
 
        try{
 
            String jpql =
                    "SELECT COUNT(c) FROM CuonSach c WHERE c.id.maSach = :maSach";
 
            return em.createQuery(jpql,Long.class)
                    .setParameter("maSach",maSach)
                    .getSingleResult();
 
        }finally{
 
            em.close();
 
        }
 
    }
 
    // Đếm số cuốn đang ở trạng thái "Có sẵn" (khả dụng để cho mượn) của 1 đầu sách.
    // Dùng để đồng bộ Sach.SoLuong = số cuốn THỰC SỰ có thể mượn, khác với
    // countBySach() (đếm TỔNG số cuốn, kể cả đang mượn/bảo trì/mất).
    public long countAvailableBySach(String maSach){
 
        EntityManager em = JpaUtils.getEntityManager();
 
        try{
 
        	String jpql =
        	        "SELECT COUNT(c) FROM CuonSach c WHERE c.id.maSach = :maSach AND c.trangThai = :trangThai";

        	return em.createQuery(jpql,Long.class)
        	        .setParameter("maSach",maSach)
        	        .setParameter("trangThai","Có sẵn")
        	        .getSingleResult();
 
        }finally{
 
            em.close();
 
        }
 
    }
 
    // Thêm 1 CuonSach mới. Dùng em.getReference() để lấy Sach làm managed
    // reference NGAY TRONG CÙNG 1 EntityManager với thao tác lưu CuonSach.
    // Lý do bắt buộc: CuonSach.sach dùng @MapsId("maSach"), nếu gán vào đó
    // 1 đối tượng Sach detached (lấy từ SachDAO.findById() - EntityManager
    // khác, đã đóng) thì Hibernate sẽ không nhận ra Sach đó đã tồn tại
    // trong DB và cố INSERT lại nó -> lỗi trùng khóa chính trên bảng Sach.
    public boolean insertCuonSach(CuonSachId id, String tinhTrang, String trangThai,
            LocalDate ngayTao, LocalDate ngayCapNhat){
 
        EntityManager em = JpaUtils.getEntityManager();
        EntityTransaction trans = em.getTransaction();
 
        try{
 
            trans.begin();
 
            Sach sach = em.getReference(Sach.class, id.getMaSach());
 
            CuonSach cs = new CuonSach();
            cs.setId(id);
            cs.setSach(sach);
            cs.setTinhTrang(tinhTrang);
            cs.setTrangThai(trangThai);
            cs.setNgayTao(ngayTao);
            cs.setNgayCapNhat(ngayCapNhat);
 
            em.persist(cs);
 
            trans.commit();
            return true;
 
        }catch(Exception e){
 
            if(trans.isActive()){
                trans.rollback();
            }
            e.printStackTrace();
            return false;
 
        }finally{
            em.close();
        }
 
    }
 
}