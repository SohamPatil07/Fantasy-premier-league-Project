package com.fantasy.premierleague.repository;
import com.fantasy.premierleague.entity.FantasyTeam;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
public interface FantasyTeamRepository extends JpaRepository<FantasyTeam, Long> {
  Optional<FantasyTeam> findByUserEmail(String email);
  Optional<FantasyTeam> findByName(String name);
}
