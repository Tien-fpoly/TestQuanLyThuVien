package Servlet;

import DAO.SachDAO;
import DAO.TheLoaiDAO;
import Model.Sach;
import Model.TheLoai;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.*;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * UNIT TEST (tích hợp DB) cho SachServlet - CRUD sách + logic findOrCreate
 * (Thể loại/Tác giả/NXB/Ngôn ngữ nhập tự do bằng tên).
 * Yêu cầu SQL Server local đã có sẵn schema (xem ghi chú ở LoginServletTest).
 *
 * Lưu ý: req.getPart("imageFile") không được stub -> Mockito mock trả về null
 * mặc định, đúng với trường hợp người dùng KHÔNG chọn ảnh khi submit form.
 */
public class SachServletTest {

    private SachServlet servlet;
    private SachDAO sachDAO;
    private TheLoaiDAO theLoaiDAO;

    private HttpServletRequest req;
    private HttpServletResponse resp;
    private RequestDispatcher dispatcher;
    private HttpSession session;

    private String maSachTao;

    @BeforeEach
    void setUp() {
        servlet = new SachServlet();
        sachDAO = new SachDAO();
        theLoaiDAO = new TheLoaiDAO();

        req = mock(HttpServletRequest.class);
        resp = mock(HttpServletResponse.class);
        dispatcher = mock(RequestDispatcher.class);
        session = mock(HttpSession.class);

        when(req.getRequestDispatcher(anyString())).thenReturn(dispatcher);
        when(req.getContextPath()).thenReturn("/ThuVien");
        when(req.getSession()).thenReturn(session);

        maSachTao = null;
    }

    @AfterEach
    void cleanUp() {
        if (maSachTao != null) {
            sachDAO.delete(maSachTao);
        }
    }

    // TC_SACH_01: thêm sách hợp lệ với thể loại MỚI (chưa có trong DB) ->
    // SachServlet tự tạo TheLoai mới và liên kết đúng vào sách
    @Test
    @Tag("smoke")
    void themSach_TheLoaiMoi_TuDongTaoTheLoai() throws Exception {

        maSachTao = "STEST_01";
        String tenTheLoaiMoi = "TheLoaiTest_" + System.nanoTime();

        when(req.getPathInfo()).thenReturn("/add");
        when(req.getParameter("maSach")).thenReturn(maSachTao);
        when(req.getParameter("tenSach")).thenReturn("Sach Test 01");
        when(req.getParameter("donGia")).thenReturn("50000");
        when(req.getParameter("soLuong")).thenReturn("10");
        when(req.getParameter("tenTheLoai")).thenReturn(tenTheLoaiMoi);

        servlet.doPost(req, resp);

        verify(session).setAttribute("successMsg", "Thêm sách thành công!");
        verify(resp).sendRedirect("/ThuVien/sach/list");

        Sach sach = sachDAO.findDetailById(maSachTao);
        assertNotNull(sach);
        assertEquals(new BigDecimal("50000.00"), sach.getDonGia());
        assertEquals(10, sach.getSoLuong());
        assertNotNull(sach.getTheLoai());
        assertEquals(tenTheLoaiMoi, sach.getTheLoai().getTenTheLoai());

        // dọn luôn thể loại vừa tự sinh ra để không rác dữ liệu
        theLoaiDAO.delete(sach.getTheLoai().getMaTheLoai());
    }

    // TC_SACH_02: thêm sách với tên thể loại ĐÃ TỒN TẠI (kể cả gõ dư khoảng
    // trắng) -> phải tái sử dụng đúng bản ghi TheLoai cũ, KHÔNG tạo bản ghi mới
    @Test
    void themSach_TheLoaiDaTonTai_KhongTaoTrung() throws Exception {

        String maTLSanCo = "TLTEST_" + System.nanoTime();
        TheLoai tlCo = new TheLoai();
        tlCo.setMaTheLoai(maTLSanCo);
        tlCo.setTenTheLoai("Trinh Tham Test");
        theLoaiDAO.insert(tlCo);

        try {
            maSachTao = "STEST_02";

            when(req.getPathInfo()).thenReturn("/add");
            when(req.getParameter("maSach")).thenReturn(maSachTao);
            when(req.getParameter("tenSach")).thenReturn("Sach Test 02");
            when(req.getParameter("donGia")).thenReturn("20000");
            when(req.getParameter("soLuong")).thenReturn("5");
            // Cố tình gõ dư khoảng trắng 2 đầu để kiểm tra chuanHoaTen()
            when(req.getParameter("tenTheLoai")).thenReturn("  Trinh Tham Test  ");

            servlet.doPost(req, resp);

            Sach sach = sachDAO.findDetailById(maSachTao);
            assertNotNull(sach);
            assertEquals(maTLSanCo, sach.getTheLoai().getMaTheLoai(),
                    "Phải dùng lại đúng mã Thể loại đã có, không tạo bản ghi Thể loại mới");

        } finally {
            theLoaiDAO.delete(maTLSanCo);
        }
    }

