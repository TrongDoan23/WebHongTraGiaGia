package vn.giagia.web.controller;
import vn.giagia.web.entity.*;
import vn.giagia.web.repository.*;
import vn.giagia.web.service.*;
import vn.giagia.web.dto.*;

import java.io.IOException;
import java.math.BigDecimal;
import java.security.Principal;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

@Controller
public class AdminController {
    private final AdminService service;
    AdminController(AdminService service){ this.service=service; }

    @GetMapping("/admin") String admin(Model m){
        m.addAttribute("products", service.products());
        m.addAttribute("categories", service.categories());
        m.addAttribute("toppings", service.toppings());
        m.addAttribute("branches", service.branches());
        m.addAttribute("users", service.users());
        return "admin";
    }
    @PostMapping("/admin/products") String product(@RequestParam(required=false) Integer id, @RequestParam String name,
            @RequestParam BigDecimal price, @RequestParam Integer categoryId, @RequestParam(defaultValue="false") boolean active,
            @RequestParam(required=false) MultipartFile image) throws IOException {
        service.saveProduct(id,name,price,categoryId,active,image); return "redirect:/admin";
    }
    @PostMapping("/admin/categories") String category(@RequestParam String name){ service.addCategory(name); return "redirect:/admin"; }
    @PostMapping("/admin/toppings") String topping(@RequestParam String name, @RequestParam BigDecimal price){ service.addTopping(name,price); return "redirect:/admin"; }
    @PostMapping("/admin/branches") String branch(@RequestParam String name, @RequestParam String address){ service.addBranch(name,address); return "redirect:/admin"; }
    @PostMapping("/admin/users") String user(@RequestParam String email, @RequestParam String fullName, @RequestParam String password,
            @RequestParam String role, @RequestParam Integer branchId){
        service.addStaff(email,fullName,password,role,branchId); return "redirect:/admin";
    }
    @ExceptionHandler({IllegalArgumentException.class, org.springframework.dao.DataIntegrityViolationException.class})
    String invalid(){ return "redirect:/admin?error"; }

    // Quản lý chỉ thao tác trên chi nhánh của mình, admin chọn được mọi chi nhánh
    private Integer scope(Principal me, Integer requested){
        var u=service.user(me.getName());
        return u.getRole().equals("ADMIN") ? requested : u.getBranchId();
    }
    @GetMapping("/branch") String stock(@RequestParam(required=false) Integer branchId, Principal me, Model m){
        Integer b=scope(me,branchId); if(b==null) b=1;
        m.addAttribute("branchId",b);
        m.addAttribute("branches", service.branches());
        m.addAttribute("items", service.stock(b));
        return "branch";
    }
    @PostMapping("/branch/toggle") String toggle(@RequestParam Integer branchId, @RequestParam Integer productId, Principal me){
        Integer b=scope(me,branchId);
        service.toggle(b,productId);
        return "redirect:/branch?branchId="+b;
    }
    @GetMapping("/report") String report(Principal me, Model m){
        Integer b=scope(me,null);
        m.addAttribute("rows", service.orders(b==null?0:b));
        return "report";
    }
}
