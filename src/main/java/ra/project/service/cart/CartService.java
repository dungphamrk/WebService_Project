package ra.project.service.cart;

import ra.project.model.entity.CartItem;
import ra.project.model.entity.User;

import java.util.List;

public interface CartService {
    // Lấy danh sách cart item theo user
    List<CartItem> getCartItemsByUser(User user);

    // Thêm hoặc cập nhật cart item, có tùy chọn kiểm tra/trừ stock
    CartItem addOrUpdateCartItem(User user, Integer productId, Integer quantity, boolean checkStock);

    // Cập nhật số lượng cart item, có tùy chọn điều chỉnh stock
    CartItem updateCartItem(User user, Integer cartItemId, Integer quantity, boolean adjustStock);

    // Xóa một cart item, có tùy chọn trả lại stock
    void deleteCartItem(User user, Integer cartItemId, boolean restoreStock);

    // Xóa toàn bộ cart, có tùy chọn trả lại stock
    void clearCart(User user, boolean restoreStock);

    // Lấy cart item theo id và user
    CartItem getCartItemByIdAndUser(User currentUser, Integer cartItemId);
}
