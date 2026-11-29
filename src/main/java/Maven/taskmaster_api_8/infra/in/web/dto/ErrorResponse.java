package Maven.taskmaster_api_8.infra.in.web.dto;

import java.util.Map;

/** Contrato común de los errores: mensaje general y errores por campo. */
public record ErrorResponse(String message, Map<String, String> errors) {
  public ErrorResponse(String message) {
    this(message, Map.of());
  }
}
