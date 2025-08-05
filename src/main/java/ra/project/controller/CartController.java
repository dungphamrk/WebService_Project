package ra.project.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import ra.project.model.dto.request.cart.CartItemRequest;
import ra.project.model.dto.response.APIResponse;
import ra.project.model.dto.response.DataResponse;
import ra.project.model.entity.CartItem;
import ra.project.model.entity.User;
import ra.project.repository.ProductRepository;
import ra.project.repository.UserRepository;
import ra.project.security.principal.UserPrincipal;
import ra.project.service.cart.CartService;
import ra.project.service.user.UserManageService;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

@Controller
@RequestMapping("/api/cart")
public class CartController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CartService cartService;
    private UserManageService userManageService;
    @Autowired
    private ProductRepository productRepository;

    @GetMapping
    public ResponseEntity<APIResponse<CartItem>> getUserCartItems(@AuthenticationPrincipal UserPrincipal userPrincipal) {
        String username = userPrincipal.getUsername();
        User currentUser = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));
        List<CartItem> cartItems = cartService.getCartItemsByUser(currentUser);
        DataResponse<CartItem> dataResponse = new DataResponse<>(cartItems, null);
        APIResponse<CartItem> apiResponse = new APIResponse<>(
                true,
                "Cart items retrieved successfully",
                dataResponse,
                Collections.emptyList(),
                LocalDateTime.now()
        );
        return new ResponseEntity<>(apiResponse, HttpStatus.OK);
    }

    @PostMapping("/items")
    public ResponseEntity<APIResponse<CartItem>> addCartItem(@AuthenticationPrincipal UserPrincipal userPrincipal,
                                                             @RequestBody CartItemRequest cartItemRequest) {
        String username = userPrincipal.getUsername();
        User currentUser = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));
        CartItem newCartItem = CartItem.builder()
                .product(productRepository.findByProductId(cartItemRequest.getProductId()))
                .quantity(cartItemRequest.getQuantity())
                .build();
        CartItem savedCartItem = cartService.addCartItem(currentUser, newCartItem);
        DataResponse<CartItem> dataResponse = new DataResponse<>(Collections.singletonList( savedCartItem), null);
        APIResponse<CartItem> apiResponse = new APIResponse<>(
                true,
                "Cart item added successfully",
                dataResponse,
                Collections.emptyList(),
                LocalDateTime.now()
        );
        return new ResponseEntity<>(apiResponse, HttpStatus.CREATED);
    }

    @PutMapping("/items/{id}")
    public ResponseEntity<APIResponse<CartItem>> updateCartItem(@AuthenticationPrincipal UserPrincipal userPrincipal,
                                                                @PathVariable Integer id,
                                                                @RequestBody CartItem cartItem) {
        String username = userPrincipal.getUsername();
        User currentUser = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));
        CartItem updatedCartItem = cartService.updateCartItem(currentUser, id, cartItem.getQuantity());
        DataResponse<CartItem> dataResponse = new DataResponse<>(Collections.singletonList(updatedCartItem), null);
        APIResponse<CartItem> apiResponse = new APIResponse<>(
                true,
                "Cart item updated successfully",
                dataResponse,
                Collections.emptyList(),
                LocalDateTime.now()
        );
        return new ResponseEntity<>(apiResponse, HttpStatus.OK);
    }

    @DeleteMapping("/items/{id}")
    public ResponseEntity<APIResponse<Void>> deleteCartItem(@AuthenticationPrincipal UserPrincipal userPrincipal,
                                                            @PathVariable Integer id) {
        String username = userPrincipal.getUsername();
        User currentUser = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));
        cartService.deleteCartItem(currentUser, id);
        APIResponse<Void> apiResponse = new APIResponse<>(
                true,
                "Cart item deleted successfully",
                null,
                Collections.emptyList(),
                LocalDateTime.now()
        );
        return new ResponseEntity<>(apiResponse, HttpStatus.OK);
    }

    @PostMapping("/clear")
    public ResponseEntity<APIResponse<CartItem>> clearCart(@AuthenticationPrincipal UserPrincipal userPrincipal) {
        String username = userPrincipal.getUsername();
        User currentUser = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));
        currentUser.setCartItems(null);
        userManageService.updateUser(currentUser.getId(), currentUser);
        APIResponse<CartItem> apiResponse = new APIResponse<>(
                true,
                "Your cart has cleaned successfully",
                null,
                Collections.emptyList(),
                LocalDateTime.now()
        );
        return new ResponseEntity<>(apiResponse, HttpStatus.OK);
    }
}