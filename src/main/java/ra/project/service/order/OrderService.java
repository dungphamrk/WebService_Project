package ra.project.service;

import ra.project.model.entity.Order;
import ra.project.model.entity.OrderItem;
import ra.project.model.entity.User;

import java.util.List;

public interface OrderService {
    List<Order> getOrders(User user, String role);
    Order getOrderById(Integer orderId, User user, String role);
    Order createOrderFromCart(User user);
    void clearCart(User user);
    Order updateOrderStatus(Integer orderId, String status, User user);
    Order updateOrderInfo(Integer orderId, String shippingAddress, String internalNotes, User user);
    void deleteOrder(Integer orderId, String reason, User user);
    List<OrderItem> getOrderItems(Integer orderId, User user, String role);
}