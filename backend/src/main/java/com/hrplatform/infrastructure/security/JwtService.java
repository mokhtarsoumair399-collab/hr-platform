package com.hrplatform.infrastructure.security;

import com.hrplatform.domain.model.Role;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Collection;
import java.util.Date;
import java.util.List;
import java.util.Set;
import javax.crypto.SecretKey;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class JwtService {
  private final SecretKey key;
  private final long accessTokenMinutes;

  public JwtService(
      @Value("${app.security.jwt-secret}") String secret,
      @Value("${app.security.access-token-minutes:30}") long accessTokenMinutes) {
    this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    this.accessTokenMinutes = accessTokenMinutes;
  }

  public String issueAccessToken(String subject, Set<Role> roles) {
    Instant now = Instant.now();
    return Jwts.builder()
        .subject(subject)
        .claim("roles", roles.stream().map(Role::name).toList())
        .issuedAt(Date.from(now))
        .expiration(Date.from(now.plusSeconds(accessTokenMinutes * 60)))
        .signWith(key)
        .compact();
  }

  public String issueRefreshToken(String subject) {
    Instant now = Instant.now();
    return Jwts.builder()
        .subject(subject)
        .claim("type", "refresh")
        .issuedAt(Date.from(now))
        .expiration(Date.from(now.plusSeconds(60L * 60 * 24 * 14)))
        .signWith(key)
        .compact();
  }

  public String subject(String token) {
    return Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload().getSubject();
  }

  @SuppressWarnings("unchecked")
  public List<String> roles(String token) {
    Object roles = Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload().get("roles");
    if (roles instanceof Collection<?> values) {
      return values.stream().map(String::valueOf).toList();
    }
    return List.of();
  }
}
