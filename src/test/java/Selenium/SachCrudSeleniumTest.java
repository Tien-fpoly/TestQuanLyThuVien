package Selenium;

import DAO.SachDAO;
import DAO.TheLoaiDAO;
import Model.Sach;
import Model.TheLoai;
import Selenium.pages.SachFormPage;
import Selenium.pages.SachListPage;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.math.BigDecimal;
import java.time.Duration;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Y4 - Kiem thu tu dong CRUD tren giao dien that, module "Quan ly Sach"
 * (/sach/*), tuong ung voi TC_SACH_01, 02, 05, 06 da thiet ke o Y2 (xem sheet
 * TC_Sach trong file Test Case Excel). Toan bo thao tac thuc hien bang ADMIN
 * (dung voi AuthFilter: /sach/* cho ADMIN/THUTHU di qua tu do).
 *
 * Ten file anh chup man hinh tu dong sinh ra (xem BaseSeleniumTest) la:
 *   SachCrudSeleniumTest_themSach_TheLoaiMoi_LuuThanhCong.png            -> TC_SACH_01
 *   SachCrudSeleniumTest_themSach_TheLoaiDaCoKhoangTrangThua_DungLaiBanGhiCu.png -> TC_SACH_02
 *   SachCrudSeleniumTest_suaSach_KhongChonAnhMoi_GiuNguyenAnhCu.png       -> TC_SACH_05
 *   SachCrudSeleniumTest_xoaSach_TonTai_BienMatKhoiDanhSach.png           -> TC_SACH_06
 * Dung dung 4 ten nay khi dan anh minh chung vao sheet "Minh Chung Selenium"
 * cua file Excel Test Case (cot "Ten File Anh" da duoc chuan bi san, xem
 * ghi chu trong file Excel).
 */
@Tag("ui")
public class SachCrudSeleniumTest extends BaseSeleniumTest {

    private static final SachDAO sachDAO = new SachDAO();
    private static final TheLoaiDAO theLoaiDAO = new TheLoaiDAO();
    private String maSachTao;

    @AfterEach
    void cleanUp() {
        if (maSachTao != null) {
            sachDAO.delete(maSachTao);
            maSachTao = null;
        }
    }

    // TC_SACH_01 (UI): them sach voi ten The loai MOI (chua co trong DB)
    // -> tu dong tao moi ban ghi TheLoai va lien ket dung vao sach
    @Test
    void themSach_TheLoaiMoi_LuuThanhCong() {
        loginAsAdmin();

        maSachTao = "UITEST_" + System.currentTimeMillis();
        String tenTheLoaiMoi = "LNUI" + (System.currentTimeMillis() % 100000);

        SachFormPage formPage = new SachFormPage(driver, BASE_URL).openAddForm();
        formPage.nhapThongTin(maSachTao, "Sach Selenium The Loai Moi", "99000", "10",
                tenTheLoaiMoi, "Tac Gia Selenium", "Tieng Viet", "NXB Selenium");
        formPage.luu();

        waitRedirectToList();

        SachListPage listPage = new SachListPage(driver, BASE_URL).waitLoaded();
        assertTrue(listPage.hasSuccessMessage(), "Phai hien thi thong bao \"Thêm sách thành công!\"");
        assertTrue(listPage.containsMaSach(maSachTao), "Sach moi phai xuat hien trong bang danh sach");

        Sach trongDB = sachDAO.findDetailById(maSachTao);
        assertNotNull(trongDB, "Sach phai thuc su duoc luu vao DB");
        assertNotNull(trongDB.getTheLoai(), "The loai moi phai duoc tu dong tao va lien ket");
        assertEquals(tenTheLoaiMoi, trongDB.getTheLoai().getTenTheLoai());
    }

    // TC_SACH_02 (UI): them sach voi ten The loai DA CO, nhap co khoang
    // trang thua 2 dau -> dung lai DUNG ban ghi TheLoai cu, khong tao trung
    @Test
    void themSach_TheLoaiDaCoKhoangTrangThua_DungLaiBanGhiCu() {
        loginAsAdmin();

        String tenTheLoaiGoc = "TTUI" + (System.currentTimeMillis() % 100000);
        TheLoai tl = new TheLoai();
        tl.setMaTheLoai("TLUI" + (System.currentTimeMillis() % 100000));
        tl.setTenTheLoai(tenTheLoaiGoc);
        theLoaiDAO.insert(tl);

        maSachTao = "UITEST_" + System.currentTimeMillis();

        SachFormPage formPage = new SachFormPage(driver, BASE_URL).openAddForm();
        formPage.nhapThongTin(maSachTao, "Sach Selenium The Loai Cu", "50000", "5",
                "  " + tenTheLoaiGoc + "  ", null, null, null);
        formPage.luu();

        waitRedirectToList();

        Sach trongDB = sachDAO.findDetailById(maSachTao);
        assertNotNull(trongDB);
        assertNotNull(trongDB.getTheLoai());
        assertEquals(tenTheLoaiGoc, trongDB.getTheLoai().getTenTheLoai());

        long soLuongTrung = theLoaiDAO.findByName(tenTheLoaiGoc).stream()
                .filter(x -> tenTheLoaiGoc.equalsIgnoreCase(x.getTenTheLoai()))
                .count();
        assertEquals(1, soLuongTrung, "Khong duoc tao them 1 ban ghi TheLoai trung ten");
    }

    // TC_SACH_05 (UI): cap nhat sach, KHONG chon anh moi -> giu nguyen ten
    // anh cu sau khi cap nhat
    @Test
    void suaSach_KhongChonAnhMoi_GiuNguyenAnhCu() {
        loginAsAdmin();

        maSachTao = "UITEST_" + System.currentTimeMillis();
        Sach sach = new Sach();
        sach.setMaSach(maSachTao);
        sach.setTenSach("Sach Truoc Khi Sua");
        sach.setDonGia(new BigDecimal("10000"));
        sach.setSoLuong(1);
        sach.setTenHinhAnh("anh-goc.jpg");
        sachDAO.insert(sach);

        SachFormPage formPage = new SachFormPage(driver, BASE_URL).openEditForm(maSachTao);
        formPage.nhapThongTin(null, "Sach Sau Khi Sua", "20000", "2", null, null, null, null);
        formPage.luu();

        waitRedirectToList();

        Sach sau = sachDAO.findById(maSachTao);
        assertEquals("Sach Sau Khi Sua", sau.getTenSach());
        assertEquals("anh-goc.jpg", sau.getTenHinhAnh(),
                "Khong chon anh moi thi phai giu nguyen ten anh cu");
    }

    // TC_SACH_06 (UI): xoa sach dang ton tai tu man hinh danh sach (bam nut
    // xoa, xac nhan confirm()) -> bien mat khoi danh sach va khoi DB
    @Test
    void xoaSach_TonTai_BienMatKhoiDanhSach() {
        loginAsAdmin();

        String ma = "UITEST_" + System.currentTimeMillis();
        Sach sach = new Sach();
        sach.setMaSach(ma);
        sach.setTenSach("Sach Se Bi Xoa");
        sach.setDonGia(new BigDecimal("15000"));
        sach.setSoLuong(3);
        sachDAO.insert(sach);

        SachListPage listPage = new SachListPage(driver, BASE_URL).open();
        assertTrue(listPage.containsMaSach(ma), "Phai thay sach truoc khi xoa");

        listPage.xoa(ma);

        assertTrue(listPage.hasSuccessMessage());
        assertFalse(listPage.containsMaSach(ma), "Sach phai bien mat khoi danh sach sau khi xoa");
        assertNull(sachDAO.findById(ma), "Sach phai thuc su bi xoa khoi DB");

        maSachTao = null; // da xoa roi, khoi can cleanUp() xoa lai lan nua
    }

    private void waitRedirectToList() {
        new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.urlContains("/sach/list"));
    }
}
