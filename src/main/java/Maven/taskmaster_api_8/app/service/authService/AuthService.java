package Maven.taskmaster_api_8.app.service.authService;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import Maven.taskmaster_api_8.app.exception.ConflictException;
import Maven.taskmaster_api_8.app.exception.UnauthorizedException;
import Maven.taskmaster_api_8.app.port.out.UserRepositoryPort;
import Maven.taskmaster_api_8.domain.model.User;
import Maven.taskmaster_api_8.infra.in.web.dto.LoginRequest;
import Maven.taskmaster_api_8.infra.in.web.dto.LoginResponse;
import Maven.taskmaster_api_8.infra.in.web.dto.RegisterRequest;
import Maven.taskmaster_api_8.infra.in.web.dto.RegisterResponse;
import Maven.taskmaster_api_8.infra.security.JwtService;

/** Registro e inicio de sesión de usuarios. */
@Service
public class AuthService {
  private static final String BAD_CREDENTIALS = "Incorrect username or password";

  private final UserRepositoryPort userRepositoryPort;
  private final JwtService jwtService;
  private final PasswordEncoder passwordEncoder;

  AuthService(UserRepositoryPort userRepositoryPort, JwtService jwtService, PasswordEncoder passwordEncoder) {
    this.userRepositoryPort = userRepositoryPort;
    this.jwtService = jwtService;
    this.passwordEncoder = passwordEncoder;
  }

  /**
   * Registra un usuario y guarda la contraseña cifrada con BCrypt.
   * 
   * @throws ConflictException si el nombre ya está en uso
   */
  public RegisterResponse register(RegisterRequest request) {
    if (userRepositoryPort.findByUsername(request.username()).isPresent()) {
      throw new ConflictException("That username is already taken");
    }
    String hashedPassword = passwordEncoder.encode(request.password());
    User username = new User(request.username(), hashedPassword);
    User savedUser = userRepositoryPort.save(username);
    return new RegisterResponse(savedUser.getId(), savedUser.getUsername());
  }

  /**
   * Comprueba las credenciales y emite un JWT. El mensaje de error es el mismo para usuario
   * inexistente y contraseña incorrecta, para no revelar qué cuentas existen.
   * 
   * @throws UnauthorizedException si las credenciales no son válidas
   */
  public LoginResponse login(LoginRequest request) {
    User user = userRepositoryPort.findByUsername(request.username())
        .orElseThrow(() -> new UnauthorizedException(BAD_CREDENTIALS));

    if (!passwordEncoder.matches(request.password(), user.getPassword())) {
      throw new UnauthorizedException(BAD_CREDENTIALS);
    }

    String token = jwtService.generateToken(user.getUsername());
    return new LoginResponse(token);
  }
}
