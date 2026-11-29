package Maven.taskmaster_api_8.infra.security;

import java.util.Date;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

/** Genera y valida los tokens JWT firmados con la clave de la aplicación. */
@Service
public class JwtService {
  private final String secretKey;

  JwtService(@Value("${app.jwt.secret}") String secretKey) {
    this.secretKey = secretKey;
  }

  private SecretKey getSigningKey() {
    return Keys.hmacShaKeyFor(secretKey.getBytes());
  }

  /** Emite un token con el nombre de usuario como sujeto y una hora de validez. */
  public String generateToken(String username) {

    long expirationMs = 1000 * 60 * 60;

    return Jwts.builder()
        .subject(username)
        .issuedAt(new Date())
        .expiration(new Date(System.currentTimeMillis() + expirationMs))
        .signWith(getSigningKey())
        .compact();
  }

  /** Verifica la firma y devuelve el sujeto del token. */
  public String extractUsername(String token) {
    Claims claims = Jwts.parser()
        .verifyWith(getSigningKey()).build()
        .parseSignedClaims(token).getPayload();
    return claims.getSubject();
  }

  public boolean isTokenExpired(String token) {
    Claims claims = Jwts.parser()
        .verifyWith(getSigningKey()).build()
        .parseSignedClaims(token).getPayload();
    return claims.getExpiration().before(new Date());
  }

  /** Indica si el token pertenece al usuario y no ha caducado. */
  public boolean isTokenValid(String token, String username) {
    String extractedUsername = extractUsername(token);
    return extractedUsername.equals(username) && !isTokenExpired(token);
  }
}
