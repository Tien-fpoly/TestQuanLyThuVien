-- ============================================================
--  QUẢN LÝ THƯ VIỆN - SCRIPT KHỞI TẠO DATABASE (BẢN GỌN)
--  Đã gộp toàn bộ ALTER TABLE rải rác vào đúng CREATE TABLE,
--  sắp lại theo đúng thứ tự phụ thuộc khóa ngoại (FK) để
--  chạy 1 lần từ đầu đến cuối là xong, không lỗi thứ tự.
-- ============================================================

CREATE DATABASE QuanLyThuVien_final;
GO

USE QuanLyThuVien_final;
GO


-- ============================================================
-- PHẦN 1: BẢNG DANH MỤC (không phụ thuộc bảng nào khác)
-- ============================================================

CREATE TABLE TheLoai (
    MaTheLoai   VARCHAR(20)    PRIMARY KEY,
    TenTheLoai  NVARCHAR(100)  NOT NULL
);
GO

CREATE TABLE NgonNgu (
    MaNgonNgu   VARCHAR(20)    PRIMARY KEY,
    TenNgonNgu  NVARCHAR(100)  NOT NULL
);
GO

CREATE TABLE NhaXuatBan (
    MaNXB   VARCHAR(20)    PRIMARY KEY,
    TenNXB  NVARCHAR(100)  NOT NULL
);
GO

CREATE TABLE TacGia (
    MaTG   VARCHAR(20)    PRIMARY KEY,
    TenTG  NVARCHAR(100)  NOT NULL
);
GO

-- CHECK SoSachToiDa/SoNgayToiDa > 0: không có nghĩa khi cho mượn 0 sách hay 0 ngày
CREATE TABLE LoaiDocGia (
    MaLoaiDG    VARCHAR(20)    PRIMARY KEY,
    TenLoaiDG   NVARCHAR(100)  NOT NULL,
    SoSachToiDa INT            CHECK (SoSachToiDa > 0),
    SoNgayToiDa INT            CHECK (SoNgayToiDa > 0)
);
GO

-- CHECK GioiTinh: tránh nhập linh tinh như "male", "abc", khoảng trắng...
CREATE TABLE NhanVien (
    MaNV       VARCHAR(20)    PRIMARY KEY,
    TenNV      NVARCHAR(100)  NOT NULL,
    DiaChi     NVARCHAR(200),
    NgaySinh   DATE,
    GioiTinh   NVARCHAR(10)   CHECK (GioiTinh IN (N'Nam', N'Nữ', N'Khác')),
    DienThoai  VARCHAR(15),
    Email      VARCHAR(100)
);
GO


-- ============================================================
-- PHẦN 2: NGƯỜI DÙNG PHỤ THUỘC DANH MỤC
-- ============================================================

-- Avatar, SoDuVi: gộp từ các ALTER TABLE bổ sung sau này
CREATE TABLE DocGia (
    MaDG       VARCHAR(20)     PRIMARY KEY,
    TenDG      NVARCHAR(100)   NOT NULL,
    DiaChi     NVARCHAR(200),
    NgaySinh   DATE,
    GioiTinh   NVARCHAR(10)    CHECK (GioiTinh IN (N'Nam', N'Nữ', N'Khác')),
    Email      VARCHAR(100),
    MaLoaiDG   VARCHAR(20),
    Avatar     VARCHAR(500)    NULL,
    SoDuVi     DECIMAL(18, 2)  NOT NULL DEFAULT 0,
    FOREIGN KEY (MaLoaiDG) REFERENCES LoaiDocGia(MaLoaiDG)
);
GO


-- ============================================================
-- PHẦN 3: SÁCH
-- ============================================================

