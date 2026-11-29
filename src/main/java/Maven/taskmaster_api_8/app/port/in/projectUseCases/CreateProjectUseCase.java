package Maven.taskmaster_api_8.app.port.in.projectUseCases;

import Maven.taskmaster_api_8.domain.model.Project;

public interface CreateProjectUseCase {
  Project createProject(Project project, String username);
}