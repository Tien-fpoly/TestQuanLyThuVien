package Model;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "DocGia")
public class DocGia {
    @Id
    @Column(name = "MaDG", length = 20)
    private String maDG;

    @Column(name = "TenDG", nullable = false, length = 100)
    private String tenDG;

    @Column(name = "DiaChi", length = 200)
    private String diaChi;

    @Column(name = "NgaySinh")
    private LocalDate ngaySinh;

    @Column(name = "GioiTinh", length = 10)
    private String gioiTinh;

    @Column(name = "Email", length = 100)
    private String email;
    
    @Column(name = "Avatar", length = 500)
    private String avatar;

    @Column(name = "SoDuVi", precision = 18, scale = 2)
    private java.math.BigDecimal soDuVi = java.math.BigDecimal.ZERO;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "MaLoaiDG")
    private LoaiDocGia loaiDocGia;

    public DocGia() {}

	public String getMaDG() {
		return maDG;
	}

	public void setMaDG(String maDG) {
		this.maDG = maDG;
	}

	public String getTenDG() {
		return tenDG;
	}

	public void setTenDG(String tenDG) {
		this.tenDG = tenDG;
	}

	public String getDiaChi() {
		return diaChi;
	}

	public void setDiaChi(String diaChi) {
		this.diaChi = diaChi;
	}

	public LocalDate getNgaySinh() {
		return ngaySinh;
	}

	public void setNgaySinh(LocalDate ngaySinh) {
		this.ngaySinh = ngaySinh;
	}

	public String getGioiTinh() {
		return gioiTinh;
	}

	public void setGioiTinh(String gioiTinh) {
		this.gioiTinh = gioiTinh;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public LoaiDocGia getLoaiDocGia() {
		return loaiDocGia;
	}

	public void setLoaiDocGia(LoaiDocGia loaiDocGia) {
		this.loaiDocGia = loaiDocGia;
	}

	public String getAvatar() {
		return avatar;
	}

	public void setAvatar(String avatar) {
		this.avatar = avatar;
	}

	public java.math.BigDecimal getSoDuVi() {
		return soDuVi;
	}

	public void setSoDuVi(java.math.BigDecimal soDuVi) {
		this.soDuVi = soDuVi;
	}

	public DocGia(String maDG, String tenDG, String diaChi, LocalDate ngaySinh, String gioiTinh, String email,
			String avatar, LoaiDocGia loaiDocGia) {
		super();
		this.maDG = maDG;
		this.tenDG = tenDG;
		this.diaChi = diaChi;
		this.ngaySinh = ngaySinh;
		this.gioiTinh = gioiTinh;
		this.email = email;
		this.avatar = avatar;
		this.loaiDocGia = loaiDocGia;
	}
	
	

}