package Maven.taskmaster_api_8.app.port.in.taskUseCases;

import java.util.Optional;

import Maven.taskmaster_api_8.domain.model.Task;

/** Caso de uso: consultar una tarea propia. */
public interface FindTaskByIdUseCase {
  Optional<Task> findTaskById(Long id, String username);
}
