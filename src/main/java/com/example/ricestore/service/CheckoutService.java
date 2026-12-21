package com.example.ricestore.service;

import com.example.ricestore.model.Order;
import com.example.ricestore.model.OrderItem;
import com.example.ricestore.repository.OrderRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class CheckoutService {

    public record Result(boolean success, String message, Order order) {}

    private final PaymentService payments;
    private final OrderRepository orders;

    public CheckoutService(PaymentService payments, OrderRepository orders) {
        this.payments = payments;
        this.orders = orders;
    }

    /**
     * Charges the card; only if payment succeeds is the order (with its items) written to MySQL
     * in one transaction (cascade save) and the cart emptied.
     */
    public Result placeOrder(String userEmail, String address, PaymentService.CardDetails card, CartService cart) {
        List<CartService.Line> lines = cart.lines();
        if (lines.isEmpty()) return new Result(false, "Your cart is empty.", null);

        BigDecimal total = lines.stream().map(CartService.Line::subtotal).reduce(BigDecimal.ZERO, BigDecimal::add);

        PaymentService.PaymentResult pay = payments.charge(total, card);
        if (!pay.success()) return new Result(false, pay.message(), null);

        Order order = new Order();
        order.setId(UUID.randomUUID().toString());
        order.setUserEmail(userEmail);
        order.setCreatedAt(Instant.now());
        order.setStatus("PAID");
        order.setShippingAddress(address);
        order.setTransactionId(pay.transactionId());
        order.setTotal(total);
        for (CartService.Line l : lines) {
            OrderItem i = new OrderItem();
            i.setRiceBagId(l.bag().getId());
            i.setName(l.bag().getName());
            i.setWeightKg(l.bag().getWeightKg());
            i.setUnitPrice(l.bag().getPrice());
            i.setQuantity(l.quantity());
            order.addItem(i);
        }

        orders.save(order);
        cart.clear();
        return new Result(true, "Order placed.", order);
    }
}
