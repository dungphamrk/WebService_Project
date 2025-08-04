package ra.project.service.cart;

import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import ra.project.model.entity.CartItem;
import ra.project.model.entity.User;
import ra.project.repository.CartItemRepository;

import java.time.LocalDate;
import java.util.List;

@Service
public class CartServiceImp implements CartService {

    @Autowired
    private CartItemRepository cartItemRepository;

    @Override
    public List<CartItem> getCartItemsByUser(User user) {
        return cartItemRepository.findByUser(user);
    }

    @Override
    public CartItem addCartItem(User user, CartItem cartItem) {
        // Kiểm tra xem sản phẩm đã có trong giỏ hàng chưa
        CartItem existingItem = cartItemRepository.findByUserAndProduct(user, cartItem.getProduct())
                .orElse(null);
        if (existingItem != null) {
            // Nếu đã có, tăng số lượng
            existingItem.setQuantity(existingItem.getQuantity() + cartItem.getQuantity());
            existingItem.setUpdatedAt(LocalDate.now());
            return cartItemRepository.save(existingItem);
        } else {
            // Nếu chưa có, tạo mới
            cartItem.setUser(user);
            cartItem.setCreatedAt(LocalDate.now());
            cartItem.setUpdatedAt(LocalDate.now());
            return cartItemRepository.save(cartItem);
        }
    }

    @Override
    @Transactional
    public void clearCart(User user) {
        List<CartItem> cartItems = cartItemRepository.findByUser(user);
        cartItemRepository.deleteAll(cartItems);
    }

    @Override
    public CartItem updateCartItem(User user, Integer cartItemId, Integer quantity) {
        CartItem cartItem = cartItemRepository.findById(cartItemId)
                .orElseThrow(() -> new EntityNotFoundException("Cart item not found: " + cartItemId));
        if (!cartItem.getUser().getId().equals(user.getId())) {
            throw new SecurityException("You do not have permission to update this cart item");
        }
        if (quantity <= 0) {
            cartItemRepository.delete(cartItem);
            return cartItem;
        }
        cartItem.setQuantity(quantity);
        cartItem.setUpdatedAt(LocalDate.now());
        return cartItemRepository.save(cartItem);
    }

    @Override
    public void deleteCartItem(User user, Integer cartItemId) {
        CartItem cartItem = cartItemRepository.findById(cartItemId)
                .orElseThrow(() -> new EntityNotFoundException("Cart item not found: " + cartItemId));
        if (!cartItem.getUser().getId().equals(user.getId())) {
            throw new SecurityException("You do not have permission to delete this cart item");
        }
        cartItemRepository.delete(cartItem);
    }
}