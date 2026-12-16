package com.fantasy.premierleague.entity;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import lombok.*;

@Entity @Table(name = "league_settings") @Getter @Setter
public class LeagueSettings {
  @Id private Long id = 1L;
  @NotNull @DecimalMin("20.0") @DecimalMax("200.0") @Digits(integer = 3, fraction = 1)
  private BigDecimal budget = new BigDecimal("80.0");
  @Min(1) @Max(8) private int minDef = 3;
  @Min(1) @Max(8) private int maxDef = 5;
  @Min(1) @Max(8) private int minMid = 2;
  @Min(1) @Max(8) private int maxMid = 5;
  @Min(1) @Max(8) private int minFwd = 1;
  @Min(1) @Max(8) private int maxFwd = 3;
  @Min(1) @Max(11) private int maxPerClub = 3;
}
