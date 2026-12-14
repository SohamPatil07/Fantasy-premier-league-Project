package com.fantasy.premierleague.entity;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import lombok.*;
@Entity @Table(name = "fantasy_teams") @Getter @Setter
public class FantasyTeam {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
  private String name;
  @OneToOne @JoinColumn(name = "user_id") private User user;
  @OneToMany(mappedBy = "team", cascade = CascadeType.ALL, orphanRemoval = true)
  private java.util.List<TeamPlayer> picks = new java.util.ArrayList<>();
}
