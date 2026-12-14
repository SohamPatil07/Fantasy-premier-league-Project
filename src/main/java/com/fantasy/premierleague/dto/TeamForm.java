package com.fantasy.premierleague.dto;
import jakarta.validation.constraints.*;
import java.util.*;
import lombok.*;
@Getter @Setter
public class TeamForm {
  @NotBlank @Size(min = 3, max = 80) private String name;
  private List<Long> playerIds = new ArrayList<>();
}
