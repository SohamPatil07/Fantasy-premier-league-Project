package com.fantasy.premierleague.controller;
import com.fantasy.premierleague.dto.*;
import com.fantasy.premierleague.entity.*;
import com.fantasy.premierleague.service.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import jakarta.servlet.http.HttpServletResponse;
@Controller @RequiredArgsConstructor
public class AuthController {
  private final UserService users;
  @GetMapping("/") String home() { return "home"; }
  @GetMapping("/login") String loginPage() { return "login"; }
  @GetMapping("/register") String registerPage(Model m) {
    m.addAttribute("form", new RegisterForm());
    return "register";
  }
  @PostMapping("/register")
  String register(@Valid @ModelAttribute("form") RegisterForm form, BindingResult r) {
    if (!r.hasErrors() && !users.register(form)) r.rejectValue("email", "taken", "Email is already registered");
    return r.hasErrors() ? "register" : "redirect:/login?registered";
  }
  @PostMapping("/login")
  String login(@RequestParam String email, @RequestParam String password, HttpServletResponse res) {
    var token = users.login(email, password);
    if (token.isEmpty()) return "redirect:/login?error";
    setCookie(res, token.get(), 3600);
    return "redirect:/players";
  }
  @PostMapping("/logout")
  String logout(HttpServletResponse res) {
    setCookie(res, "", 0);
    return "redirect:/login?logout";
  }
  private void setCookie(HttpServletResponse res, String value, long seconds) {
    res.addHeader(HttpHeaders.SET_COOKIE, ResponseCookie.from("token", value)
        .httpOnly(true).sameSite("Lax").path("/").maxAge(seconds).build().toString());
  }
}
