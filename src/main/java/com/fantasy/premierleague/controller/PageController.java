package com.fantasy.premierleague.controller;
import com.fantasy.premierleague.entity.*;
import com.fantasy.premierleague.repository.*;
import com.fantasy.premierleague.service.*;
import jakarta.validation.Valid;
import java.security.Principal;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller @RequiredArgsConstructor
public class PageController {
  private final UserRepository users;
  private final FantasyTeamRepository teams;
  private final LeagueSettingsService settingsService;
  private final TeamService teamService;

  @GetMapping("/about")
  String about(Model m) {
    m.addAttribute("settings", settingsService.get());
    return "about";
  }

  @GetMapping("/admin/users")
  String users(Model m) {
    m.addAttribute("users", users.findAll());
    m.addAttribute("teamNames", teams.findAll().stream()
        .collect(Collectors.toMap(t -> t.getUser().getId(), FantasyTeam::getName)));
    return "users";
  }

  @GetMapping("/admin/users/{id}/team")
  String userTeam(@PathVariable Long id, Model m) {
    User u = users.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
    m.addAttribute("viewedUser", u);
    teams.findByUserEmail(u.getEmail()).ifPresent(team -> {
      var list = team.getPicks().stream().map(TeamPlayer::getPlayer).toList();
      m.addAttribute("team", team);
      m.addAttribute("players", list);
      m.addAttribute("cost", teamService.cost(list));
      m.addAttribute("remaining", settingsService.get().getBudget().subtract(teamService.cost(list)));
      m.addAttribute("points", list.stream().mapToInt(Player::getTotalPoints).sum());
    });
    return "user-team";
  }

  @PostMapping("/admin/users/{id}/delete")
  @Transactional
  String deleteUser(@PathVariable Long id, Principal me, RedirectAttributes ra) {
    User u = users.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
    if (u.getEmail().equals(me.getName()) || "ADMIN".equalsIgnoreCase(u.getRole())) {
      ra.addFlashAttribute("error", "Cannot delete an admin account.");
      return "redirect:/admin/users";
    }
    teams.findByUserEmail(u.getEmail()).ifPresent(teams::delete);
    users.delete(u);
    ra.addFlashAttribute("success", "User " + u.getName() + " deleted.");
    return "redirect:/admin/users";
  }

  @GetMapping("/admin/settings")
  String settingsForm(Model m) {
    m.addAttribute("settings", settingsService.get());
    return "settings";
  }

  @PostMapping("/admin/settings")
  String saveSettings(@Valid @ModelAttribute("settings") LeagueSettings settings, BindingResult r, Model m) {
    if (!r.hasErrors()) {
      String error = settingsService.save(settings);
      if (error == null) return "redirect:/admin/settings?saved";
      m.addAttribute("error", error);
    }
    return "settings";
  }
}
