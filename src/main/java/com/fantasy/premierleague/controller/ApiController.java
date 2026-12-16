package com.fantasy.premierleague.controller;

import com.fantasy.premierleague.dto.*;
import com.fantasy.premierleague.entity.*;
import com.fantasy.premierleague.service.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.*;
import org.springframework.http.*;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ApiController {
	private final PlayerService players;
	private final UserService users;

	@PostMapping("/auth/login")
	ResponseEntity<?> login(@Valid @RequestBody LoginRequest body) {
		return users.login(body.email(), body.password())
				.<ResponseEntity<?>>map(t -> ResponseEntity.ok(Map.of("token", t)))
				.orElseGet(() -> ResponseEntity.status(HttpStatus.UNAUTHORIZED).build());
	}

	@GetMapping("/players")
	List<Player> all() {
		return players.search("", "", null, "name");
	}

	@GetMapping("/players/{id}")
	Player one(@PathVariable Long id) {
		return players.get(id);
	}

	@PostMapping("/players")
	@ResponseStatus(HttpStatus.CREATED)
	Player create(@Valid @RequestBody Player p) {
		return players.save(null, p);
	}

	@PutMapping("/players/{id}")
	Player update(@PathVariable Long id, @Valid @RequestBody Player p) {
		return players.save(id, p);
	}

	@DeleteMapping("/players/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	void delete(@PathVariable Long id) {
		players.delete(id);
	}
}
