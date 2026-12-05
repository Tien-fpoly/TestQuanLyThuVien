package Model;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "PhieuMuon")
public class PhieuMuon {
    @Id
    @Column(name = "SoPhieu", length = 20)
    private String soPhieu;

    @Column(name = "NgayMuon")
    private LocalDate ngayMuon;

    @Column(name = "NgayHetHan")
    private LocalDate ngayHetHan;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "MaNV")
    private NhanVien nhanVien;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "MaDG")
    private DocGia docGia;
    
    @Column(name = "TienCoc", precision = 18, scale = 2)
    private java.math.BigDecimal tienCoc;

    @Column(name = "TrangThaiCoc", length = 50)
    private String trangThaiCoc; // "Chưa nhận cọc" / "Đã nhận cọc" / "Đã hoàn cọc"

    @Column(name = "TrangThaiHuy", length = 50)
    private String trangThaiHuy; // null / "Chờ duyệt hủy" / "Đã hủy" / "Từ chối hủy"

    @Column(name = "SoTienHoanCoc", precision = 18, scale = 2)
    private java.math.BigDecimal soTienHoanCoc;

    public PhieuMuon() {}

	public String getSoPhieu() {
		return soPhieu;
	}

	public void setSoPhieu(String soPhieu) {
		this.soPhieu = soPhieu;
	}

	public LocalDate getNgayMuon() {
		return ngayMuon;
	}

	public void setNgayMuon(LocalDate ngayMuon) {
		this.ngayMuon = ngayMuon;
	}

	public LocalDate getNgayHetHan() {
		return ngayHetHan;
	}

	public void setNgayHetHan(LocalDate ngayHetHan) {
		this.ngayHetHan = ngayHetHan;
	}

	public NhanVien getNhanVien() {
		return nhanVien;
	}

	public void setNhanVien(NhanVien nhanVien) {
		this.nhanVien = nhanVien;
	}

	public DocGia getDocGia() {
		return docGia;
	}

	public void setDocGia(DocGia docGia) {
		this.docGia = docGia;
	}
	

	public java.math.BigDecimal getTienCoc() {
		return tienCoc;
	}

	public void setTienCoc(java.math.BigDecimal tienCoc) {
		this.tienCoc = tienCoc;
	}

	public String getTrangThaiCoc() {
		return trangThaiCoc;
	}

	public void setTrangThaiCoc(String trangThaiCoc) {
		this.trangThaiCoc = trangThaiCoc;
	}

	public String getTrangThaiHuy() {
		return trangThaiHuy;
	}

	public void setTrangThaiHuy(String trangThaiHuy) {
		this.trangThaiHuy = trangThaiHuy;
	}

	public java.math.BigDecimal getSoTienHoanCoc() {
		return soTienHoanCoc;
	}

	public void setSoTienHoanCoc(java.math.BigDecimal soTienHoanCoc) {
		this.soTienHoanCoc = soTienHoanCoc;
	}

	public PhieuMuon(String soPhieu, LocalDate ngayMuon, LocalDate ngayHetHan, NhanVien nhanVien, DocGia docGia,
			BigDecimal tienCoc, String trangThaiCoc, String trangThaiHuy, BigDecimal soTienHoanCoc) {
		super();
		this.soPhieu = soPhieu;
		this.ngayMuon = ngayMuon;
		this.ngayHetHan = ngayHetHan;
		this.nhanVien = nhanVien;
		this.docGia = docGia;
		this.tienCoc = tienCoc;
		this.trangThaiCoc = trangThaiCoc;
		this.trangThaiHuy = trangThaiHuy;
		this.soTienHoanCoc = soTienHoanCoc;
	}

	
}