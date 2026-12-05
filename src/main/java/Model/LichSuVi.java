package Model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

// Lịch sử giao dịch ví điện tử của độc giả (hoàn tiền hủy đơn / thanh
// toán bằng ví). Chỉ để tra soát, không ảnh hưởng logic tính số dư
// (số dư thật lưu trực tiếp ở DocGia.soDuVi).
@Entity
@Table(name = "LichSuVi")
public class LichSuVi {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "MaGD")
    private Integer maGD;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "MaDG", nullable = false)
    private DocGia docGia;

    @Column(name = "SoTien", precision = 18, scale = 2)
    private BigDecimal soTien; // dương = cộng, âm = trừ

    @Column(name = "LoaiGiaoDich", length = 50)
    private String loaiGiaoDich;

    @Column(name = "MaHoaDonLienQuan", length = 20)
    private String maHoaDonLienQuan;

    @Column(name = "ThoiGian")
    private LocalDateTime thoiGian;

    public LichSuVi() {}

    public LichSuVi(DocGia docGia, BigDecimal soTien, String loaiGiaoDich, String maHoaDonLienQuan) {
        this.docGia = docGia;
        this.soTien = soTien;
        this.loaiGiaoDich = loaiGiaoDich;
        this.maHoaDonLienQuan = maHoaDonLienQuan;
        this.thoiGian = LocalDateTime.now();
    }

    public Integer getMaGD() { return maGD; }
    public void setMaGD(Integer maGD) { this.maGD = maGD; }

    public DocGia getDocGia() { return docGia; }
    public void setDocGia(DocGia docGia) { this.docGia = docGia; }

    public BigDecimal getSoTien() { return soTien; }
    public void setSoTien(BigDecimal soTien) { this.soTien = soTien; }

    public String getLoaiGiaoDich() { return loaiGiaoDich; }
    public void setLoaiGiaoDich(String loaiGiaoDich) { this.loaiGiaoDich = loaiGiaoDich; }

    public String getMaHoaDonLienQuan() { return maHoaDonLienQuan; }
    public void setMaHoaDonLienQuan(String maHoaDonLienQuan) { this.maHoaDonLienQuan = maHoaDonLienQuan; }

    public LocalDateTime getThoiGian() { return thoiGian; }
    public void setThoiGian(LocalDateTime thoiGian) { this.thoiGian = thoiGian; }

    // JSTL <fmt:formatDate> chỉ format được java.util.Date, không format
    // trực tiếp được LocalDateTime - getter này chuyển đổi để JSP dùng.
    public java.util.Date getThoiGianAsDate() {
        return thoiGian != null
                ? java.util.Date.from(thoiGian.atZone(java.time.ZoneId.systemDefault()).toInstant())
                : null;
    }
}