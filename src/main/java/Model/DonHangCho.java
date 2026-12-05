package Model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

// Đơn hàng "chờ thanh toán SePay": lưu tạm giỏ hàng + thông tin nhận hàng
// ngay trước khi hiển thị QR chuyển khoản. Chỉ khi webhook SePay xác nhận thanh toán
// thành công thì hệ thống mới tạo HoaDon thật từ bản ghi này.
@Entity
@Table(name = "DonHangCho")
public class DonHangCho {

    @Id
    @Column(name = "MaGiaoDich", length = 34)
    private String maGiaoDich;

    @Column(name = "MaDG", length = 20, nullable = false)
    private String maDG;

    @Column(name = "TenNguoiNhan", length = 100)
    private String tenNguoiNhan;

    @Column(name = "SoDienThoai", length = 15)
    private String soDienThoai;

    @Column(name = "DiaChi", length = 255)
    private String diaChi;

    @Lob
    @Column(name = "NoiDungGioHang", nullable = false)
    private String noiDungGioHang; // JSON

    @Column(name = "SoTien", precision = 18, scale = 2)
    private BigDecimal soTien;

    @Column(name = "TrangThai", length = 20)
    private String trangThai;

    @Column(name = "MaHoaDon", length = 20)
    private String maHoaDon;

    @Column(name = "ThoiGianTao")
    private LocalDateTime thoiGianTao;

    public DonHangCho() {}

    public String getMaGiaoDich() { return maGiaoDich; }
    public void setMaGiaoDich(String maGiaoDich) { this.maGiaoDich = maGiaoDich; }

    public String getMaDG() { return maDG; }
    public void setMaDG(String maDG) { this.maDG = maDG; }

    public String getTenNguoiNhan() { return tenNguoiNhan; }
    public void setTenNguoiNhan(String tenNguoiNhan) { this.tenNguoiNhan = tenNguoiNhan; }

    public String getSoDienThoai() { return soDienThoai; }
    public void setSoDienThoai(String soDienThoai) { this.soDienThoai = soDienThoai; }

    public String getDiaChi() { return diaChi; }
    public void setDiaChi(String diaChi) { this.diaChi = diaChi; }

    public String getNoiDungGioHang() { return noiDungGioHang; }
    public void setNoiDungGioHang(String noiDungGioHang) { this.noiDungGioHang = noiDungGioHang; }

    public BigDecimal getSoTien() { return soTien; }
    public void setSoTien(BigDecimal soTien) { this.soTien = soTien; }

    public String getTrangThai() { return trangThai; }
    public void setTrangThai(String trangThai) { this.trangThai = trangThai; }

    public String getMaHoaDon() { return maHoaDon; }
    public void setMaHoaDon(String maHoaDon) { this.maHoaDon = maHoaDon; }

    public LocalDateTime getThoiGianTao() { return thoiGianTao; }
    public void setThoiGianTao(LocalDateTime thoiGianTao) { this.thoiGianTao = thoiGianTao; }

	public DonHangCho(String maGiaoDich, String maDG, String tenNguoiNhan, String soDienThoai, String diaChi,
			String noiDungGioHang, BigDecimal soTien, String trangThai, String maHoaDon, LocalDateTime thoiGianTao) {
		super();
		this.maGiaoDich = maGiaoDich;
		this.maDG = maDG;
		this.tenNguoiNhan = tenNguoiNhan;
		this.soDienThoai = soDienThoai;
		this.diaChi = diaChi;
		this.noiDungGioHang = noiDungGioHang;
		this.soTien = soTien;
		this.trangThai = trangThai;
		this.maHoaDon = maHoaDon;
		this.thoiGianTao = thoiGianTao;
	}

	
    
    
}