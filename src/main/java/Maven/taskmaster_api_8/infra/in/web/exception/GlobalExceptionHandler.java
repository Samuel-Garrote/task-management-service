package Maven.taskmaster_api_8.infra.in.web.exception;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import Maven.taskmaster_api_8.app.exception.ConflictException;
import Maven.taskmaster_api_8.app.exception.ResourceNotFoundException;
import Maven.taskmaster_api_8.app.exception.UnauthorizedException;
import Maven.taskmaster_api_8.infra.in.web.dto.ErrorResponse;

/** Traduce las excepciones de la aplicación a respuestas HTTP homogéneas. */
@RestControllerAdvice
public class GlobalExceptionHandler {
  /** Responde 400 con el primer error de cada campo. */
  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException exception) {
    Map<String, String> errors = new LinkedHashMap<>();
    exception.getBindingResult().getFieldErrors()
        .forEach(error -> errors.putIfAbsent(error.getField(), error.getDefaultMessage()));
    return ResponseEntity.badRequest().body(new ErrorResponse("Validation failed", errors));
  }

  /** Responde 400 ante un JSON ilegible o un identificador no numérico. */
  @ExceptionHandler({ HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class })
  public ResponseEntity<ErrorResponse> handleMalformedRequest(Exception exception) {
    return error(HttpStatus.BAD_REQUEST, "Malformed request");
  }

  /** Responde 401 cuando falta una identidad válida. */
  @ExceptionHandler(UnauthorizedException.class)
  public ResponseEntity<ErrorResponse> handleUnauthorized(UnauthorizedException exception) {
    return error(HttpStatus.UNAUTHORIZED, exception.getMessage());
  }

  /** Responde 404 ante recursos inexistentes o ajenos. */
  @ExceptionHandler(ResourceNotFoundException.class)
  public ResponseEntity<ErrorResponse> handleNotFound(ResourceNotFoundException exception) {
    return error(HttpStatus.NOT_FOUND, exception.getMessage());
  }

  /** Responde 409 cuando el dato ya existe. */
  @ExceptionHandler(ConflictException.class)
  public ResponseEntity<ErrorResponse> handleConflict(ConflictException exception) {
    return error(HttpStatus.CONFLICT, exception.getMessage());
  }

  /** Responde 409 si la base de datos rechaza la operación por integridad. */
  @ExceptionHandler(DataIntegrityViolationException.class)
  public ResponseEntity<ErrorResponse> handleIntegrity(DataIntegrityViolationException exception) {
    return error(HttpStatus.CONFLICT, "The operation conflicts with the stored data");
  }

  private ResponseEntity<ErrorResponse> error(HttpStatus status, String message) {
    return ResponseEntity.status(status).body(new ErrorResponse(message));
  }
}
