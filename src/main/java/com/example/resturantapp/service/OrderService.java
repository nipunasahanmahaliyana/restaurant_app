package com.example.resturantapp.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import com.example.resturantapp.dto.OrderDTO;
import com.example.resturantapp.dto.OrderItemDTO;
import com.example.resturantapp.models.Customer;
import com.example.resturantapp.models.MenuItem;
import com.example.resturantapp.models.Order;
import com.example.resturantapp.models.Order.OrderStatus;
import com.example.resturantapp.models.OrderItem;
import com.example.resturantapp.models.OrderItem.PortionType;
import com.example.resturantapp.repository.CustomerRepo;
import com.example.resturantapp.repository.MenuItemRepo;
import com.example.resturantapp.repository.OrderRepo;
import com.example.resturantapp.websocket.WebSocketService;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class OrderService {
    private final OrderRepo orderRepository;
    private final MenuItemRepo menuitemRepository;
    private final CustomerRepo customerRepository;
    private final WebSocketService webSocketService;

    @Transactional
    public Order createOrder(OrderDTO orderDTO) {
        Order order = new Order();
        // Set customer if provided
        if (orderDTO.getCustomerid() != null) {
            Customer customer = customerRepository.findById(orderDTO.getCustomerid())
                    .orElseThrow(() -> new RuntimeException("Customer not found"));
            order.setCustomer(customer);
        }

        order.setCustomername(orderDTO.getCustomername());
        order.setPhonenumber(orderDTO.getPhonenumber());
        order.setOrdertype(orderDTO.getOrdertype());
        order.setTablenumber(orderDTO.getTablenumber());
        order.setStatus(OrderStatus.PENDING);

        List<OrderItem> orderItems = new ArrayList<>();
        double totalPrice = 0.0;
        for (OrderItemDTO itemDTO : orderDTO.getItems()) {
            MenuItem menuitem = menuitemRepository.findById(itemDTO.getMenuitemid())
                    .orElseThrow(() -> new RuntimeException("Menu item not found: " + itemDTO.getMenuitemid()));

            if (!menuitem.getIsAvailable()) {
                throw new RuntimeException("Menu item not available: " + menuitem.getMenuitemname());
            }

            double price = getPriceForPortion(menuitem, itemDTO.getPortiontype());
            double itemTotal = price * itemDTO.getQuantity();
            totalPrice += itemTotal;

            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(order);
            orderItem.setMenuitem(menuitem);
            orderItem.setPortiontype(itemDTO.getPortiontype());
            orderItem.setQuantity(itemDTO.getQuantity());
            orderItem.setPrice(price);

            orderItems.add(orderItem);
        }

        order.setItems(orderItems);
        order.setTotalprice(totalPrice);

        Order savedOrder = orderRepository.save(order);
        // Notify by WebSocket
        webSocketService.notifyOrderCreated(savedOrder);

        return savedOrder;
    }

    @Transactional
    public Order updateOrderStatus(Long orderId, OrderStatus status) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        order.setStatus(status);
        Order updatedOrder = orderRepository.save(order);

        // Notify by WebSocket
        webSocketService.notifyOrderStatusUpdated(updatedOrder);
        return updatedOrder;
    }

    private double getPriceForPortion(MenuItem menuItem, PortionType portionType) {
        return switch (portionType) {
            case SMALL -> menuItem.getPricesmall();
            case MEDIUM -> menuItem.getPricemedium();
            case LARGE -> menuItem.getPricelarge();
            case SPECIAL_OFFER ->
                menuItem.getSpecialofferprice() != null ? menuItem.getSpecialofferprice() : menuItem.getPricemedium();
        };
    }

    public List<Order> getAllOrders() {
        return orderRepository.findAllOrderByCreatedAtDesc();
    }

    public List<Order> getCustomerOrders(Long customerid) {
        return orderRepository.findByCustomer_customeridOrderByCreatedAtDesc(customerid);
    }

    public Order getOrderById(Long orderid) {
        return orderRepository.findById(orderid)
                .orElseThrow(() -> new RuntimeException("Order not found"));
    }

}
