package Maven.taskmaster_api_8.app.port.in.taskUseCases;

import java.util.List;

import Maven.taskmaster_api_8.domain.model.Task;

/** Caso de uso: listar las tareas de un proyecto propio. */
public interface FindByProjectIdUseCase {
  List<Task> findByProjectId(Long projectId, String username);
}
