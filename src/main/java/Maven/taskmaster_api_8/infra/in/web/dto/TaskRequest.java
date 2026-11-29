package Maven.taskmaster_api_8.infra.in.web.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

// No declara id: el identificador lo asigna la base de datos o procede de la ruta
public record TaskRequest(
    @NotBlank(message = "Title is required")
    @Size(max = 255, message = "Title must have at most 255 characters") String title,
    @NotNull(message = "Project is required") @Valid ProjectReference project) {

  public record ProjectReference(@NotNull(message = "Project is required") Long id) {
  }
}
