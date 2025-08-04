package ra.project.service.cart;

import ra.project.model.entity.CartItem;
import ra.project.model.entity.User;

import java.util.List;

public interface CartService {
    List<CartItem> getCartItemsByUser(User user);
    CartItem addCartItem(User user, CartItem cartItem);
    CartItem updateCartItem(User user, Integer cartItemId, Integer quantity);
    void deleteCartItem(User user, Integer cartItemId);
    void clearCart(User user);
}