package com.example.ricestore.web;

import com.example.ricestore.service.CartService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class CartController {

    private final CartService cart;

    public CartController(CartService cart) {
        this.cart = cart;
    }

    @GetMapping("/cart")
    public String view(Model model) {
        model.addAttribute("lines", cart.lines());
        model.addAttribute("total", cart.total());
        model.addAttribute("cartCount", cart.itemCount());
        return "cart";
    }

    @PostMapping("/cart/update")
    public String update(@RequestParam String bagId, @RequestParam int qty) {
        cart.setQuantity(bagId, qty);
        return "redirect:/cart";
    }

    @PostMapping("/cart/remove")
    public String remove(@RequestParam String bagId) {
        cart.remove(bagId);
        return "redirect:/cart";
    }
}
