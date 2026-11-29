package Maven.taskmaster_api_8.app.port.in.taskUseCases;

import Maven.taskmaster_api_8.domain.model.Task;

public interface UpdateTaskUseCase {
  Task updateTask(Long id, String title, Long projectId, String username);
}
