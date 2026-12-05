package Model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class Cart implements Serializable {

    private List<CartItem> items = new ArrayList<>();

    public Cart() {
    }

    public List<CartItem> getItems() {
        return items;
    }

    public void setItems(List<CartItem> items) {
        this.items = items;
    }

    // ==========================
    // Thêm sản phẩm vào giỏ
    // ==========================
    public void add(Sach sach) {

        for (CartItem item : items) {

            if (item.getSach().getMaSach().equals(sach.getMaSach())) {

                item.tangSoLuong();
                return;

            }

        }

        items.add(new CartItem(sach, 1));

    }

    // ==========================
    // Thêm sản phẩm vào giỏ với số lượng chỉ định
    // ==========================
    public void add(Sach sach, int soLuong) {

        for (CartItem item : items) {

            if (item.getSach().getMaSach().equals(sach.getMaSach())) {

                item.setSoLuong(item.getSoLuong() + soLuong);
                return;

            }

        }

        items.add(new CartItem(sach, soLuong));

    }

    // ==========================
    // Số lượng 1 sách đang có trong giỏ (0 nếu chưa có)
    // ==========================
    public int getSoLuongTrongGio(String maSach) {

        for (CartItem item : items) {

            if (item.getSach().getMaSach().equals(maSach)) {

                return item.getSoLuong();

            }

        }

        return 0;

    }

    // ==========================
    // Xóa sản phẩm
    // ==========================
    public void remove(String maSach) {

        items.removeIf(item ->
                item.getSach().getMaSach().equals(maSach));

    }

    // ==========================
    // Cập nhật số lượng
    // ==========================
    public void update(String maSach, int soLuong) {

        for (CartItem item : items) {

            if (item.getSach().getMaSach().equals(maSach)) {

                item.setSoLuong(soLuong);

                break;
            }

        }

    }

    // ==========================
    // Xóa toàn bộ giỏ hàng
    // ==========================
    public void clear() {

        items.clear();

    }

    // ==========================
    // Tổng số lượng sản phẩm
    // ==========================
    public int getTongSoLuong() {

        int tong = 0;

        for (CartItem item : items) {

            tong += item.getSoLuong();

        }

        return tong;

    }

    // ==========================
    // Tổng tiền
    // ==========================
    public BigDecimal getTongTien() {

        BigDecimal tong = BigDecimal.ZERO;

        for (CartItem item : items) {

            tong = tong.add(item.getThanhTien());

        }

        return tong;

    }

    // ==========================
    // Kiểm tra giỏ hàng rỗng
    // ==========================
    public boolean isEmpty() {

        return items.isEmpty();

    }

}