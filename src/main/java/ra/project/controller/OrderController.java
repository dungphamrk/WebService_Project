package ra.project.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import ra.project.model.dto.request.order.OrderUpdateRequest;
import ra.project.model.dto.response.APIResponse;
import ra.project.model.dto.response.DataResponse;
import ra.project.model.entity.Order;
import ra.project.model.entity.OrderItem;
import ra.project.model.entity.User;
import ra.project.security.principal.UserPrincipal;
import ra.project.service.OrderService;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @GetMapping
    public ResponseEntity<APIResponse<Order>> getOrders(@AuthenticationPrincipal UserPrincipal userPrincipal) {
        User user = userPrincipal.getUser();
        String role = userPrincipal.getAuthorities().toString();
        List<Order> orders = orderService.getOrders(user, role);
        DataResponse<Order> dataResponse = new DataResponse<>(orders, null);
        APIResponse<Order> apiResponse = new APIResponse<>(
                true,
                "Orders retrieved successfully",
                dataResponse,
                Collections.emptyList(),
                LocalDateTime.now()
        );
        return new ResponseEntity<>(apiResponse, HttpStatus.OK);
    }

    @GetMapping("/{id}")
    public ResponseEntity<APIResponse<Order>> getOrderById(@AuthenticationPrincipal UserPrincipal userPrincipal,
                                                           @PathVariable Integer id) {
        User user = userPrincipal.getUser();
        String role = userPrincipal.getAuthorities().toString();
        Order order = orderService.getOrderById(id, user, role);
        DataResponse<Order> dataResponse = new DataResponse<>(Collections.singletonList(order), null);
        APIResponse<Order> apiResponse = new APIResponse<>(
                true,
                "Order retrieved successfully",
                dataResponse,
                Collections.emptyList(),
                LocalDateTime.now()
        );
        return new ResponseEntity<>(apiResponse, HttpStatus.OK);
    }

    @PostMapping
    public ResponseEntity<APIResponse<Order>> createOrder(@AuthenticationPrincipal UserPrincipal userPrincipal) {
        User user = userPrincipal.getUser();
        Order order = orderService.createOrderFromCart(user);
        DataResponse<Order> dataResponse = new DataResponse<>(Collections.singletonList(order), null);
        APIResponse<Order> apiResponse = new APIResponse<>(
                true,
                "Order created successfully",
                dataResponse,
                Collections.emptyList(),
                LocalDateTime.now()
        );
        return new ResponseEntity<>(apiResponse, HttpStatus.CREATED);
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<APIResponse<Order>> updateOrderStatus(@AuthenticationPrincipal UserPrincipal userPrincipal,
                                                                @PathVariable Integer id,
                                                                @RequestBody String status) {
        User user = userPrincipal.getUser();
        Order order = orderService.updateOrderStatus(id, status, user);
        DataResponse<Order> dataResponse = new DataResponse<>(Collections.singletonList(order), null);
        APIResponse<Order> apiResponse = new APIResponse<>(
                true,
                "Order status updated successfully",
                dataResponse,
                Collections.emptyList(),
                LocalDateTime.now()
        );
        return new ResponseEntity<>(apiResponse, HttpStatus.OK);
    }

    @PutMapping("/{id}")
    public ResponseEntity<APIResponse<Order>> updateOrderInfo(@AuthenticationPrincipal UserPrincipal userPrincipal,
                                                              @PathVariable Integer id,
                                                              @RequestBody OrderUpdateRequest request) {
        User user = userPrincipal.getUser();
        Order order = orderService.updateOrderInfo(id, request.getShippingAddress(), request.getInternalNotes(), user);
        DataResponse<Order> dataResponse = new DataResponse<>(Collections.singletonList(order), null);
        APIResponse<Order> apiResponse = new APIResponse<>(
                true,
                "Order updated successfully",
                dataResponse,
                Collections.emptyList(),
                LocalDateTime.now()
        );
        return new ResponseEntity<>(apiResponse, HttpStatus.OK);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<APIResponse<Void>> deleteOrder(@AuthenticationPrincipal UserPrincipal userPrincipal,
                                                         @PathVariable Integer id,
                                                         @RequestBody String reason) {
        User user = userPrincipal.getUser();
        orderService.deleteOrder(id, reason, user);
        APIResponse<Void> apiResponse = new APIResponse<>(
                true,
                "Order deleted successfully",
                null,
                Collections.emptyList(),
                LocalDateTime.now()
        );
        return new ResponseEntity<>(apiResponse, HttpStatus.OK);
    }

    @GetMapping("/{id}/items")
    public ResponseEntity<APIResponse<OrderItem>> getOrderItems(@AuthenticationPrincipal UserPrincipal userPrincipal,
                                                                      @PathVariable Integer id) {
        User user = userPrincipal.getUser();
        String role = userPrincipal.getAuthorities().toString();
        List<OrderItem> orderItems = orderService.getOrderItems(id, user, role);
        DataResponse<OrderItem> dataResponse = new DataResponse<>(orderItems, null);
        APIResponse<OrderItem> apiResponse = new APIResponse<>(
                true,
                "Order items retrieved successfully",
                dataResponse,
                Collections.emptyList(),
                LocalDateTime.now()
        );
        return new ResponseEntity<>(apiResponse, HttpStatus.OK);
    }
}