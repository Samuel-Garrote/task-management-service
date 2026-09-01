package Maven.taskmaster_api_8.app.service.projectService;

import java.util.List;

import org.springframework.stereotype.Service;

import Maven.taskmaster_api_8.app.port.in.projectUseCases.CreateProjectUseCase;
import Maven.taskmaster_api_8.app.port.in.projectUseCases.FindAllProjectsUseCase;
import Maven.taskmaster_api_8.app.port.out.ProjectRepositoryPort;
import Maven.taskmaster_api_8.domain.model.Project;

@Service
public class ProjectService implements CreateProjectUseCase, FindAllProjectsUseCase {
  private final ProjectRepositoryPort projectRepositoryPort;

  ProjectService(ProjectRepositoryPort projectRepositoryPort) {
    this.projectRepositoryPort = projectRepositoryPort;
  }

  @Override
  public Project createProject(Project project) {
    return projectRepositoryPort.save(project);
  }

  @Override
  public List<Project> findAllProjects() {
    return projectRepositoryPort.findAll();
  }
}
