package Maven.taskmaster_api_8.app.port.in.projectUseCases;

import java.util.List;

import Maven.taskmaster_api_8.domain.model.Project;

public interface FindAllProjectsUseCase {
  List<Project> findAllProjects(String username);
}
