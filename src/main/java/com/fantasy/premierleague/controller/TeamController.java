package com.fantasy.premierleague.controller;
import com.fantasy.premierleague.dto.TeamForm;
import com.fantasy.premierleague.entity.*;
import com.fantasy.premierleague.repository.PlayerRepository;
import com.fantasy.premierleague.service.TeamService;
import jakarta.validation.Valid;
import java.security.Principal;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
@Controller @RequiredArgsConstructor
public class TeamController {
  private final TeamService service;
  private final PlayerRepository players;

  @GetMapping("/team")
  String view(Principal me, Model m) {
    m.addAttribute("settings", service.settings());
    service.find(me.getName()).ifPresent(team -> {
      var list = team.getPicks().stream().map(TeamPlayer::getPlayer).toList();
      m.addAttribute("team", team);
      m.addAttribute("players", list);
      m.addAttribute("cost", service.cost(list));
      m.addAttribute("remaining", service.budget().subtract(service.cost(list)));
      m.addAttribute("points", list.stream().mapToInt(Player::getTotalPoints).sum());
    });
    return "team";
  }
  @GetMapping("/team/new")
  String add(Principal me, Model m) {
    if (service.find(me.getName()).isPresent()) return "redirect:/team";
    return form(m, new TeamForm(), "/team/new");
  }
  @GetMapping("/team/edit")
  String edit(Principal me, Model m) {
    var team = service.find(me.getName());
    if (team.isEmpty()) return "redirect:/team/new";
    TeamForm f = new TeamForm();
    f.setName(team.get().getName());
    f.setPlayerIds(team.get().getPicks().stream().map(p -> p.getPlayer().getId()).toList());
    return form(m, f, "/team/edit");
  }
  @PostMapping({"/team/new", "/team/edit"})
  String save(Principal me, @Valid @ModelAttribute("form") TeamForm f, BindingResult r, Model m,
      jakarta.servlet.http.HttpServletRequest req) {
    if (!r.hasErrors()) {
      String error = service.save(me.getName(), f);
      if (error == null) return "redirect:/team";
      m.addAttribute("error", error);
    }
    return form(m, f, req.getServletPath());
  }
  @PostMapping("/team/delete")
  String delete(Principal me) {
    service.delete(me.getName());
    return "redirect:/team";
  }
  private String form(Model m, TeamForm f, String action) {
    m.addAttribute("form", f);
    m.addAttribute("action", action);
    m.addAttribute("settings", service.settings());
    m.addAttribute("players", players.findAll(Sort.by("position", "name")));
    return "team-form";
  }
}
