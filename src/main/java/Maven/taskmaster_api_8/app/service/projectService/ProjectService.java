package Maven.taskmaster_api_8.app.service.projectService;

import java.util.List;

import org.springframework.stereotype.Service;

import Maven.taskmaster_api_8.app.port.in.projectUseCases.CreateProjectUseCase;
import Maven.taskmaster_api_8.app.port.in.projectUseCases.FindAllProjectsUseCase;
import Maven.taskmaster_api_8.app.port.out.ProjectRepositoryPort;
import Maven.taskmaster_api_8.app.port.out.UserRepositoryPort;
import Maven.taskmaster_api_8.domain.model.Project;
import Maven.taskmaster_api_8.domain.model.User;

@Service
public class ProjectService implements CreateProjectUseCase, FindAllProjectsUseCase {
  private final ProjectRepositoryPort projectRepositoryPort;
  private final UserRepositoryPort userRepositoryPort;

  ProjectService(ProjectRepositoryPort projectRepositoryPort, UserRepositoryPort userRepositoryPort) {
    this.projectRepositoryPort = projectRepositoryPort;
    this.userRepositoryPort = userRepositoryPort;
  }

  @Override
  public Project createProject(Project project, String username) {
    User owner = userRepositoryPort.findByUsername(username)
        .orElseThrow(() -> new IllegalArgumentException("User doesnt exist"));

    project.setId(null);
    project.setOwnerId(owner.getId());
    return projectRepositoryPort.save(project);
  }

  @Override
  public List<Project> findAllProjects() {
    return projectRepositoryPort.findAll();
  }
}
