package Maven.taskmaster_api_8.app.port.out;

import java.util.List;
import java.util.Optional;

import Maven.taskmaster_api_8.domain.model.Project;

/** Puerto de salida para la persistencia de proyectos. */
public interface ProjectRepositoryPort {
  Project save(Project project);

  List<Project> findByOwnerId(Long ownerId);

  Optional<Project> findByIdAndOwnerId(Long id, Long ownerId);
}
