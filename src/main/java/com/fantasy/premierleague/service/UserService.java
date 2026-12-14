package com.fantasy.premierleague.service;
import com.fantasy.premierleague.dto.RegisterForm;
import com.fantasy.premierleague.entity.User;
import com.fantasy.premierleague.repository.UserRepository;
import com.fantasy.premierleague.security.JwtService;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
@Service @RequiredArgsConstructor
public class UserService {
  private final UserRepository users;
  private final PasswordEncoder encoder;
  private final JwtService jwt;
  public boolean register(RegisterForm f) {
    if (users.findByEmail(f.getEmail()).isPresent()) return false;
    User u = new User();
    u.setName(f.getName());
    u.setEmail(f.getEmail());
    u.setPassword(encoder.encode(f.getPassword()));
    u.setRole("USER");
    users.save(u);
    return true;
  }
  public Optional<String> login(String email, String password) {
    return users.findByEmail(email).filter(u -> encoder.matches(password, u.getPassword()))
        .map(u -> jwt.create(u.getEmail(), u.getRole()));
  }
}
