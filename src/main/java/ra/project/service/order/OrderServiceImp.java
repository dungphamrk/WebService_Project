package ra.project.service.order;

import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ra.project.model.entity.*;
import ra.project.model.enums.OrderStatus;
import ra.project.repository.CartItemRepository;
import ra.project.repository.OrderItemRepository;
import ra.project.repository.OrderRepository;
import ra.project.repository.ProductRepository;
import ra.project.service.OrderService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
public class OrderServiceImp implements OrderService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private OrderItemRepository orderItemRepository;

    @Autowired
    private CartItemRepository cartItemRepository;

    @Autowired
    private ProductRepository productRepository;

    @Override
    public List<Order> getOrders(User user, String role) {
        if (role.contains("ROLE_ADMIN") || role.contains("ROLE_SALES")) {
            return orderRepository.findAll();
        }
        return orderRepository.findByUser(user);
    }

    @Override
    public Order getOrderById(Integer orderId, User user, String role) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new EntityNotFoundException("Order not found: " + orderId));
        if (!role.contains("ROLE_ADMIN") && !role.contains("ROLE_SALES") && !order.getUser().getId().equals(user.getId())) {
            throw new SecurityException("You do not have permission to view this order");
        }
        return order;
    }

    @Override
    @Transactional
    public Order createOrderFromCart(User user) {
        // 1. Lấy cart items
        List<CartItem> cartItems = cartItemRepository.findByUser(user);
        if (cartItems.isEmpty()) {
            throw new IllegalStateException("Cart is empty");
        }

        // 2. Tạo order mới
        Order order = Order.builder()
                .user(user)
                .status(OrderStatus.PENDING)
                .shippingAddress(user.getAddress())
                .createdAt(LocalDate.now())
                .updatedAt(LocalDate.now())
                .totalPrice(BigDecimal.ZERO) // ban đầu là 0
                .build();

        // Lưu để lấy ID
        Order savedOrder = orderRepository.save(order);

        BigDecimal totalPrice = BigDecimal.ZERO;
        List<OrderItem> orderItems = new ArrayList<>();

        // 3. Duyệt cart items để tạo order items
        for (CartItem cartItem : cartItems) {
            Product product = cartItem.getProduct();

            // Kiểm tra tồn kho
            if (product.getStock() < cartItem.getQuantity()) {
                throw new IllegalStateException("Insufficient stock for product: " + product.getName());
            }

            // Giảm tồn kho
            product.setStock(product.getStock() - cartItem.getQuantity());
            productRepository.save(product);

            // Tạo order item
            OrderItem orderItem = OrderItem.builder()
                    .order(savedOrder)
                    .product(product)
                    .quantity(cartItem.getQuantity())
                    .price(product.getPrice())
                    .build();

            orderItems.add(orderItemRepository.save(orderItem));

            // Tính tổng giá
            totalPrice = totalPrice.add(
                    product.getPrice().multiply(BigDecimal.valueOf(cartItem.getQuantity()))
            );
        }

        // 4. Gán orderItems và cập nhật totalPrice
        savedOrder.setOrderItems(orderItems);
        savedOrder.setTotalPrice(totalPrice);
        savedOrder.setUpdatedAt(LocalDate.now());

        // Lưu lại order đã hoàn chỉnh
        savedOrder = orderRepository.save(savedOrder);

        // 5. Xoá giỏ hàng
        cartItemRepository.deleteAll(cartItems);

        return savedOrder;
    }



    @Override
    @Transactional
    public void clearCart(User user) {
        List<CartItem> cartItems = cartItemRepository.findByUser(user);
        cartItemRepository.deleteAll(cartItems);
    }

    @Override
    @Transactional
    public Order updateOrderStatus(Integer orderId, String status, User user) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new EntityNotFoundException("Order not found: " + orderId));
        try {
            OrderStatus newStatus = OrderStatus.valueOf(status.toUpperCase());
            order.setStatus(newStatus);
            order.setUpdatedAt(LocalDate.now());
            return orderRepository.save(order);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid status: " + status);
        }
    }

    @Override
    @Transactional
    public Order updateOrderInfo(Integer orderId, String shippingAddress, String internalNotes, User user) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new EntityNotFoundException("Order not found: " + orderId));
        if (order.getStatus() != OrderStatus.PENDING) {
            throw new IllegalStateException("Can only update order info when status is PENDING");
        }
        order.setShippingAddress(shippingAddress);
        order.setInternalNotes(internalNotes);
        order.setUpdatedAt(LocalDate.now());
        return orderRepository.save(order);
    }

    @Override
    @Transactional
    public void deleteOrder(Integer orderId, String reason, User user) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new EntityNotFoundException("Order not found: " + orderId));
        List<OrderItem> orderItems = orderItemRepository.findByOrder(order);
        for (OrderItem orderItem : orderItems) {
            Product product = orderItem.getProduct();
            product.setStock(product.getStock() + orderItem.getQuantity());
            productRepository.save(product);
        }
        order.setStatus(OrderStatus.CANCELLED);
        order.setInternalNotes(reason);
        order.setUpdatedAt(LocalDate.now());
        orderRepository.save(order);
    }

    @Override
    public List<OrderItem> getOrderItems(Integer orderId, User user, String role) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new EntityNotFoundException("Order not found: " + orderId));
        if (!role.contains("ROLE_ADMIN") && !role.contains("ROLE_SALES") && !order.getUser().getId().equals(user.getId())) {
            throw new SecurityException("You do not have permission to view this order's items");
        }
        return orderItemRepository.findByOrder(order);
    }
}