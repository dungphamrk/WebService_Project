package ra.project.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.*;
import ra.project.model.dto.request.cart.CartItemRequest;
import ra.project.model.dto.request.cart.UpdateCartItemRequest;
import ra.project.model.dto.response.APIResponse;
import ra.project.model.dto.response.DataResponse;
import ra.project.model.dto.response.cart.CartItemResponse;
import ra.project.model.entity.CartItem;
import ra.project.model.entity.User;
import ra.project.repository.UserRepository;
import ra.project.security.principal.UserPrincipal;
import ra.project.service.cart.CartService;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/cart")
public class CartController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CartService cartService;

    // =============== GET CART ITEMS ===============
    @GetMapping
    public ResponseEntity<APIResponse<CartItemResponse>> getUserCartItems(
            @AuthenticationPrincipal UserPrincipal userPrincipal) {

        User currentUser = getCurrentUser(userPrincipal);
        List<CartItem> cartItems = cartService.getCartItemsByUser(currentUser);

        List<CartItemResponse> cartItemResponses = cartItems.stream()
                .map(item -> new CartItemResponse(
                        item.getId(),
                        item.getProduct().getId(),
                        item.getProduct().getName(),
                        item.getQuantity(),
                        item.getProduct().getPrice()
                ))
                .collect(Collectors.toList());

        return buildResponse(true, "Cart items retrieved successfully",
                new DataResponse<>(cartItemResponses, null), HttpStatus.OK);
    }

    // =============== ADD ITEM ===============
    @PostMapping("/items")
    public ResponseEntity<APIResponse<CartItemResponse>> addCartItem(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @RequestBody CartItemRequest cartItemRequest) {

        User currentUser = getCurrentUser(userPrincipal);

        CartItem savedCartItem = cartService.addOrUpdateCartItem(
                currentUser,
                cartItemRequest.getProductId(),
                cartItemRequest.getQuantity(),
                true
        );

        CartItemResponse cartItemResponse = new CartItemResponse(
                savedCartItem.getId(),
                savedCartItem.getProduct().getId(),
                savedCartItem.getProduct().getName(),
                savedCartItem.getQuantity(),
                savedCartItem.getProduct().getPrice()
        );

        return buildResponse(true, "Cart item added successfully",
                new DataResponse<>(Collections.singletonList(cartItemResponse), null),
                HttpStatus.CREATED);
    }

    // =============== UPDATE ITEM ===============
    @PutMapping("/items/{id}")
    public ResponseEntity<APIResponse<CartItemResponse>> updateCartItem(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @PathVariable Integer id,
            @RequestBody UpdateCartItemRequest updateCartItemRequest) {

        User currentUser = getCurrentUser(userPrincipal);

        // Sử dụng service mới: updateCartItem (có điều chỉnh stock = true)
        CartItem updatedCartItem = cartService.updateCartItem(
                currentUser,
                id,
                updateCartItemRequest.getQuantity(),
                true // luôn điều chỉnh stock khi update
        );

        CartItemResponse cartItemResponse = null;
        if (updatedCartItem != null) {
            cartItemResponse = new CartItemResponse(
                    updatedCartItem.getId(),
                    updatedCartItem.getProduct().getId(),
                    updatedCartItem.getProduct().getName(),
                    updatedCartItem.getQuantity(),
                    updatedCartItem.getProduct().getPrice()
            );
        }

        return buildResponse(true, "Cart item updated successfully",
                cartItemResponse == null
                        ? null
                        : new DataResponse<>(Collections.singletonList(cartItemResponse), null),
                HttpStatus.OK);
    }

    // =============== DELETE ITEM ===============
    @DeleteMapping("/items/{id}")
    public ResponseEntity<APIResponse<Void>> deleteCartItem(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @PathVariable Integer id) {

        User currentUser = getCurrentUser(userPrincipal);

        // Sử dụng service mới: deleteCartItem (restoreStock = true)
        cartService.deleteCartItem(currentUser, id, true);

        return buildResponse(true, "Cart item deleted successfully",
                null, HttpStatus.OK);
    }

    // =============== CLEAR CART ===============
    @DeleteMapping("/clear")
    public ResponseEntity<APIResponse<CartItemResponse>> clearCart(
            @AuthenticationPrincipal UserPrincipal userPrincipal) {

        User currentUser = getCurrentUser(userPrincipal);

        // Sử dụng service mới: clearCart (restoreStock = true)
        cartService.clearCart(currentUser, true);

        return buildResponse(true, "Your cart has been cleared successfully",
                null, HttpStatus.OK);
    }

    // ----------- Helper methods -----------
    private User getCurrentUser(UserPrincipal userPrincipal) {
        String username = userPrincipal.getUsername();
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));
    }

    private <T> ResponseEntity<APIResponse<T>> buildResponse(
            boolean success, String message, DataResponse<T> data, HttpStatus status) {
        APIResponse<T> apiResponse = new APIResponse<>(
                success, message, data, Collections.emptyList(), LocalDateTime.now());
        return new ResponseEntity<>(apiResponse, status);
    }
}