-- TenHinhAnh: gộp từ ALTER TABLE bổ sung sau này
-- CHECK DonGia/SoLuong >= 0: giá và số lượng không được âm
CREATE TABLE Sach (
    MaSach     VARCHAR(20)     PRIMARY KEY,
    TenSach    NVARCHAR(250)   NOT NULL,
    DonGia     DECIMAL(18, 2)  CHECK (DonGia >= 0),
    SoLuong    INT             CHECK (SoLuong >= 0),
    MaTheLoai  VARCHAR(20),
    MaNgonNgu  VARCHAR(20),
    MaNXB      VARCHAR(20),
    MaTG       VARCHAR(20),
    TenHinhAnh NVARCHAR(255),
    FOREIGN KEY (MaTheLoai) REFERENCES TheLoai(MaTheLoai),
    FOREIGN KEY (MaNgonNgu) REFERENCES NgonNgu(MaNgonNgu),
    FOREIGN KEY (MaNXB)     REFERENCES NhaXuatBan(MaNXB),
    FOREIGN KEY (MaTG)      REFERENCES TacGia(MaTG)
);
GO

CREATE TABLE HinhAnh (
    MaHinhAnh  VARCHAR(20)    PRIMARY KEY,
    TenHinhAnh NVARCHAR(100),
    MaSach     VARCHAR(20),
    FOREIGN KEY (MaSach) REFERENCES Sach(MaSach)
);
GO

-- NgayTao, NgayCapNhat: gộp từ ALTER TABLE bổ sung sau này
-- (dùng để biết cuốn sách được thêm/hỏng/mất trong tháng nào)
-- CHECK TrangThai: gộp luôn giá trị 'Mất' được thêm sau này
CREATE TABLE CuonSach (
    MaSach       VARCHAR(20),
    MaCuonSach   VARCHAR(20),
    TinhTrang    NVARCHAR(100)  CHECK (TinhTrang IN (N'Tốt', N'Cũ', N'Hỏng')),
    TrangThai    NVARCHAR(100)  CONSTRAINT CK_CuonSach_TrangThai
                                 CHECK (TrangThai IN (N'Có sẵn', N'Đang mượn', N'Bảo trì', N'Mất')),
    NgayTao      DATE           NULL,
    NgayCapNhat  DATE           NULL,
    PRIMARY KEY (MaSach, MaCuonSach),
    FOREIGN KEY (MaSach) REFERENCES Sach(MaSach)
);
GO


-- ============================================================
-- PHẦN 4: MƯỢN - TRẢ - PHẠT
-- ============================================================

-- TienCoc, TrangThaiCoc, TrangThaiHuy, SoTienHoanCoc: gộp từ ALTER TABLE sau này
CREATE TABLE PhieuMuon (
    SoPhieu        VARCHAR(20)     PRIMARY KEY,
    NgayMuon       DATE,
    NgayHetHan     DATE,
    MaNV           VARCHAR(20),
    MaDG           VARCHAR(20),
    TienCoc        DECIMAL(18, 2)  NULL,
    TrangThaiCoc   NVARCHAR(50)    NULL,  -- 'Đã cọc' / 'Đã hoàn' / 'Hoàn một phần' / 'Không hoàn'
    TrangThaiHuy   NVARCHAR(50)    NULL,  -- NULL / 'Chờ duyệt hủy' / 'Đã hủy' / 'Từ chối hủy'
    SoTienHoanCoc  DECIMAL(18, 2)  NULL,
    FOREIGN KEY (MaNV) REFERENCES NhanVien(MaNV),
    FOREIGN KEY (MaDG) REFERENCES DocGia(MaDG)
);
GO

-- NgayTra = NULL nghĩa là chưa trả (dùng cho trigger bên dưới)
CREATE TABLE ChiTietPhieuMuon (
    MaCuonSach  VARCHAR(20),
    MaSach      VARCHAR(20),
    SoPhieu     VARCHAR(20),
    NgayTra     DATE,   -- NULL = chưa trả, có giá trị = đã trả
    PRIMARY KEY (MaCuonSach, MaSach, SoPhieu),
    FOREIGN KEY (MaSach, MaCuonSach) REFERENCES CuonSach(MaSach, MaCuonSach),
    FOREIGN KEY (SoPhieu)            REFERENCES PhieuMuon(SoPhieu)
);
GO

