package com.fantasy.premierleague.controller;
import com.fantasy.premierleague.repository.*;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
@Controller @RequiredArgsConstructor
public class PageController {
  private final UserRepository users;
  private final FantasyTeamRepository teams;
  @GetMapping("/about") String about() { return "about"; }
  @GetMapping("/admin/users")
  String users(Model m) {
    m.addAttribute("users", users.findAll());
    m.addAttribute("teamNames", teams.findAll().stream()
        .collect(Collectors.toMap(t -> t.getUser().getId(), t -> t.getName())));
    return "users";
  }
}
