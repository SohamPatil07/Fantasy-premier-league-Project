package com.fantasy.premierleague.service;
import com.fantasy.premierleague.entity.LeagueSettings;
import com.fantasy.premierleague.repository.LeagueSettingsRepository;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service @RequiredArgsConstructor
public class LeagueSettingsService {
  private final LeagueSettingsRepository repo;
  private final JdbcTemplate jdbc;

  @PostConstruct
  void init() {
    jdbc.execute("""
        CREATE TABLE IF NOT EXISTS league_settings (
          id BIGINT PRIMARY KEY,
          budget DECIMAL(5,1) NOT NULL DEFAULT 80.0,
          min_def INT NOT NULL DEFAULT 3,
          max_def INT NOT NULL DEFAULT 5,
          min_mid INT NOT NULL DEFAULT 2,
          max_mid INT NOT NULL DEFAULT 5,
          min_fwd INT NOT NULL DEFAULT 1,
          max_fwd INT NOT NULL DEFAULT 3,
          max_per_club INT NOT NULL DEFAULT 3
        )""");
    if (!repo.existsById(1L)) {
      repo.save(new LeagueSettings());
    }
  }

  public LeagueSettings get() {
    return repo.findById(1L).orElseGet(() -> repo.save(new LeagueSettings()));
  }

  /** Validates and saves league settings, returning null on success or an error message. */
  @Transactional
  public String save(LeagueSettings s) {
    if (s.getMinDef() > s.getMaxDef()) return "Min DEF cannot exceed Max DEF.";
    if (s.getMinMid() > s.getMaxMid()) return "Min MID cannot exceed Max MID.";
    if (s.getMinFwd() > s.getMaxFwd()) return "Min FWD cannot exceed Max FWD.";
    if (s.getMinDef() + s.getMinMid() + s.getMinFwd() > 10)
      return "Minimum DEF + MID + FWD cannot exceed 10 (1 spot is reserved for GK).";
    if (s.getMaxDef() + s.getMaxMid() + s.getMaxFwd() < 10)
      return "Maximum DEF + MID + FWD must be at least 10 to form an 11-player squad.";
    s.setId(1L);
    repo.save(s);
    return null;
  }
}