-- CHECK SoTienPhat >= 0; TrangThaiThanhToan giới hạn giá trị hợp lệ
CREATE TABLE PhieuPhat (
    MaCuonSach          VARCHAR(20),
    MaSach              VARCHAR(20),
    SoPhieu             VARCHAR(20),
    MaPhieuPhat         VARCHAR(20)     PRIMARY KEY,
    LyDoPhat            NVARCHAR(250),
    SoTienPhat          DECIMAL(18, 2)  CHECK (SoTienPhat >= 0),
    TrangThaiThanhToan  NVARCHAR(50)    CHECK (TrangThaiThanhToan IN (N'Chưa thanh toán', N'Đã thanh toán')),
    FOREIGN KEY (MaCuonSach, MaSach, SoPhieu) REFERENCES ChiTietPhieuMuon(MaCuonSach, MaSach, SoPhieu)
);
GO

-- CHECK SoTienNop > 0; PhuongThucThanhToan giới hạn để dễ thống kê
CREATE TABLE ThanhToan (
    MaThanhToan          VARCHAR(20)     PRIMARY KEY,
    MaPhieuPhat          VARCHAR(20),
    NgayThanhToan        DATE,
    SoTienNop            DECIMAL(18, 2)  CHECK (SoTienNop > 0),
    PhuongThucThanhToan  NVARCHAR(50)    CHECK (PhuongThucThanhToan IN (N'Tiền mặt', N'Thẻ ngân hàng', N'Chuyển khoản')),
    FOREIGN KEY (MaPhieuPhat) REFERENCES PhieuPhat(MaPhieuPhat)
);
GO


-- ============================================================
-- PHẦN 5: VÍ ĐIỆN TỬ & ĐƠN HÀNG CHỜ THANH TOÁN
-- ============================================================

CREATE TABLE LichSuVi (
    MaGD              INT             IDENTITY(1,1) PRIMARY KEY,
    MaDG              VARCHAR(20)     NOT NULL,
    SoTien            DECIMAL(18, 2)  NOT NULL,  -- dương = cộng tiền, âm = trừ tiền
    LoaiGiaoDich      NVARCHAR(50)    NOT NULL,  -- 'Hoàn tiền hủy đơn' / 'Thanh toán bằng ví'
    MaHoaDonLienQuan  VARCHAR(20)     NULL,
    ThoiGian          DATETIME        NOT NULL DEFAULT GETDATE(),
    FOREIGN KEY (MaDG) REFERENCES DocGia(MaDG)
);
GO

CREATE TABLE DonHangCho (
    MaGiaoDich      VARCHAR(34)     PRIMARY KEY,  -- mã giao dịch tự sinh, dùng làm mã đơn trong nội dung CK
    MaDG            VARCHAR(20)     NOT NULL,
    TenNguoiNhan    NVARCHAR(100),
    SoDienThoai     VARCHAR(15),
    DiaChi          NVARCHAR(255),
    NoiDungGioHang  NVARCHAR(MAX)   NOT NULL,  -- JSON: [{"maSach":"...","soLuong":n,"donGia":n}]
    SoTien          DECIMAL(18, 2)  NOT NULL,
    TrangThai       VARCHAR(20)     NOT NULL DEFAULT 'Cho thanh toan'
                    CHECK (TrangThai IN ('Cho thanh toan', 'Thanh cong', 'That bai')),
    MaHoaDon        VARCHAR(20)     NULL,  -- gán sau khi tạo HoaDon thành công
    ThoiGianTao     DATETIME        NOT NULL DEFAULT GETDATE(),
    FOREIGN KEY (MaDG) REFERENCES DocGia(MaDG)
);
GO


-- ============================================================
-- PHẦN 6: HÓA ĐƠN BÁN SÁCH
-- ============================================================

