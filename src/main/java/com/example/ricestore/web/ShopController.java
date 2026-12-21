package com.example.ricestore.web;

import com.example.ricestore.repository.RiceBagRepository;
import com.example.ricestore.service.CartService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class ShopController {

    private final RiceBagRepository rice;
    private final CartService cart;

    public ShopController(RiceBagRepository rice, CartService cart) {
        this.rice = rice;
        this.cart = cart;
    }

    @GetMapping("/")
    public String home() {
        return "redirect:/shop";
    }

    @GetMapping("/shop")
    public String shop(Model model) {
        model.addAttribute("bags", rice.findAllByOrderByNameAscWeightKgAsc());
        model.addAttribute("cartCount", cart.itemCount());
        return "shop";
    }

    @PostMapping("/cart/add")
    public String add(@RequestParam String bagId, @RequestParam(defaultValue = "1") int qty) {
        cart.add(bagId, qty);
        return "redirect:/shop";
    }
}
