package vn.giagia.web.controller;
import vn.giagia.web.entity.*;
import vn.giagia.web.repository.*;
import vn.giagia.web.service.*;
import vn.giagia.web.dto.*;
import jakarta.servlet.http.*;
import org.springframework.http.*;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

@Controller
public class AuthController {
    private final AuthService auth;
    AuthController(AuthService auth){this.auth=auth;}
    @GetMapping("/login") String page(){ return "login"; }
    @PostMapping("/login") String login(@RequestParam String email,@RequestParam String password,HttpServletResponse res){
        var token=auth.login(email,password);
        if(token.isEmpty()) return "redirect:/login?error";
        cookie(res,token.get(),7200); return "redirect:/";
    }
    @PostMapping("/register") String register(@RequestParam String email,@RequestParam String password,@RequestParam String fullName){
        return auth.register(email,password,fullName) ? "redirect:/login?registered" : "redirect:/login?invalid";
    }
    @PostMapping("/logout") String logout(HttpServletRequest req, HttpServletResponse res){
        var s = req.getSession(false); if (s!=null) s.invalidate();
        cookie(res,"",0); return "redirect:/";
    }
    private void cookie(HttpServletResponse res, String value, long age){
        res.addHeader(HttpHeaders.SET_COOKIE, ResponseCookie.from("token",value).httpOnly(true).sameSite("Strict").path("/").maxAge(age).build().toString());
    }
}
