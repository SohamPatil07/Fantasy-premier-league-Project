package com.fantasy.premierleague.entity;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import lombok.*;
@Entity @Table(name = "players") @Getter @Setter
public class Player {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
  @NotBlank @Size(max = 100) private String name;
  @NotBlank @Size(max = 60) private String club;
  @NotNull @Enumerated(EnumType.STRING) private Position position;
  @NotNull @DecimalMin("4.0") @DecimalMax("15.0") @Digits(integer = 2, fraction = 1) private BigDecimal price;
  @Min(0) private int totalPoints;
  private boolean available = true;
}