-- HoaDon: đại diện cho 1 lần độc giả mua sách tại thư viện, do 1 nhân viên lập hóa đơn
-- TenNguoiNhan, SoDienThoai, DiaChi, TrangThai, LyDoHuy, PhuongThucThanhToan:
-- gộp từ các ALTER TABLE bổ sung sau này (PhuongThucThanhToan đã gộp thêm 'Ví điện tử')
CREATE TABLE HoaDon (
    MaHoaDon              VARCHAR(20)     PRIMARY KEY,
    NgayLap               DATE            NOT NULL,
    MaDG                  VARCHAR(20),
    MaNV                  VARCHAR(20),
    TongTien              DECIMAL(18, 2)  CHECK (TongTien >= 0),
    TenNguoiNhan          NVARCHAR(100),
    SoDienThoai           VARCHAR(15),
    DiaChi                NVARCHAR(255),
    TrangThai             NVARCHAR(30)    DEFAULT N'Chờ xác nhận',
    LyDoHuy               NVARCHAR(255)   NULL,
    PhuongThucThanhToan   NVARCHAR(30)    CHECK (PhuongThucThanhToan IN (N'Tiền mặt', N'Chuyển khoản', N'Ví điện tử')),
    FOREIGN KEY (MaDG) REFERENCES DocGia(MaDG),
    FOREIGN KEY (MaNV) REFERENCES NhanVien(MaNV)
);
GO

-- HoaDonChiTiet: từng dòng sách được mua trong hóa đơn.
-- DonGia lưu lại giá tại thời điểm bán (không lấy DonGia trong Sach vì giá
-- sách có thể thay đổi sau này, cần giữ lịch sử giá đã bán)
-- PhuongThucThanhToan: gộp từ ALTER TABLE bổ sung sau này (đã gộp thêm 'Ví điện tử')
CREATE TABLE HoaDonChiTiet (
    MaHoaDon             VARCHAR(20),
    MaSach               VARCHAR(20),
    SoLuong              INT             CHECK (SoLuong > 0),
    DonGia               DECIMAL(18, 2)  CHECK (DonGia >= 0),
    ThanhTien            AS (SoLuong * DonGia) PERSISTED,
    PhuongThucThanhToan  NVARCHAR(30)    CHECK (PhuongThucThanhToan IN (N'Tiền mặt', N'Chuyển khoản', N'Ví điện tử')),
    PRIMARY KEY (MaHoaDon, MaSach),
    FOREIGN KEY (MaHoaDon) REFERENCES HoaDon(MaHoaDon),
    FOREIGN KEY (MaSach)   REFERENCES Sach(MaSach)
);
GO


-- ============================================================
-- PHẦN 7: TÀI KHOẢN & YÊU CẦU MƯỢN ONLINE
-- ============================================================

CREATE TABLE TaiKhoan (
    MaTK        VARCHAR(20)     PRIMARY KEY,
    TenDangNhap VARCHAR(50)     NOT NULL UNIQUE,
    MatKhau     VARCHAR(255)    NOT NULL,  -- nên hash bcrypt
    Role        VARCHAR(20)     NOT NULL
                CHECK (Role IN ('DOCGIA', 'THUTHU', 'ADMIN')),
    MaDG        VARCHAR(20)     NULL,      -- NULL nếu là thủ thư/admin
    MaNV        VARCHAR(20)     NULL,      -- NULL nếu là độc giả
    TrangThai   VARCHAR(20)     NOT NULL DEFAULT 'HoatDong'
                CHECK (TrangThai IN ('HoatDong', 'KhoaTai')),
    FOREIGN KEY (MaDG) REFERENCES DocGia(MaDG),
    FOREIGN KEY (MaNV) REFERENCES NhanVien(MaNV)
);
GO

-- YeuCauMuon: độc giả gửi yêu cầu mượn online, thủ thư duyệt
-- SoNgayMuon, TienCoc: gộp từ ALTER TABLE bổ sung sau này
CREATE TABLE YeuCauMuon (
    MaYeuCau    VARCHAR(20)     PRIMARY KEY,
    MaDG        VARCHAR(20)     NOT NULL,
    MaSach      VARCHAR(20)     NOT NULL,
    NgayGui     DATE            NOT NULL,
    TrangThai   NVARCHAR(50)    NOT NULL DEFAULT N'Chờ duyệt'
                CHECK (TrangThai IN (N'Chờ duyệt', N'Đã duyệt', N'Từ chối', N'Đã hủy')),
    GhiChu      NVARCHAR(250),
    SoNgayMuon  INT             NULL,
    TienCoc     DECIMAL(18, 2)  NULL,
    FOREIGN KEY (MaDG)   REFERENCES DocGia(MaDG),
    FOREIGN KEY (MaSach) REFERENCES Sach(MaSach)
);
GO


