package Maven.taskmaster_api_8.app.port.in.taskUseCases;

import Maven.taskmaster_api_8.domain.model.Task;

/** Caso de uso: editar una tarea propia. */
public interface UpdateTaskUseCase {
  Task updateTask(Long id, String title, Long projectId, String username);
}
