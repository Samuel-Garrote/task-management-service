package Maven.taskmaster_api_8.app.service.authService;

import org.springframework.stereotype.Component;

import Maven.taskmaster_api_8.app.exception.UnauthorizedException;
import Maven.taskmaster_api_8.app.port.out.UserRepositoryPort;
import Maven.taskmaster_api_8.domain.model.User;

@Component
public class AuthenticatedUserResolver {
  private final UserRepositoryPort userRepositoryPort;

  public AuthenticatedUserResolver(UserRepositoryPort userRepositoryPort) {
    this.userRepositoryPort = userRepositoryPort;
  }

  // Un token firmado puede pertenecer a una cuenta que ya no existe
  public Long resolveId(String username) {
    return userRepositoryPort.findByUsername(username)
        .map(User::getId)
        .orElseThrow(() -> new UnauthorizedException("The authenticated user does not exist"));
  }
}
