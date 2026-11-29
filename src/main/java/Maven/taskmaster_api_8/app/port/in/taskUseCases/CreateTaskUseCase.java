package Maven.taskmaster_api_8.app.port.in.taskUseCases;

import Maven.taskmaster_api_8.domain.model.Task;

public interface CreateTaskUseCase {
  Task createTask(String title, Long projectId, String username);
}
