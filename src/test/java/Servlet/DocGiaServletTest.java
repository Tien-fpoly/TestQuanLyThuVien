package Servlet;

import DAO.DocGiaDAO;
import Model.DocGia;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.*;
import org.mockito.ArgumentCaptor;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * UNIT TEST (tích hợp DB) cho DocGiaServlet - CRUD độc giả.
 * Yêu cầu SQL Server local đã có sẵn database/schema như LoginServletTest.
 *
 * Độc giả mẫu tạo trong test đều dùng mã bắt đầu bằng "DGTEST_" và được
 * dọn dẹp (xóa) ở @AfterEach để không để lại rác trong DB sau khi chạy test.
 */
public class DocGiaServletTest {

    private DocGiaServlet servlet;
    private DocGiaDAO docGiaDAO;
    private HttpServletRequest req;
    private HttpServletResponse resp;
    private RequestDispatcher dispatcher;
    private HttpSession session;

    private String maDGTao; // lưu lại mã độc giả vừa tạo để dọn dẹp sau test

    @BeforeEach
    void setUp() {
        servlet = new DocGiaServlet();
        docGiaDAO = new DocGiaDAO();
        req = mock(HttpServletRequest.class);
        resp = mock(HttpServletResponse.class);
        dispatcher = mock(RequestDispatcher.class);
        session = mock(HttpSession.class);

        when(req.getRequestDispatcher(anyString())).thenReturn(dispatcher);
        when(req.getContextPath()).thenReturn("/ThuVien");
        when(req.getSession()).thenReturn(session);
        maDGTao = null;
    }

    @AfterEach
    void cleanUp() {
        if (maDGTao != null) {
            docGiaDAO.delete(maDGTao);
        }
    }

    // TC_DG_01: thêm độc giả hợp lệ (đầy đủ thông tin, dùng loại độc giả có sẵn
    // "LDG90" từ script seed) -> insert thành công, redirect về /docgia/list
    @Test
    @Tag("smoke")
    void themDocGia_HopLe_ThanhCong() throws Exception {

        maDGTao = "DGTEST_01";
        when(req.getPathInfo()).thenReturn("/add");
        when(req.getParameter("maDG")).thenReturn(maDGTao);
        when(req.getParameter("tenDG")).thenReturn("Nguyen Van Test");
        when(req.getParameter("diaChi")).thenReturn("123 Test Street");
        when(req.getParameter("ngaySinh")).thenReturn("2000-01-01");
        when(req.getParameter("gioiTinh")).thenReturn("Nam");
        when(req.getParameter("email")).thenReturn("test01@example.com");
        when(req.getParameter("maLoaiDG")).thenReturn("LDG90");

        servlet.doPost(req, resp);

        verify(session).setAttribute("successMsg", "Thêm độc giả thành công!");
        verify(resp).sendRedirect("/ThuVien/docgia/list");

        DocGia kiemTra = docGiaDAO.findById(maDGTao);
        assertNotNull(kiemTra, "Độc giả phải tồn tại trong DB sau khi thêm");
        assertEquals("Nguyen Van Test", kiemTra.getTenDG());
    }

    /*
     * TC_DG_02 (PHÁT HIỆN LỖI): TenDG là NOT NULL trong DB (xem Model/DocGia.java
     * và schema SQL), nhưng DocGiaServlet.buildDocGiaFromRequest() không hề
     * validate trước khi gọi insert(). Hành vi thực tế: Hibernate ném
     * ConstraintViolationException ở BaseDAO.insert() (đã try/catch), insert()
     * trả về false một cách "êm ái" -> servlet hiển thị thông báo chung chung
     * "Thêm độc giả thất bại!" thay vì báo cụ thể "Vui lòng nhập tên độc giả".
     * Test dưới đây xác nhận hành vi THỰC TẾ hiện tại (không crash ứng dụng),
     * đồng thời là bằng chứng cho đề xuất cải tiến UX ở phần Review (Y6).
     */
    @Test
    void themDocGia_ThieuTenDG_InsertThatBaiNhungKhongCrash() throws Exception {

        when(req.getPathInfo()).thenReturn("/add");
        when(req.getParameter("maDG")).thenReturn("DGTEST_02");
        when(req.getParameter("tenDG")).thenReturn(null); // thiếu trường bắt buộc
        when(req.getParameter("maLoaiDG")).thenReturn("LDG90");

        servlet.doPost(req, resp);

        // Không được redirect thành công (vì insert phải thất bại)
        verify(resp, never()).sendRedirect(anyString());
        verify(req).setAttribute(eq("error"), eq("Thêm độc giả thất bại!"));

        assertNull(docGiaDAO.findById("DGTEST_02"),
                "Không được có bản ghi nào được tạo khi thiếu TenDG bắt buộc");
    }

