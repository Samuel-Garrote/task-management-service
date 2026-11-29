package Maven.taskmaster_api_8.app.exception;

/** La petición carece de una identidad o credenciales válidas. */
public class UnauthorizedException extends RuntimeException {
  public UnauthorizedException(String message) {
    super(message);
  }
}
