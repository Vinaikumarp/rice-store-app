package com.example.ricestore.web;

import com.example.ricestore.model.Order;
import com.example.ricestore.repository.OrderRepository;
import com.example.ricestore.service.CartService;
import com.example.ricestore.service.CheckoutService;
import com.example.ricestore.service.PaymentService;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;

@Controller
public class CheckoutController {

    private final CartService cart;
    private final CheckoutService checkout;
    private final OrderRepository orders;

    public CheckoutController(CartService cart, CheckoutService checkout, OrderRepository orders) {
        this.cart = cart;
        this.checkout = checkout;
        this.orders = orders;
    }

    @GetMapping("/checkout")
    public String form(Model model) {
        if (cart.isEmpty()) return "redirect:/cart";
        fillSummary(model);
        return "checkout";
    }

    @PostMapping("/checkout")
    public String pay(@RequestParam String address, @RequestParam String cardName,
                      @RequestParam String cardNumber, @RequestParam String expiry,
                      @RequestParam String cvv, HttpSession session, Model model) {
        if (address.isBlank() || cardName.isBlank()) {
            return fail("Shipping address and name on card are required.", address, cardName, model);
        }
        String email = (String) session.getAttribute(AuthInterceptor.USER_EMAIL);
        CheckoutService.Result r = checkout.placeOrder(email, address.trim(),
                new PaymentService.CardDetails(cardName, cardNumber, expiry, cvv), cart);
        if (!r.success()) return fail(r.message(), address, cardName, model);
        return "redirect:/orders/" + r.order().getId() + "?placed";
    }

    @GetMapping("/orders")
    public String list(HttpSession session, Model model) {
        model.addAttribute("orders", orders.findByUserEmailOrderByCreatedAtDesc((String) session.getAttribute(AuthInterceptor.USER_EMAIL)));
        model.addAttribute("cartCount", cart.itemCount());
        return "orders";
    }

    @GetMapping("/orders/{id}")
    public String detail(@PathVariable String id, HttpSession session, Model model) {
        // Orders are looked up under the logged-in user's key, so nobody can open someone else's order.
        Order o = orders.findByIdAndUserEmail(id, (String) session.getAttribute(AuthInterceptor.USER_EMAIL))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        model.addAttribute("order", o);
        model.addAttribute("cartCount", cart.itemCount());
        return "order";
    }

    private String fail(String message, String address, String cardName, Model model) {
        fillSummary(model);
        model.addAttribute("error", message);
        model.addAttribute("address", address);
        model.addAttribute("cardName", cardName);
        return "checkout";
    }

    private void fillSummary(Model model) {
        model.addAttribute("lines", cart.lines());
        model.addAttribute("total", cart.total());
        model.addAttribute("cartCount", cart.itemCount());
    }
}
