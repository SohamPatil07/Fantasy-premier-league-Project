package com.fantasy.premierleague.repository;
import com.fantasy.premierleague.entity.*;
import org.springframework.data.jpa.repository.*;
public interface TeamPlayerRepository extends JpaRepository<TeamPlayer, Long> {
  boolean existsByPlayerId(Long playerId);
}
