package com.example.ricestore.service;

import com.example.ricestore.model.RiceBag;
import com.example.ricestore.repository.RiceBagRepository;
import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.SessionScope;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** One cart per HTTP session. Only ids and quantities are kept; prices are always re-read from DynamoDB. */
@Component
@SessionScope
public class CartService implements Serializable {

    public record Line(RiceBag bag, int quantity) {
        public BigDecimal subtotal() {
            return bag.getPrice().multiply(BigDecimal.valueOf(quantity));
        }
    }

    private final transient RiceBagRepository rice;
    private final Map<String, Integer> quantities = new LinkedHashMap<>();

    public CartService(RiceBagRepository rice) {
        this.rice = rice;
    }

    public void add(String bagId, int qty) {
        if (qty < 1 || rice.findById(bagId).isEmpty()) return;
        quantities.merge(bagId, qty, (a, b) -> Math.min(a + b, 99));
    }

    public void setQuantity(String bagId, int qty) {
        if (qty <= 0) quantities.remove(bagId);
        else if (quantities.containsKey(bagId)) quantities.put(bagId, Math.min(qty, 99));
    }

    public void remove(String bagId) {
        quantities.remove(bagId);
    }

    public void clear() {
        quantities.clear();
    }

    public List<Line> lines() {
        List<Line> out = new ArrayList<>();
        quantities.forEach((id, q) -> rice.findById(id).ifPresent(b -> out.add(new Line(b, q))));
        return out;
    }

    public BigDecimal total() {
        return lines().stream().map(Line::subtotal).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public int itemCount() {
        return quantities.values().stream().mapToInt(Integer::intValue).sum();
    }

    public boolean isEmpty() {
        return quantities.isEmpty();
    }
}
