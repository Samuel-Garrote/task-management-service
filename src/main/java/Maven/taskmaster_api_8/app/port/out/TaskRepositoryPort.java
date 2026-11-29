package Maven.taskmaster_api_8.app.port.out;

import java.util.List;
import java.util.Optional;

import Maven.taskmaster_api_8.domain.model.Task;

/** Puerto de salida para la persistencia de tareas. */
public interface TaskRepositoryPort {
  Task save(Task task);

  Optional<Task> findByIdAndOwnerId(Long id, Long ownerId);

  void deleteTask(Long id);

  List<Task> findByProjectId(Long projectId);
}
