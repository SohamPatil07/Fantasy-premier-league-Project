package com.fantasy.premierleague.controller;
import com.fantasy.premierleague.dto.*;
import com.fantasy.premierleague.entity.*;
import com.fantasy.premierleague.service.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
@Controller @RequiredArgsConstructor
public class PlayerController {
  private final PlayerService service;
  @ModelAttribute("positions") Position[] positions() { return Position.values(); }

  @GetMapping("/players")
  String list(@RequestParam(defaultValue = "") String q, @RequestParam(defaultValue = "") String club,
      @RequestParam(required = false) Position position, @RequestParam(defaultValue = "name") String sort, Model m) {
    m.addAttribute("players", service.search(q, club, position, sort));
    m.addAttribute("clubs", service.clubs());
    m.addAttribute("q", q);
    m.addAttribute("club", club);
    m.addAttribute("position", position);
    m.addAttribute("sort", sort);
    return "players";
  }
  @GetMapping("/admin/players/new") String add(Model m) {
    m.addAttribute("player", new Player());
    return "player-form";
  }
  @GetMapping("/admin/players/{id}/edit") String edit(@PathVariable Long id, Model m) {
    m.addAttribute("player", service.get(id));
    return "player-form";
  }
  @PostMapping({"/admin/players/new", "/admin/players/{id}/edit"})
  String save(@PathVariable(required = false) Long id, @Valid @ModelAttribute("player") Player player, BindingResult r) {
    if (r.hasErrors()) return "player-form";
    service.save(id, player);
    return "redirect:/players";
  }
  @PostMapping("/admin/players/{id}/delete")
  String delete(@PathVariable Long id, RedirectAttributes ra) {
    try {
      service.delete(id);
    } catch (ResponseStatusException e) {
      ra.addFlashAttribute("error", e.getReason());
    }
    return "redirect:/players";
  }
}
