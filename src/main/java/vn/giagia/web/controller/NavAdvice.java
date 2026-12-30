package vn.giagia.web.controller;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class NavAdvice {
    @ModelAttribute("role") String role(Authentication a){
        return a==null ? null : a.getAuthorities().iterator().next().getAuthority().substring(5);
    }
    @ModelAttribute("email") String email(Authentication a){ return a==null ? null : a.getName(); }
}
