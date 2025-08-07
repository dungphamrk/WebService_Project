package ra.project.service.cart;

import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import ra.project.model.entity.CartItem;
import ra.project.model.entity.Product;
import ra.project.model.entity.User;
import ra.project.repository.CartItemRepository;
import ra.project.repository.ProductRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.NoSuchElementException;

@Service
public class CartServiceImp implements CartService {

    @Autowired
    private CartItemRepository cartItemRepository;

    @Autowired
    private ProductRepository productRepository;

    // ==================== GET LIST ====================
    @Override
    public List<CartItem> getCartItemsByUser(User user) {
        return cartItemRepository.findByUser(user);
    }

    // ==================== ADD OR UPDATE ====================
    @Override
    public CartItem addOrUpdateCartItem(User user, Integer productId, Integer quantity, boolean checkStock) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new NoSuchElementException("Product not found"));

        if (checkStock && product.getStock() < quantity) {
            throw new IllegalArgumentException("Not enough stock available");
        }

        // Giảm stock nếu cần
        if (checkStock) {
            product.setStock(product.getStock() - quantity);
            productRepository.save(product);
        }

        // Kiểm tra nếu đã có item trong giỏ
        CartItem existingItem = cartItemRepository.findByUserAndProduct(user, product).orElse(null);

        if (existingItem != null) {
            existingItem.setQuantity(existingItem.getQuantity() + quantity);
            existingItem.setUpdatedAt(LocalDate.now());
            return cartItemRepository.save(existingItem);
        } else {
            CartItem newItem = new CartItem();
            newItem.setUser(user);
            newItem.setProduct(product);
            newItem.setQuantity(quantity);
            newItem.setCreatedAt(LocalDate.now());
            newItem.setUpdatedAt(LocalDate.now());
            return cartItemRepository.save(newItem);
        }
    }

    // ==================== UPDATE QUANTITY ====================
    @Override
    public CartItem updateCartItem(User user, Integer cartItemId, Integer newQuantity, boolean adjustStock) {
        CartItem cartItem = getCartItemByIdAndUser(user, cartItemId);
        if (cartItem == null) throw new NoSuchElementException("Cart item not found");

        Product product = cartItem.getProduct();
        int oldQuantity = cartItem.getQuantity();

        // Điều chỉnh stock nếu cần
        if (adjustStock) {
            if (newQuantity > oldQuantity) {
                int increase = newQuantity - oldQuantity;
                if (product.getStock() < increase) {
                    throw new IllegalArgumentException("Not enough stock available");
                }
                product.setStock(product.getStock() - increase);
            } else if (newQuantity < oldQuantity) {
                int decrease = oldQuantity - newQuantity;
                product.setStock(product.getStock() + decrease);
            }
            productRepository.save(product);
        }

        // Nếu số lượng <= 0 thì xóa
        if (newQuantity <= 0) {
            cartItemRepository.delete(cartItem);
            return null;
        }

        cartItem.setQuantity(newQuantity);
        cartItem.setUpdatedAt(LocalDate.now());
        return cartItemRepository.save(cartItem);
    }

    // ==================== DELETE ITEM ====================
    @Override
    public void deleteCartItem(User user, Integer cartItemId, boolean restoreStock) {
        CartItem cartItem = getCartItemByIdAndUser(user, cartItemId);
        if (cartItem == null) throw new NoSuchElementException("Cart item not found");

        if (restoreStock) {
            Product product = cartItem.getProduct();
            product.setStock(product.getStock() + cartItem.getQuantity());
            productRepository.save(product);
        }

        cartItemRepository.delete(cartItem);
    }

    // ==================== CLEAR CART ====================
    @Override
    @Transactional
    public void clearCart(User user, boolean restoreStock) {
        List<CartItem> cartItems = getCartItemsByUser(user);

        if (restoreStock) {
            for (CartItem item : cartItems) {
                Product product = item.getProduct();
                product.setStock(product.getStock() + item.getQuantity());
                productRepository.save(product);
            }
        }

        cartItemRepository.deleteAll(cartItems);
    }

    // ==================== GET BY ID ====================
    @Override
    public CartItem getCartItemByIdAndUser(User currentUser, Integer cartItemId) {
        return cartItemRepository.findCartItemByIdAndUser(cartItemId, currentUser);
    }
}
