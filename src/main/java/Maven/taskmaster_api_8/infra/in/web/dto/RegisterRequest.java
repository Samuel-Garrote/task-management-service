package Maven.taskmaster_api_8.infra.in.web.dto;

import java.nio.charset.StandardCharsets;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
    @NotBlank(message = "Username is required")
    @Size(min = 3, max = 50, message = "Username must have between 3 and 50 characters") String username,
    @NotBlank(message = "Password is required")
    @Size(min = 8, message = "Password must have at least 8 characters") String password) {

  // BCrypt solo admite 72 bytes, que no equivalen a 72 caracteres si hay tildes o emojis
  @AssertTrue(message = "Password is too long")
  public boolean isPasswordWithinBcryptLimit() {
    return password == null || password.getBytes(StandardCharsets.UTF_8).length <= 72;
  }
}
