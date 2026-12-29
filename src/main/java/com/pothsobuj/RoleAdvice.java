package com.pothsobuj;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.*;

@ControllerAdvice
public class RoleAdvice {
    @ModelAttribute("isTraveler") boolean isTraveler(HttpServletRequest r) { return r.isUserInRole("USER"); }
    @ModelAttribute("isAdmin") boolean isAdmin(HttpServletRequest r) { return r.isUserInRole("ADMIN"); }
}