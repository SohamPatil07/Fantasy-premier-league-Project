package com.fantasy.premierleague.service;
import com.fantasy.premierleague.entity.*;
import com.fantasy.premierleague.repository.*;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
@Service @RequiredArgsConstructor
public class PlayerService {
  private final PlayerRepository players;
  private final TeamPlayerRepository picks;
  public List<Player> search(String q, String club, Position pos, String sort) {
    Sort order = switch (sort) {
      case "price" -> Sort.by(Sort.Direction.DESC, "price");
      case "points" -> Sort.by(Sort.Direction.DESC, "totalPoints");
      default -> Sort.by("name");
    };
    return players.search(q.trim(), club, pos, order);
  }
  public List<String> clubs() { return players.clubs(); }
  public Player get(Long id) {
    return players.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Player not found"));
  }
  public Player save(Long id, Player p) {
    if (id != null) get(id);
    p.setId(id);
    return players.save(p);
  }
  public void delete(Long id) {
    Player p = get(id);
    if (picks.existsByPlayerId(id))
      throw new ResponseStatusException(HttpStatus.CONFLICT, "Player is in a team. Mark as unavailable instead.");
    players.delete(p);
  }
}