    // TC_DG_03: sửa độc giả đã tồn tại -> cập nhật thành công, dữ liệu mới
    // được lưu lại đúng
    @Test
    void suaDocGia_TonTai_CapNhatThanhCong() throws Exception {

        maDGTao = "DGTEST_03";

        DocGia dg = new DocGia();
        dg.setMaDG(maDGTao);
        dg.setTenDG("Ten Cu");
        docGiaDAO.insert(dg);

        when(req.getPathInfo()).thenReturn("/edit");
        when(req.getParameter("maDG")).thenReturn(maDGTao);
        when(req.getParameter("tenDG")).thenReturn("Ten Da Sua");
        when(req.getParameter("email")).thenReturn("sua@example.com");

        servlet.doPost(req, resp);

        verify(session).setAttribute("successMsg", "Cập nhật độc giả thành công!");

        DocGia sau = docGiaDAO.findById(maDGTao);
        assertEquals("Ten Da Sua", sau.getTenDG());
        assertEquals("sua@example.com", sau.getEmail());
    }

    // TC_DG_04: xóa độc giả đang tồn tại -> xóa thành công, báo thành công
    @Test
    void xoaDocGia_TonTai_XoaThanhCong() throws Exception {

        String ma = "DGTEST_04";
        DocGia dg = new DocGia();
        dg.setMaDG(ma);
        dg.setTenDG("Can Xoa");
        docGiaDAO.insert(dg);

        when(req.getPathInfo()).thenReturn("/delete");
        when(req.getParameter("maDG")).thenReturn(ma);

        servlet.doGet(req, resp);

        verify(session).setAttribute("successMsg", "Xóa độc giả thành công!");
        assertNull(docGiaDAO.findById(ma));
    }

    /*
     * TC_DG_05 (PHÁT HIỆN LỖI): BaseDAO.delete(id) tìm entity bằng em.find();
     * nếu KHÔNG tìm thấy (entity == null) thì code vẫn bỏ qua em.remove() và
     * COMMIT bình thường, trả về true. Hệ quả: xóa một độc giả KHÔNG TỒN TẠI
     * vẫn hiển thị "Xóa độc giả thành công!" cho người dùng, dễ gây hiểu nhầm.
     * Test dưới đây xác nhận đúng hành vi hiện tại của code (true), và được
     * ghi chú lại như một đề xuất cải tiến trong phần Review & Tối ưu (Y6).
     */
    @Test
    void xoaDocGia_KhongTonTai_VanBaoThanhCong_HanhViHienTai() throws Exception {

        when(req.getPathInfo()).thenReturn("/delete");
        when(req.getParameter("maDG")).thenReturn("DG_KHONG_TON_TAI_XYZ");

        servlet.doGet(req, resp);

        // Hành vi HIỆN TẠI của code là vẫn báo "thành công" dù không có gì bị xóa.
        verify(session).setAttribute("successMsg", "Xóa độc giả thành công!");
    }

    // TC_DG_06: tìm kiếm với keyword rỗng -> coi như không lọc, trả về toàn bộ
    // danh sách (nhánh keyword == null/empty trong listDocGia())
    @Test
    void timKiem_KeywordRong_TraVeToanBoDanhSach() throws Exception {

        when(req.getPathInfo()).thenReturn("/list");
        when(req.getParameter("keyword")).thenReturn("");

        int tongSoDocGiaHienCo = docGiaDAO.loadAll().size();

        servlet.doGet(req, resp);

        @SuppressWarnings("unchecked")
        ArgumentCaptor<List<DocGia>> captor = ArgumentCaptor.forClass(List.class);
        verify(req).setAttribute(eq("danhSachDocGia"), captor.capture());
        verify(dispatcher).forward(req, resp);

        assertEquals(tongSoDocGiaHienCo, captor.getValue().size(),
                "keyword rỗng phải trả về TOÀN BỘ danh sách độc giả, không bị lọc");
    }
}
