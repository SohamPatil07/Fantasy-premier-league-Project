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
  public static final BigDecimal BUDGET = new BigDecimal("80.0");
  private final FantasyTeamRepository teams;
  private final PlayerRepository players;
  private final UserRepository users;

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
    if (gk != 1 || def < 3 || def > 5 || mid < 2 || mid > 5 || fwd < 1 || fwd > 3)
      return "Pick 1 GK, 3 to 5 DEF, 2 to 5 MID and 1 to 3 FWD.";
    if (chosen.stream().collect(Collectors.groupingBy(Player::getClub, Collectors.counting())).values().stream().anyMatch(n -> n > 3))
      return "At most 3 players from one club.";
    BigDecimal cost = cost(chosen);
    if (cost.compareTo(BUDGET) > 0) return "Over budget: " + cost + " of " + BUDGET + ".";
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
