package Selenium;

import DAO.DocGiaDAO;
import DAO.LoaiDocGiaDAO;
import Model.DocGia;
import Selenium.pages.DocGiaFormPage;
import Selenium.pages.DocGiaListPage;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Y4 - Kiểm thử tự động CRUD trên giao diện thật, chọn module "Quản lý Độc
 * giả" (/docgia/*), tương ứng với TC_DG_01, 03, 04, 05 đã thiết kế ở Y2 /
 * kiểm chứng tầng controller ở Y3. Toàn bộ thao tác thực hiện bằng ADMIN
 * (đúng phân quyền thật của AuthFilter: DOCGIA bị chặn khỏi các route
 * /docgia/*).
 */
@Tag("ui")
public class DocGiaCrudSeleniumTest extends BaseSeleniumTest {

    private static final DocGiaDAO docGiaDAO = new DocGiaDAO();
    private static final LoaiDocGiaDAO loaiDocGiaDAO = new LoaiDocGiaDAO();
    private String maDGTao;

    @AfterEach
    void cleanUp() {
        if (maDGTao != null) {
            docGiaDAO.delete(maDGTao);
        }
    }

    // TC_DG_01 (UI): thêm độc giả hợp lệ qua form -> chuyển về list, hiển thị
    // thông báo thành công, bản ghi mới xuất hiện trong bảng và trong DB
    @Test
    void them_DocGia_HopLe_HienThiTrongDanhSach() {
        loginAsAdmin();

        maDGTao = "UITEST_" + System.currentTimeMillis();

        DocGiaFormPage formPage = new DocGiaFormPage(driver, BASE_URL).openAddForm();
        formPage.nhapThongTin(maDGTao, "Nguyen Van Selenium", "123 Test", "sel@test.com", "LDG90");
        formPage.luu();

        waitRedirectToList();

        // Không gọi lại .open() ở đây vì nó sẽ driver.get() lần nữa, mất luôn
        // flash message "Thêm độc giả thành công!" chỉ hiện đúng 1 lần ngay
        // sau redirect. Dùng waitLoaded() để chỉ chờ, không điều hướng lại.
        DocGiaListPage listPage = new DocGiaListPage(driver, BASE_URL).waitLoaded();
        assertTrue(listPage.hasSuccessMessage(), "Phải hiển thị thông báo \"Thêm độc giả thành công!\"");
        assertTrue(listPage.containsMaDG(maDGTao), "Mã độc giả mới phải xuất hiện trong bảng danh sách");

        DocGia trongDB = docGiaDAO.findById(maDGTao);
        assertNotNull(trongDB, "Độc giả phải thật sự được lưu vào DB");
        assertEquals("Nguyen Van Selenium", trongDB.getTenDG());
    }

    // TC_DG_03 (UI): sửa thông tin độc giả đã tồn tại qua form -> cập nhật
    // thành công, dữ liệu mới hiển thị đúng trong danh sách và trong DB
    @Test
    void sua_DocGia_DaTonTai_CapNhatThanhCong() {
        loginAsAdmin();

        maDGTao = "UITEST_" + System.currentTimeMillis();
        DocGia dg = new DocGia();
        dg.setMaDG(maDGTao);
        dg.setTenDG("Ten Truoc Khi Sua");
        // Phải gán loaiDocGia hợp lệ: DocGiaDAO.loadAll()/findByIdWithLoai()
        // dùng INNER JOIN FETCH với loaiDocGia, bản ghi có MaLoaiDG = NULL sẽ
        // bị loại khỏi mọi kết quả truy vấn hiển thị trên giao diện.
        dg.setLoaiDocGia(loaiDocGiaDAO.findById("LDG90"));
        docGiaDAO.insert(dg);

        DocGiaFormPage formPage = new DocGiaFormPage(driver, BASE_URL).openEditForm(maDGTao);
        formPage.nhapThongTin(null, "Ten Sau Khi Sua", null, "sausua@test.com", null);
        formPage.luu();

        waitRedirectToList();

        DocGia sau = docGiaDAO.findById(maDGTao);
        assertEquals("Ten Sau Khi Sua", sau.getTenDG());
        assertEquals("sausua@test.com", sau.getEmail());
    }

    // TC_DG_04 (UI): xóa độc giả đang tồn tại từ màn danh sách (bấm nút xóa,
    // xác nhận confirm()) -> biến mất khỏi danh sách và khỏi DB
    @Test
    void xoa_DocGia_TonTai_BienMatKhoiDanhSach() {
        loginAsAdmin();

        String ma = "UITEST_" + System.currentTimeMillis();
        DocGia dg = new DocGia();
        dg.setMaDG(ma);
        dg.setTenDG("Se Bi Xoa");
        // Tương tự: cần loaiDocGia hợp lệ để bản ghi xuất hiện trong danh sách
        dg.setLoaiDocGia(loaiDocGiaDAO.findById("LDG90"));
        docGiaDAO.insert(dg);

        DocGiaListPage listPage = new DocGiaListPage(driver, BASE_URL).open();
        assertTrue(listPage.containsMaDG(ma), "Phải thấy độc giả trước khi xóa");

        listPage.xoa(ma);

        assertTrue(listPage.hasSuccessMessage());
        assertFalse(listPage.containsMaDG(ma), "Độc giả phải biến mất khỏi danh sách sau khi xóa");
        assertNull(docGiaDAO.findById(ma), "Độc giả phải thật sự bị xóa khỏi DB");

        maDGTao = null; // đã xóa rồi, khỏi cần cleanUp() xóa lại lần nữa
    }

    private void waitRedirectToList() {
        new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.urlContains("/docgia/list"));
    }
}