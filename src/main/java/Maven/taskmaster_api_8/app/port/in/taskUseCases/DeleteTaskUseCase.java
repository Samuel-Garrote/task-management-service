package Maven.taskmaster_api_8.app.port.in.taskUseCases;

/** Caso de uso: eliminar una tarea propia. */
public interface DeleteTaskUseCase {
  void deleteTask(Long id, String username);
}
