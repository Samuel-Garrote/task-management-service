package Maven.taskmaster_api_8.infra.in.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ProjectRequest(
    @NotBlank(message = "Project name is required")
    @Size(max = 255, message = "Project name must have at most 255 characters") String name) {
}
