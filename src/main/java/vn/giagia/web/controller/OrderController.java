package vn.giagia.web.controller;
import vn.giagia.web.entity.*;
import vn.giagia.web.repository.*;
import vn.giagia.web.service.*;
import vn.giagia.web.dto.*;
import jakarta.servlet.http.HttpSession;
import java.security.Principal;
import java.util.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class OrderController {
    private final OrderService service;
    OrderController(OrderService service){this.service=service;}
    @SuppressWarnings("unchecked")
    private List<CartItem> cart(HttpSession s){
        var c=(List<CartItem>)s.getAttribute("cart");
        if(c==null){c=new ArrayList<>();s.setAttribute("cart",c);}
        return c;
    }
    @PostMapping("/cart/add") String add(@RequestParam Integer productId,@RequestParam String size,@RequestParam int quantity,
            @RequestParam(required=false) List<Integer> toppingIds,HttpSession s){
        cart(s).add(service.item(productId,size,quantity,toppingIds)); return "redirect:/";
    }
    @GetMapping("/cart") String view(HttpSession s,Model m){
        m.addAttribute("items",cart(s)); m.addAttribute("branches",service.branches()); return "cart";
    }
    @PostMapping("/cart/remove") String remove(@RequestParam int index,HttpSession s){
        if(index>=0&&index<cart(s).size()) cart(s).remove(index);
        return "redirect:/cart";
    }
    @PostMapping("/orders") String place(@RequestParam Integer branchId,@RequestParam String address,HttpSession s,Principal me){
        if(cart(s).isEmpty()||address.isBlank()) return "redirect:/cart?invalid";
        if(!service.place(me.getName(),branchId,address,cart(s))) return "redirect:/cart?unavailable";
        cart(s).clear(); return "redirect:/orders";
    }
    @GetMapping("/orders") String list(Principal me,Model m){
        var u=service.user(me.getName());
        m.addAttribute("staff",!u.getRole().equals("CUSTOMER")); m.addAttribute("next",OrderService.NEXT);
        m.addAttribute("orders",service.list(u)); return "orders";
    }
    @PostMapping("/orders/{id}/status") String status(@PathVariable Integer id,@RequestParam boolean cancel,Principal me){
        service.changeStatus(me.getName(),id,cancel); return "redirect:/orders";
    }
}