-- ============================================================
-- PHẦN 8: GIỎ HÀNG
-- ============================================================

CREATE TABLE GioHang (
    MaGioHang  INT           IDENTITY PRIMARY KEY,
    MaDG       VARCHAR(20)   NOT NULL,
    NgayTao    DATETIME      DEFAULT GETDATE(),
    CONSTRAINT FK_GioHang_DocGia FOREIGN KEY (MaDG) REFERENCES DocGia(MaDG)
);
GO

CREATE TABLE GioHangChiTiet (
    MaGioHang  INT,
    MaSach     VARCHAR(20),
    SoLuong    INT,
    PRIMARY KEY (MaGioHang, MaSach),
    FOREIGN KEY (MaGioHang) REFERENCES GioHang(MaGioHang),
    FOREIGN KEY (MaSach)    REFERENCES Sach(MaSach)
);
GO


-- ============================================================
-- PHẦN 9: TRIGGER - Chặn mượn trùng cuốn sách
-- ============================================================

-- Lý do: Schema thuần không thể chặn case này vì nó là logic nghiệp vụ,
--        không phải vi phạm FK hay PK.
--
-- Cách hoạt động:
--   Khi INSERT vào ChiTietPhieuMuon, trigger kiểm tra xem cuốn sách đó
--   (MaSach + MaCuonSach) có đang xuất hiện trong một phiếu mượn khác
--   mà NgayTra vẫn còn NULL (chưa trả) không.
--   Nếu có → báo lỗi và rollback toàn bộ transaction.
--
-- Lưu ý: NgayTra = NULL là quy ước "chưa trả". Khi độc giả trả sách,
--        code cần UPDATE NgayTra = GETDATE() để trigger hoạt động đúng.
CREATE TRIGGER trg_KiemTraCuonSachDangMuon
ON ChiTietPhieuMuon
AFTER INSERT
AS
BEGIN
    SET NOCOUNT ON;

    IF EXISTS (
        SELECT 1
        FROM inserted i
        JOIN ChiTietPhieuMuon ct
            ON  ct.MaCuonSach = i.MaCuonSach
            AND ct.MaSach     = i.MaSach
            AND ct.SoPhieu   <> i.SoPhieu   -- phiếu khác
            AND ct.NgayTra   IS NULL         -- chưa trả
    )
    BEGIN
        RAISERROR(N'Cuốn sách này đang được mượn và chưa trả, không thể tạo phiếu mới!', 16, 1);
        ROLLBACK TRANSACTION;
    END
END;
GO


-- ============================================================
-- PHẦN 10: DỮ LIỆU MẪU
-- ============================================================

-- 1. LoaiDocGia
IF NOT EXISTS (SELECT 1 FROM LoaiDocGia WHERE MaLoaiDG = 'LDG90')
    INSERT INTO LoaiDocGia (MaLoaiDG, TenLoaiDG, SoSachToiDa, SoNgayToiDa)
    VALUES ('LDG90', N'Độc giả thường', 3, 14);
GO

IF NOT EXISTS (SELECT 1 FROM LoaiDocGia WHERE MaLoaiDG = 'LDG91')
    INSERT INTO LoaiDocGia (MaLoaiDG, TenLoaiDG, SoSachToiDa, SoNgayToiDa)
    VALUES ('LDG91', N'Độc giả VIP', 10, 30);
GO

-- 2. NhanVien (1 admin, 1 thủ thư)
IF NOT EXISTS (SELECT 1 FROM NhanVien WHERE MaNV = 'NV90')
    INSERT INTO NhanVien (MaNV, TenNV, DiaChi, NgaySinh, GioiTinh, DienThoai, Email)
    VALUES ('NV90', N'Nguyễn Văn Admin', N'123 Lê Lợi, Q1, TP.HCM', '1990-01-15', N'Nam', '0901111111', 'admin@thuvien.vn');
GO

IF NOT EXISTS (SELECT 1 FROM NhanVien WHERE MaNV = 'NV91')
    INSERT INTO NhanVien (MaNV, TenNV, DiaChi, NgaySinh, GioiTinh, DienThoai, Email)
    VALUES ('NV91', N'Trần Thị Thủ Thư', N'45 Nguyễn Huệ, Q1, TP.HCM', '1995-06-20', N'Nữ', '0902222222', 'thuthu@thuvien.vn');
