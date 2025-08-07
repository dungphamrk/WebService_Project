package ra.project.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import ra.project.model.dto.request.order.OrderUpdateRequest;
import ra.project.model.dto.response.APIResponse;
import ra.project.model.dto.response.DataResponse;
import ra.project.model.dto.response.order.OrderItemResponse;
import ra.project.model.dto.response.order.OrderResponse;
import ra.project.model.entity.Order;
import ra.project.model.entity.OrderItem;
import ra.project.model.entity.User;
import ra.project.security.principal.UserPrincipal;
import ra.project.service.OrderService;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @GetMapping
    public ResponseEntity<APIResponse<OrderResponse>> getOrders(
            @AuthenticationPrincipal UserPrincipal userPrincipal) {
        User user = userPrincipal.getUser();
        String role = userPrincipal.getAuthorities().toString();
        List<Order> orders = orderService.getOrders(user, role);
        List<OrderResponse> orderResponses = orders.stream()
                .map(order -> new OrderResponse(
                        order.getId(),
                        order.getTotalPrice(),
                        order.getShippingAddress(),
                        order.getCreatedAt(),
                        order.getStatus(),
                        order.getOrderItems().stream()
                                .map(item -> new OrderItemResponse(
                                        item.getProduct().getName(),
                                        item.getQuantity(),
                                        item.getPrice()
                                ))
                                .collect(Collectors.toList())
                ))
                .collect(Collectors.toList());
        DataResponse<OrderResponse> dataResponse = new DataResponse<>(orderResponses, null);
        APIResponse<OrderResponse> apiResponse = new APIResponse<>(
                true,
                "Orders retrieved successfully",
                dataResponse,
                Collections.emptyList(),
                LocalDateTime.now()
        );
        return new ResponseEntity<>(apiResponse, HttpStatus.OK);
    }

    @GetMapping("/{id}")
    public ResponseEntity<APIResponse<OrderResponse>> getOrderById(@AuthenticationPrincipal UserPrincipal userPrincipal,
                                                                   @PathVariable Integer id) {
        User user = userPrincipal.getUser();
        String role = userPrincipal.getAuthorities().toString();
        Order order = orderService.getOrderById(id, user, role);
        OrderResponse orderResponse = new OrderResponse(
                order.getId(),
                order.getTotalPrice(),
                order.getShippingAddress(),
                order.getCreatedAt(),
                order.getStatus(),
                order.getOrderItems().stream()
                        .map(item -> new OrderItemResponse(
                                item.getProduct().getName(),
                                item.getQuantity(),
                                item.getPrice()
                        ))
                        .collect(Collectors.toList())
        );
        DataResponse<OrderResponse> dataResponse = new DataResponse<>(Collections.singletonList(orderResponse), null);
        APIResponse<OrderResponse> apiResponse = new APIResponse<>(
                true,
                "Order retrieved successfully",
                dataResponse,
                Collections.emptyList(),
                LocalDateTime.now()
        );
        return new ResponseEntity<>(apiResponse, HttpStatus.OK);
    }

    @PostMapping
    public ResponseEntity<APIResponse<OrderResponse>> createOrder(@AuthenticationPrincipal UserPrincipal userPrincipal) {
        User user = userPrincipal.getUser();
        Order order = orderService.createOrderFromCart(user);
        OrderResponse orderResponse = new OrderResponse(
                order.getId(),
                order.getTotalPrice(),
                order.getShippingAddress(),
                order.getCreatedAt(),
                order.getStatus(),
                order.getOrderItems().stream()
                        .map(item -> new OrderItemResponse(
                                item.getProduct().getName(),
                                item.getQuantity(),
                                item.getPrice()
                        ))
                        .collect(Collectors.toList())
        );
        DataResponse<OrderResponse> dataResponse = new DataResponse<>(Collections.singletonList(orderResponse), null);
        APIResponse<OrderResponse> apiResponse = new APIResponse<>(
                true,
                "Order created successfully",
                dataResponse,
                Collections.emptyList(),
                LocalDateTime.now()
        );
        return new ResponseEntity<>(apiResponse, HttpStatus.CREATED);
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<APIResponse<OrderResponse>> updateOrderStatus(@AuthenticationPrincipal UserPrincipal userPrincipal,
                                                                        @PathVariable Integer id,
                                                                        @RequestBody String status) {
        User user = userPrincipal.getUser();
        Order order = orderService.updateOrderStatus(id, status, user);
        OrderResponse orderResponse = new OrderResponse(
                order.getId(),
                order.getTotalPrice(),
                order.getShippingAddress(),
                order.getCreatedAt(),
                order.getStatus(),
                order.getOrderItems().stream()
                        .map(item -> new OrderItemResponse(
                                item.getProduct().getName(),
                                item.getQuantity(),
                                item.getPrice()
                        ))
                        .collect(Collectors.toList())
        );
        DataResponse<OrderResponse> dataResponse = new DataResponse<>(Collections.singletonList(orderResponse), null);
        APIResponse<OrderResponse> apiResponse = new APIResponse<>(
                true,
                "Order status updated successfully",
                dataResponse,
                Collections.emptyList(),
                LocalDateTime.now()
        );
        return new ResponseEntity<>(apiResponse, HttpStatus.OK);
    }

    @PutMapping("/{id}")
    public ResponseEntity<APIResponse<OrderResponse>> updateOrderInfo(@AuthenticationPrincipal UserPrincipal userPrincipal,
                                                                      @PathVariable Integer id,
                                                                      @RequestBody OrderUpdateRequest request) {
        User user = userPrincipal.getUser();
        Order order = orderService.updateOrderInfo(id, request.getShippingAddress(), request.getInternalNotes(), user);
        OrderResponse orderResponse = new OrderResponse(
                order.getId(),
                order.getTotalPrice(),
                order.getShippingAddress(),
                order.getCreatedAt(),
                order.getStatus(),
                order.getOrderItems().stream()
                        .map(item -> new OrderItemResponse(
                                item.getProduct().getName(),
                                item.getQuantity(),
                                item.getPrice()
                        ))
                        .collect(Collectors.toList())
        );
        DataResponse<OrderResponse> dataResponse = new DataResponse<>(Collections.singletonList(orderResponse), null);
        APIResponse<OrderResponse> apiResponse = new APIResponse<>(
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
    public ResponseEntity<APIResponse<OrderItemResponse>> getOrderItems(@AuthenticationPrincipal UserPrincipal userPrincipal,
                                                                   @PathVariable Integer id) {
        User user = userPrincipal.getUser();
        String role = userPrincipal.getAuthorities().toString();
        List<OrderItem> orderItems = orderService.getOrderItems(id, user, role);
        List<OrderItemResponse> OrderItemResponses = orderItems.stream()
                .map(item -> new OrderItemResponse(
                        item.getProduct().getName(),
                        item.getQuantity(),
                        item.getPrice()
                ))
                .collect(Collectors.toList());
        DataResponse<OrderItemResponse> dataResponse = new DataResponse<>(OrderItemResponses, null);
        APIResponse<OrderItemResponse> apiResponse = new APIResponse<>(
                true,
                "Order items retrieved successfully",
                dataResponse,
                Collections.emptyList(),
                LocalDateTime.now()
        );
        return new ResponseEntity<>(apiResponse, HttpStatus.OK);
    }
}