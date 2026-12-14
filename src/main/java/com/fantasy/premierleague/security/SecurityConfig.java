package com.fantasy.premierleague.security;
import org.springframework.context.annotation.*;
import org.springframework.core.annotation.Order;
import org.springframework.http.*;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.*;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
@Configuration
public class SecurityConfig {
  @Bean PasswordEncoder passwordEncoder() { return new BCryptPasswordEncoder(); }

  @Bean @Order(1)
  SecurityFilterChain api(HttpSecurity http, JwtService jwt) throws Exception {
    return http.securityMatcher("/api/**")
        .csrf(c -> c.disable())
        .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
        .authorizeHttpRequests(a -> a.requestMatchers("/api/auth/login").permitAll()
            .requestMatchers(HttpMethod.GET, "/api/players/**").authenticated()
            .anyRequest().hasRole("ADMIN"))
        .exceptionHandling(e -> e.authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)))
        .addFilterBefore(new JwtFilter(jwt, false), UsernamePasswordAuthenticationFilter.class)
        .build();
  }

  @Bean @Order(2)
  SecurityFilterChain web(HttpSecurity http, JwtService jwt) throws Exception {
    return http
        .csrf(c -> c.csrfTokenRepository(new CookieCsrfTokenRepository()))
        .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
        .logout(l -> l.disable())
        .authorizeHttpRequests(a -> a.requestMatchers("/", "/login", "/register", "/about", "/error").permitAll()
            .requestMatchers("/admin/**").hasRole("ADMIN")
            .requestMatchers("/team/**").hasRole("USER")
            .anyRequest().authenticated())
        .exceptionHandling(e -> e.authenticationEntryPoint(new LoginUrlAuthenticationEntryPoint("/login")))
        .addFilterBefore(new JwtFilter(jwt, true), UsernamePasswordAuthenticationFilter.class)
        .build();
  }
}
