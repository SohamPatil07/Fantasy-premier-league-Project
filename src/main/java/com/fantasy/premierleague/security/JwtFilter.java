package com.fantasy.premierleague.security;
import io.jsonwebtoken.Claims;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.WebUtils;
@RequiredArgsConstructor
public class JwtFilter extends OncePerRequestFilter {
  private final JwtService jwt;
  private final boolean fromCookie;
  @Override
  protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain chain)
      throws ServletException, IOException {
    String token = null;
    if (fromCookie) {
      Cookie c = WebUtils.getCookie(req, "token");
      if (c != null) token = c.getValue();
    } else {
      String h = req.getHeader("Authorization");
      if (h != null && h.startsWith("Bearer ")) token = h.substring(7);
    }
    if (token != null) {
      try {
        Claims c = jwt.read(token);
        var role = new SimpleGrantedAuthority("ROLE_" + c.get("role", String.class));
        SecurityContextHolder.getContext().setAuthentication(
            new UsernamePasswordAuthenticationToken(c.getSubject(), null, List.of(role)));
      } catch (RuntimeException e) {
        SecurityContextHolder.clearContext();
      }
    }
    chain.doFilter(req, res);
  }
}