GO

-- 3. DocGia (3 độc giả mẫu)
IF NOT EXISTS (SELECT 1 FROM DocGia WHERE MaDG = 'DG90')
    INSERT INTO DocGia (MaDG, TenDG, DiaChi, NgaySinh, GioiTinh, Email, MaLoaiDG)
    VALUES ('DG90', N'Lê Văn A', N'12 Trần Hưng Đạo, Q5, TP.HCM', '2000-03-10', N'Nam', 'levana@gmail.com', 'LDG90');
GO

IF NOT EXISTS (SELECT 1 FROM DocGia WHERE MaDG = 'DG91')
    INSERT INTO DocGia (MaDG, TenDG, DiaChi, NgaySinh, GioiTinh, Email, MaLoaiDG)
    VALUES ('DG91', N'Phạm Thị B', N'78 Cách Mạng Tháng 8, Q3, TP.HCM', '2001-09-25', N'Nữ', 'phamthib@gmail.com', 'LDG90');
GO

IF NOT EXISTS (SELECT 1 FROM DocGia WHERE MaDG = 'DG92')
    INSERT INTO DocGia (MaDG, TenDG, DiaChi, NgaySinh, GioiTinh, Email, MaLoaiDG)
    VALUES ('DG92', N'Hoàng Văn C', N'56 Điện Biên Phủ, Bình Thạnh, TP.HCM', '1998-12-05', N'Nam', 'hoangvanc@gmail.com', 'LDG91');
GO

-- 4. TaiKhoan (đăng nhập tương ứng)
IF NOT EXISTS (SELECT 1 FROM TaiKhoan WHERE MaTK = 'TK90')
    INSERT INTO TaiKhoan (MaTK, TenDangNhap, MatKhau, Role, MaDG, MaNV, TrangThai)
    VALUES ('TK90', 'admin', 'admin123', 'ADMIN', NULL, 'NV90', 'HoatDong');
GO

IF NOT EXISTS (SELECT 1 FROM TaiKhoan WHERE MaTK = 'TK91')
    INSERT INTO TaiKhoan (MaTK, TenDangNhap, MatKhau, Role, MaDG, MaNV, TrangThai)
    VALUES ('TK91', 'thuthu', 'thuthu123', 'THUTHU', NULL, 'NV91', 'HoatDong');
GO

IF NOT EXISTS (SELECT 1 FROM TaiKhoan WHERE MaTK = 'TK92')
    INSERT INTO TaiKhoan (MaTK, TenDangNhap, MatKhau, Role, MaDG, MaNV, TrangThai)
    VALUES ('TK92', 'levana', 'levana123', 'DOCGIA', 'DG90', NULL, 'HoatDong');
GO

IF NOT EXISTS (SELECT 1 FROM TaiKhoan WHERE MaTK = 'TK93')
    INSERT INTO TaiKhoan (MaTK, TenDangNhap, MatKhau, Role, MaDG, MaNV, TrangThai)
    VALUES ('TK93', 'phamthib', 'phamthib123', 'DOCGIA', 'DG91', NULL, 'HoatDong');
GO

IF NOT EXISTS (SELECT 1 FROM TaiKhoan WHERE MaTK = 'TK94')
    INSERT INTO TaiKhoan (MaTK, TenDangNhap, MatKhau, Role, MaDG, MaNV, TrangThai)
    VALUES ('TK94', 'hoangvanc', 'hoangvanc123', 'DOCGIA', 'DG92', NULL, 'HoatDong');
GO

-- ============================================================
-- TÀI KHOẢN ĐỂ TEST ĐĂNG NHẬP
-- ============================================================
-- admin     / admin123     -> ADMIN
-- thuthu    / thuthu123    -> THUTHU
-- levana    / levana123    -> DOCGIA (Lê Văn A)
-- phamthib  / phamthib123  -> DOCGIA (Phạm Thị B)
-- hoangvanc / hoangvanc123 -> DOCGIA (Hoàng Văn C)
-- ============================================================
