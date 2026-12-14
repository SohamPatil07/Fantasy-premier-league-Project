package com.fantasy.premierleague.entity;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import lombok.*;
@Entity @Table(name = "team_players") @Getter @Setter
public class TeamPlayer {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
  @ManyToOne @JoinColumn(name = "team_id") private FantasyTeam team;
  @ManyToOne @JoinColumn(name = "player_id") private Player player;
}
