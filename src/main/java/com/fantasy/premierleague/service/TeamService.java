package com.fantasy.premierleague.service;
import com.fantasy.premierleague.dto.TeamForm;
import com.fantasy.premierleague.entity.*;
import com.fantasy.premierleague.repository.*;
import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Service @RequiredArgsConstructor
public class TeamService {
  private final FantasyTeamRepository teams;
  private final PlayerRepository players;
  private final UserRepository users;
  private final LeagueSettingsService settingsService;

  public LeagueSettings settings() { return settingsService.get(); }
  public BigDecimal budget() { return settingsService.get().getBudget(); }

  public Optional<FantasyTeam> find(String email) { return teams.findByUserEmail(email); }

  /** Saves the team and returns null, or returns the broken rule without saving. */
  @Transactional
  public String save(String email, TeamForm form) {
    FantasyTeam team = find(email).orElse(null);
    List<Long> rawIds = form.getPlayerIds() == null ? List.of() : form.getPlayerIds();
    Set<Long> ids = new HashSet<>(rawIds);
    if (ids.size() != 11 || rawIds.size() != 11) return "Pick exactly 11 different players. You picked " + ids.size() + ".";
    List<Player> chosen = players.findAllById(ids);
    if (chosen.size() != 11) return "A selected player no longer exists.";
    if (chosen.stream().anyMatch(p -> !p.isAvailable())) return "Remove unavailable players.";
    var positions = chosen.stream().collect(Collectors.groupingBy(Player::getPosition, Collectors.counting()));
    long gk = positions.getOrDefault(Position.GK, 0L), def = positions.getOrDefault(Position.DEF, 0L),
        mid = positions.getOrDefault(Position.MID, 0L), fwd = positions.getOrDefault(Position.FWD, 0L);
    LeagueSettings s = settingsService.get();
    if (gk != 1 || def < s.getMinDef() || def > s.getMaxDef()
        || mid < s.getMinMid() || mid > s.getMaxMid()
        || fwd < s.getMinFwd() || fwd > s.getMaxFwd())
      return "Pick 1 GK, " + s.getMinDef() + " to " + s.getMaxDef() + " DEF, "
          + s.getMinMid() + " to " + s.getMaxMid() + " MID and "
          + s.getMinFwd() + " to " + s.getMaxFwd() + " FWD.";
    if (chosen.stream().collect(Collectors.groupingBy(Player::getClub, Collectors.counting())).values().stream().anyMatch(n -> n > s.getMaxPerClub()))
      return "At most " + s.getMaxPerClub() + " players from one club.";
    BigDecimal cost = cost(chosen);
    if (cost.compareTo(s.getBudget()) > 0) return "Over budget: " + cost + " of " + s.getBudget() + ".";
    var sameName = teams.findByName(form.getName().trim());
    if (sameName.isPresent() && (team == null || !sameName.get().getId().equals(team.getId()))) return "That team name is taken.";

    if (team == null) {
      team = new FantasyTeam();
      team.setUser(users.findByEmail(email).orElseThrow());
    }
    team.setName(form.getName().trim());
    // keep existing picks, so the unique (team, player) pair is never inserted twice
    team.getPicks().removeIf(pick -> !ids.contains(pick.getPlayer().getId()));
    Set<Long> kept = team.getPicks().stream().map(pick -> pick.getPlayer().getId()).collect(Collectors.toSet());
    for (Player p : chosen) {
      if (kept.contains(p.getId())) continue;
      TeamPlayer pick = new TeamPlayer();
      pick.setTeam(team);
      pick.setPlayer(p);
      team.getPicks().add(pick);
    }
    teams.save(team);
    return null;
  }
  @Transactional
  public void delete(String email) { find(email).ifPresent(teams::delete); }

  public BigDecimal cost(List<Player> list) {
    return list.stream().map(Player::getPrice).reduce(BigDecimal.ZERO, BigDecimal::add);
  }
}
