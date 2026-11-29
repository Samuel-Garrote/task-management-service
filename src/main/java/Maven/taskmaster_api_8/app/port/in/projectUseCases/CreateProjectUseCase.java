package Maven.taskmaster_api_8.app.port.in.projectUseCases;

import Maven.taskmaster_api_8.domain.model.Project;

/** Caso de uso: crear un proyecto para el usuario autenticado. */
public interface CreateProjectUseCase {
  Project createProject(Project project, String username);
}