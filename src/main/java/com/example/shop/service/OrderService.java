package com.example.shop.service;

import com.example.shop.DTO.OrderRequest;
import com.example.shop.DTO.OrderItemRequest;

import com.example.shop.entity.Customer;
import com.example.shop.entity.Product;
import com.example.shop.entity.Order;
import com.example.shop.entity.OrderItem;

import com.example.shop.repository.CustomerRepository;
import com.example.shop.repository.ProductRepository;
import com.example.shop.repository.OrderRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.context.ApplicationEventPublisher;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class OrderService {


    private final CustomerRepository customerRepository;
    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;
    private final ApplicationEventPublisher eventPublisher;

    public OrderService(
            CustomerRepository customerRepository,
            ProductRepository productRepository,
            OrderRepository orderRepository,
            ApplicationEventPublisher eventPublisher) {

        this.customerRepository = customerRepository;
        this.productRepository = productRepository;
        this.orderRepository = orderRepository;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public String placeOrder(OrderRequest request,Long customerId) {

        // 1. Validate the order <if something input empty>
        if (request == null ||
                request.items() == null ||
                request.items().isEmpty()) {

            return "Invalid order request.";
        }

        // 2. Check customer<this is by developer pov>
        Customer customer = customerRepository
                .findById(customerId)
                .orElse(null);

        if (customer == null) {
            return "Customer not found.";
        }

        // 3. Validate all order items
        Set<Long> productIds = new HashSet<>();
        BigDecimal totalAmount = BigDecimal.ZERO;
        for (OrderItemRequest item : request.items()) {

            if (item == null ||
                    item.productId() == null ||
                    item.quantity() == null ||
                    item.quantity() <= 0) {

                return "Invalid product or quantity.";
            }

            if (!productIds.add(item.productId())) {
                return "Please include each product only once in an order.";
            }
        }


        // 4. Sort product IDs to keep lock order consistent
        List<OrderItemRequest> sortedItems =
                new ArrayList<>(request.items());

        sortedItems.sort(
                Comparator.comparing(OrderItemRequest::productId)
        );

        // 5. Check stock for every product
        List<Product> products = new ArrayList<>();

        for (OrderItemRequest item : sortedItems) {

            Product product = productRepository
                    .findByIdForUpdate(item.productId())
                    .orElse(null);

            if (product == null) {
                return "Product " + item.productId() + " not found.";
            }

            if (!product.isActive()) {
                return product.getProductName()
                        + " is no longer available.";
            }

            int available = product.getStockQuantity();

            if (available == 0) {
                return product.getProductName() + " is out of stock.";
            }

            if (item.quantity() > available) {
                return "Not enough stock for "
                        + product.getProductName()
                        + ". Only " + available + " available.";
            }

            products.add(product);
        }

        // 6. All products have enough stock.
        // Now create the order.
        Order order = new Order();

        order.setCustomer(customer);
        order.setOrderDate(LocalDateTime.now());

// 7. Reduce stock and add order items

        for (int i = 0; i < sortedItems.size(); i++) {

            OrderItemRequest itemRequest = sortedItems.get(i);
            Product product = products.get(i);

            product.setStockQuantity(
                    product.getStockQuantity()
                            - itemRequest.quantity()
            );

            OrderItem orderItem = new OrderItem();

            orderItem.setProduct(product);
            orderItem.setQuantity(itemRequest.quantity());

            order.addOrderItem(orderItem);

            // Calculate subtotal
            BigDecimal subtotal = product.getPrice()
                    .multiply(BigDecimal.valueOf(
                            itemRequest.quantity()
                    ));

            // Add subtotal to total
            totalAmount = totalAmount.add(subtotal);
        }

// 8. Save order and total amount

        order.setTotalAmount(totalAmount);

        orderRepository.save(order);
        eventPublisher.publishEvent(new ShopDataChangedEvent());
// 9. Return success message
        StringBuilder receipt = new StringBuilder();

        receipt.append("ORDER SUCCESSFUL!\n");
        receipt.append("=========================\n");

        receipt.append("Customer name: ")
                .append(customer.getName())
                .append("\n\n");

        for (int i = 0; i < sortedItems.size(); i++) {

            OrderItemRequest item = sortedItems.get(i);
            Product product = products.get(i);

            BigDecimal subtotal = product.getPrice()
                    .multiply(BigDecimal.valueOf(item.quantity()));

            receipt.append(product.getProductName())
                    .append(" * ")
                    .append(item.quantity())
                    .append(" = ")
                    .append(subtotal.toPlainString())
                    .append("\n");
        }
        receipt.append("=========================");

        receipt.append("\nTotal = ")
                .append(totalAmount.toPlainString())
                .append("\n");;

        receipt.append("=========================");

        receipt.append("\nTHANK YOU!");

        return receipt.toString();

    }

    public BigDecimal calculateOrderTotal(Order order) {

        BigDecimal total = BigDecimal.ZERO;

        for (OrderItem item : order.getOrderItems()) {

            BigDecimal price = item.getProduct().getPrice();

            BigDecimal subtotal = price.multiply(
                    BigDecimal.valueOf(item.getQuantity())
            );

            total = total.add(subtotal);
        }

        return total;
    }

    @Transactional
    public List<Order> getAllOrders() {

        List<Order> orders = orderRepository.findAll();

        for (Order order : orders) {

            BigDecimal total = calculateOrderTotal(order);

            System.out.println("Order ID: " + order.getId());
            System.out.println("Calculated total: " + total);

            order.setTotalAmount(total);
        }

        return orderRepository.saveAll(orders);
    }


    }


