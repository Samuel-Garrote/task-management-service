package Maven.taskmaster_api_8.app.exception;

/** El recurso no existe o pertenece a otro usuario. */
public class ResourceNotFoundException extends RuntimeException {
  public ResourceNotFoundException(String message) {
    super(message);
  }
}
