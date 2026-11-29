package Maven.taskmaster_api_8.app.port.in.taskUseCases;

public interface DeleteTaskUseCase {
  void deleteTask(Long id, String username);
}
