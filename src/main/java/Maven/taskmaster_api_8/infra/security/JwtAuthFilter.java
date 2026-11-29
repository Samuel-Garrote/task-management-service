package Maven.taskmaster_api_8.infra.security;

import java.io.IOException;

import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/** Lee el token de la cabecera Authorization y establece la identidad de la petición. */
@Component
public class JwtAuthFilter extends OncePerRequestFilter {
  private final JwtService jwtService;

  JwtAuthFilter(JwtService jwtService) {
    this.jwtService = jwtService;
  }

  /**
   * Deja continuar la petición sin identidad cuando no hay token o no es válido; la
   * configuración de seguridad decide entonces si la ruta puede atenderse.
   */
  @Override
  protected void doFilterInternal(@NonNull HttpServletRequest request, @NonNull HttpServletResponse response,
      @NonNull FilterChain filterChain) throws ServletException, IOException {
    String authHeader = request.getHeader("Authorization");
    if (authHeader == null || !authHeader.startsWith("Bearer ")) {
      filterChain.doFilter(request, response);
      return;
    }

    String username = extractValidUsername(authHeader.substring(7));
    if (username != null) {
      UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(username, null, null);
      SecurityContextHolder.getContext().setAuthentication(authToken);
    }
    filterChain.doFilter(request, response);
  }

  // Un token malformado, alterado o caducado deja la petición sin identidad: las rutas protegidas responden 401
  private String extractValidUsername(String token) {
    try {
      String username = jwtService.extractUsername(token);
      return username != null && jwtService.isTokenValid(token, username) ? username : null;
    } catch (JwtException | IllegalArgumentException e) {
      return null;
    }
  }
}
