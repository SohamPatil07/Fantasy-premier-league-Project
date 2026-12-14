package com.fantasy.premierleague.repository;
import com.fantasy.premierleague.entity.*;
import org.springframework.data.jpa.repository.*;
public interface UserRepository extends JpaRepository<User, Long> {
  java.util.Optional<User> findByEmail(String email);
}
