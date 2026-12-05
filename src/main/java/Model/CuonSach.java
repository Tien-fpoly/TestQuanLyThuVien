package Model;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "CuonSach")
public class CuonSach {

    @EmbeddedId
    private CuonSachId id;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("maSach")
    @JoinColumn(name = "MaSach")
    private Sach sach;

    @Column(name = "TinhTrang", length = 100)
    private String tinhTrang;

    @Column(name = "TrangThai", length = 100)
    private String trangThai;

    // Dùng cho chức năng Thống kê: biết cuốn sách được thêm / cập nhật khi nào
    @Column(name = "NgayTao")
    private LocalDate ngayTao;

    @Column(name = "NgayCapNhat")
    private LocalDate ngayCapNhat;

    public CuonSach() {}

	public CuonSachId getId() { return id; }
	public void setId(CuonSachId id) { this.id = id; }

	public Sach getSach() { return sach; }
	public void setSach(Sach sach) { this.sach = sach; }

	public String getTinhTrang() { return tinhTrang; }
	public void setTinhTrang(String tinhTrang) { this.tinhTrang = tinhTrang; }

	public String getTrangThai() { return trangThai; }
	public void setTrangThai(String trangThai) { this.trangThai = trangThai; }

	public LocalDate getNgayTao() { return ngayTao; }
	public void setNgayTao(LocalDate ngayTao) { this.ngayTao = ngayTao; }

	public LocalDate getNgayCapNhat() { return ngayCapNhat; }
	public void setNgayCapNhat(LocalDate ngayCapNhat) { this.ngayCapNhat = ngayCapNhat; }

	public CuonSach(CuonSachId id, Sach sach, String tinhTrang, String trangThai) {
		super();
		this.id = id;
		this.sach = sach;
		this.tinhTrang = tinhTrang;
		this.trangThai = trangThai;
	}
}