package com.fantasy.premierleague.dto;
import jakarta.validation.constraints.*;
import lombok.*;
@Getter @Setter
public class RegisterForm {
  @NotBlank @Size(max = 100) private String name;
  @NotBlank @Email @Size(max = 150) private String email;
  @NotBlank @Size(min = 8, max = 64) private String password;
}