    // TC_SACH_03: để trống Đơn giá -> servlet tự gán BigDecimal.ZERO (không lỗi)
    @Test
    void themSach_DonGiaRong_TuDongGanBangKhong() throws Exception {

        maSachTao = "STEST_03";

        when(req.getPathInfo()).thenReturn("/add");
        when(req.getParameter("maSach")).thenReturn(maSachTao);
        when(req.getParameter("tenSach")).thenReturn("Sach Test 03");
        when(req.getParameter("donGia")).thenReturn("");   // rỗng
        when(req.getParameter("soLuong")).thenReturn("");  // rỗng luôn

        servlet.doPost(req, resp);

        Sach sach = sachDAO.findDetailById(maSachTao);
        assertNotNull(sach);
        assertEquals(0, BigDecimal.ZERO.compareTo(sach.getDonGia()));
        assertEquals(0, sach.getSoLuong());
    }

    /*
     * TC_SACH_04 (PHÁT HIỆN LỖI / rủi ro): CHECK constraint DonGia >= 0 chỉ tồn
     * tại ở tầng DATABASE (xem file .sql), SachServlet KHÔNG validate DonGia
     * âm trước khi gọi insert(). Khi submit DonGia = "-100": BigDecimal parse
     * được bình thường (không ném lỗi số), nhưng khi insert() commit sẽ vi phạm
     * CHECK constraint -> Hibernate ném exception -> BaseDAO.insert() bắt được,
     * trả về false. Servlet chỉ hiển thị "Thêm sách thất bại!" (sai lý do thực
     * sự), không hướng dẫn người dùng sửa ĐÚNG chỗ sai (DonGia). Test dưới đây
     * xác nhận hệ thống KHÔNG CRASH và KHÔNG lưu được bản ghi sai, nhưng cũng
     * là bằng chứng cho đề xuất cải tiến UX ở phần Review (Y6).
     */
    @Test
    void themSach_DonGiaAm_InsertThatBaiNhungKhongCrash() throws Exception {

        when(req.getPathInfo()).thenReturn("/add");
        when(req.getParameter("maSach")).thenReturn("STEST_04");
        when(req.getParameter("tenSach")).thenReturn("Sach Gia Am");
        when(req.getParameter("donGia")).thenReturn("-100");
        when(req.getParameter("soLuong")).thenReturn("5");

        servlet.doPost(req, resp);

        verify(resp, never()).sendRedirect(anyString());
        assertNull(sachDAO.findById("STEST_04"),
                "Không được lưu sách có đơn giá âm xuống DB (vi phạm CHECK constraint)");
    }

    // TC_SACH_05: cập nhật sách, KHÔNG chọn ảnh mới -> giữ nguyên tên ảnh cũ
    @Test
    void suaSach_KhongChonAnhMoi_GiuNguyenAnhCu() throws Exception {

        maSachTao = "STEST_05";

        Sach sach = new Sach();
        sach.setMaSach(maSachTao);
        sach.setTenSach("Sach Goc");
        sach.setDonGia(new BigDecimal("10000"));
        sach.setSoLuong(1);
        sach.setTenHinhAnh("anh-goc.jpg");
        sachDAO.insert(sach);

        when(req.getPathInfo()).thenReturn("/edit");
        when(req.getParameter("maSach")).thenReturn(maSachTao);
        when(req.getParameter("tenSach")).thenReturn("Sach Da Sua Ten");
        when(req.getParameter("donGia")).thenReturn("15000");
        when(req.getParameter("soLuong")).thenReturn("2");

        servlet.doPost(req, resp);

        Sach sauKhiSua = sachDAO.findById(maSachTao);
        assertEquals("Sach Da Sua Ten", sauKhiSua.getTenSach());
        assertEquals("anh-goc.jpg", sauKhiSua.getTenHinhAnh(),
                "Không chọn ảnh mới thì phải giữ nguyên ảnh cũ");
    }

    // TC_SACH_06: xóa sách đang tồn tại -> xóa thành công
    @Test
    void xoaSach_TonTai_XoaThanhCong() throws Exception {

        String ma = "STEST_06";
        Sach sach = new Sach();
        sach.setMaSach(ma);
        sach.setTenSach("Sach Can Xoa");
        sachDAO.insert(sach);

        when(req.getPathInfo()).thenReturn("/delete");
        when(req.getParameter("maSach")).thenReturn(ma);

        servlet.doGet(req, resp);

        verify(session).setAttribute("successMsg", "Xóa sách thành công!");
        assertNull(sachDAO.findById(ma));
    }

    // TC_SACH_07: xóa với maSach rỗng -> servlet chặn sớm (if maSach == null ||
    // isBlank), redirect thẳng về list, KHÔNG gọi DAO, KHÔNG set successMsg/errorMsg
    @Test
    void xoaSach_MaRong_ChanSomKhongGoiDAO() throws Exception {

        when(req.getPathInfo()).thenReturn("/delete");
        when(req.getParameter("maSach")).thenReturn("");

        servlet.doGet(req, resp);

        verify(resp).sendRedirect("/ThuVien/sach/list");
        verify(session, never()).setAttribute(eq("successMsg"), anyString());
        verify(session, never()).setAttribute(eq("errorMsg"), anyString());
    }
}
