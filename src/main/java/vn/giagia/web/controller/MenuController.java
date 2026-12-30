package vn.giagia.web.controller;
import vn.giagia.web.entity.*;
import vn.giagia.web.repository.*;
import vn.giagia.web.service.*;
import vn.giagia.web.dto.*;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class MenuController {
    private final ProductRepository products;
    private final CategoryRepository categories;
    private final ToppingRepository toppings;

    public MenuController(ProductRepository products, CategoryRepository categories, ToppingRepository toppings) {
        this.toppings = toppings;
        this.products = products;
        this.categories = categories;
    }

    @GetMapping("/")
    public String menu(@RequestParam(required = false) Integer categoryId,
                       @RequestParam(defaultValue = "") String q, Model model) {
        model.addAttribute("products", products.search(categoryId, q.trim()));
        model.addAttribute("categories", categories.findAll());
        model.addAttribute("categoryId", categoryId);
        model.addAttribute("q", q);
        model.addAttribute("toppings", toppings.findAll());
        return "menu";
    }
}
