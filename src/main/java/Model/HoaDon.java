package Model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
@Entity
@Table(name = "HoaDon")
public class HoaDon {

    @Id
    @Column(name = "MaHoaDon", length = 20)
    private String maHoaDon;

    @Column(name = "NgayLap", nullable = false)
    private LocalDate ngayLap;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "MaDG")
    private DocGia docGia;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "MaNV")
    private NhanVien nhanVien;

    @Column(name = "TongTien", precision = 18, scale = 2)
    private BigDecimal tongTien;

    @Column(name = "TenNguoiNhan", length = 100)
    private String tenNguoiNhan;

    @Column(name = "SoDienThoai", length = 15)
    private String soDienThoai;

    @Column(name = "DiaChi", length = 255)
    private String diaChi;

    @Column(name = "TrangThai", length = 30)
    private String trangThai;

    @Column(name = "PhuongThucThanhToan", length = 30)
    private String phuongThucThanhToan;

    @Column(name = "LyDoHuy", length = 255)
    private String lyDoHuy;

    public HoaDon() {}

    public HoaDon(String maHoaDon, LocalDate ngayLap, DocGia docGia, NhanVien nhanVien, BigDecimal tongTien) {
        this.maHoaDon = maHoaDon;
        this.ngayLap = ngayLap;
        this.docGia = docGia;
        this.nhanVien = nhanVien;
        this.tongTien = tongTien;
    }

 // Dùng cho JSP: fmt:formatDate không hỗ trợ LocalDate, nên format sẵn ở đây
    public String getNgayLapFormatted() {
        return ngayLap != null ? ngayLap.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) : "";
    }
    
    public String getMaHoaDon() { return maHoaDon; }
    public void setMaHoaDon(String maHoaDon) { this.maHoaDon = maHoaDon; }

    public LocalDate getNgayLap() { return ngayLap; }
    public void setNgayLap(LocalDate ngayLap) { this.ngayLap = ngayLap; }

    public DocGia getDocGia() { return docGia; }
    public void setDocGia(DocGia docGia) { this.docGia = docGia; }

    public NhanVien getNhanVien() { return nhanVien; }
    public void setNhanVien(NhanVien nhanVien) { this.nhanVien = nhanVien; }

    public BigDecimal getTongTien() { return tongTien; }
    public void setTongTien(BigDecimal tongTien) { this.tongTien = tongTien; }

    public String getTenNguoiNhan() { return tenNguoiNhan; }
    public void setTenNguoiNhan(String tenNguoiNhan) { this.tenNguoiNhan = tenNguoiNhan; }

    public String getSoDienThoai() { return soDienThoai; }
    public void setSoDienThoai(String soDienThoai) { this.soDienThoai = soDienThoai; }

    public String getDiaChi() { return diaChi; }
    public void setDiaChi(String diaChi) { this.diaChi = diaChi; }

    public String getTrangThai() { return trangThai; }
    public void setTrangThai(String trangThai) { this.trangThai = trangThai; }

    public String getPhuongThucThanhToan() { return phuongThucThanhToan; }
    public void setPhuongThucThanhToan(String phuongThucThanhToan) { this.phuongThucThanhToan = phuongThucThanhToan; }

    public String getLyDoHuy() { return lyDoHuy; }
    public void setLyDoHuy(String lyDoHuy) { this.lyDoHuy = lyDoHuy; }
}