package Model;
import java.math.BigDecimal;
import Model.Sach;
import java.io.Serializable;

public class CartItem implements Serializable {

    private Sach sach;
    private int soLuong;

    public CartItem() {
    }

    public CartItem(Sach sach, int soLuong) {
        this.sach = sach;
        this.soLuong = soLuong;
    }

    public Sach getSach() {
        return sach;
    }

    public void setSach(Sach sach) {
        this.sach = sach;
    }

    public int getSoLuong() {
        return soLuong;
    }

    public void setSoLuong(int soLuong) {
        this.soLuong = soLuong;
    }

    public BigDecimal getThanhTien() {
        return sach.getDonGia().multiply(BigDecimal.valueOf(soLuong));
    }

    // Tăng số lượng
    public void tangSoLuong() {
        this.soLuong++;
    }

    // Giảm số lượng
    public void giamSoLuong() {
        if (this.soLuong > 1) {
            this.soLuong--;
        }
    }

    @Override
    public String toString() {
        return "CartItem{" +
                "maSach=" + sach.getMaSach() +
                ", tenSach=" + sach.getTenSach() +
                ", soLuong=" + soLuong +
                ", donGia=" + sach.getDonGia() +
                '}';
    }
}