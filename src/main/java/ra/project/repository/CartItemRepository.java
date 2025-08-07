package ra.project.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ra.project.model.entity.CartItem;
import ra.project.model.entity.Product;
import ra.project.model.entity.User;

import java.util.List;
import java.util.Optional;

public interface CartItemRepository extends JpaRepository<CartItem, Integer> {
    List<CartItem> findByUser(User user);
    Optional<CartItem> findByUserAndProduct(User user, Product product);

    CartItem findCartItemByIdAndUser(Integer id, User user);
}