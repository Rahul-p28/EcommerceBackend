package org.projectSpringBootMVC.EcommerceApp.service;

import org.projectSpringBootMVC.EcommerceApp.model.Order;
import org.projectSpringBootMVC.EcommerceApp.model.OrderItem;
import org.projectSpringBootMVC.EcommerceApp.model.Product;
import org.projectSpringBootMVC.EcommerceApp.model.dto.OrderItemRequest;
import org.projectSpringBootMVC.EcommerceApp.model.dto.OrderItemResponse;
import org.projectSpringBootMVC.EcommerceApp.model.dto.OrderRequest;
import org.projectSpringBootMVC.EcommerceApp.model.dto.OrderResponse;
import org.projectSpringBootMVC.EcommerceApp.repository.OrderRepository;
import org.projectSpringBootMVC.EcommerceApp.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class OrderService {
    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private ProductRepository productRepository;

    public OrderResponse placeOrder(OrderRequest orderRequest) {
        Order order = new Order();
        String orderId = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        order.setOrderId(orderId);
        order.setCustomerName(orderRequest.customerName());
        order.setEmail(orderRequest.email());
        order.setStatus("PLACED");
        order.setOrderDate(LocalDate.now());

        List<OrderItem> orderItems = new ArrayList<>();
        for(OrderItemRequest itemReq: orderRequest.items()){
            Product product =productRepository.findById(itemReq.productId()).orElseThrow(()->new RuntimeException("Product Not found"));
            product.setStockQuantity(product.getStockQuantity() - itemReq.quantity());
            productRepository.save(product);

            OrderItem orderItem = OrderItem.builder()
                    .product(product)
                    .quantity(itemReq.quantity())
                    .price(product.getPrice().multiply(BigDecimal.valueOf(itemReq.quantity())))
                    .build();
            orderItems.add(orderItem);
        }
        order.setOrderItems(orderItems);
        Order Respnseorder = orderRepository.save(order);

        List<OrderItemResponse>itemsResponses = new ArrayList<>();
        for(OrderItem orderItem: order.getOrderItems()){
            OrderItemResponse orderItemResponse = new OrderItemResponse(
                    orderItem.getProduct().getName(),
                    orderItem.getQuantity(),
                    orderItem.getPrice()
            );
            itemsResponses.add(orderItemResponse);
        }
        OrderResponse orderResponse = new OrderResponse(
                Respnseorder.getOrderId(),
                Respnseorder.getCustomerName(),
                Respnseorder.getEmail(),
                Respnseorder.getStatus(),
                Respnseorder.getOrderDate(),
                itemsResponses);

        return orderResponse;
    }

    public List<OrderResponse> getOrders() {
        List<Order> orders = orderRepository.findAll();
        List<OrderResponse> ordersResponses = new ArrayList<>();
        for(Order order: orders){

            List<OrderItemResponse>itemsResponses = new ArrayList<>();
            for(OrderItem orderItem: order.getOrderItems()){
                OrderItemResponse orderItemResponse = new OrderItemResponse(
                        orderItem.getProduct().getName(),
                        orderItem.getQuantity(),
                        orderItem.getPrice()
                );
                itemsResponses.add(orderItemResponse);
            }
            OrderResponse orderResponse = new OrderResponse(
                    order.getOrderId(),
                    order.getCustomerName(),
                    order.getEmail(),
                    order.getStatus(),
                    order.getOrderDate(),
                    itemsResponses
            );
            ordersResponses.add(orderResponse);
        }
        return ordersResponses;
    }
}
