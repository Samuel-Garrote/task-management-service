package Maven.taskmaster_api_8.app.exception;

/** El dato entra en conflicto con otro existente. */
public class ConflictException extends RuntimeException {
  public ConflictException(String message) {
    super(message);
  }
}
