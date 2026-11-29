package Maven.taskmaster_api_8.app.service.projectService;

import java.util.List;

import org.springframework.stereotype.Service;

import Maven.taskmaster_api_8.app.port.in.projectUseCases.CreateProjectUseCase;
import Maven.taskmaster_api_8.app.port.in.projectUseCases.FindAllProjectsUseCase;
import Maven.taskmaster_api_8.app.port.out.ProjectRepositoryPort;
import Maven.taskmaster_api_8.app.service.authService.AuthenticatedUserResolver;
import Maven.taskmaster_api_8.domain.model.Project;

/** Gestiona los proyectos del usuario autenticado. */
@Service
public class ProjectService implements CreateProjectUseCase, FindAllProjectsUseCase {
  private final ProjectRepositoryPort projectRepositoryPort;
  private final AuthenticatedUserResolver userResolver;

  public ProjectService(ProjectRepositoryPort projectRepositoryPort, AuthenticatedUserResolver userResolver) {
    this.projectRepositoryPort = projectRepositoryPort;
    this.userResolver = userResolver;
  }

  /** Crea un proyecto y lo asigna al usuario del token; ignora cualquier identificador recibido. */
  @Override
  public Project createProject(Project project, String username) {
    project.setId(null);
    project.setOwnerId(userResolver.resolveId(username));
    return projectRepositoryPort.save(project);
  }

  /** Devuelve únicamente los proyectos del usuario. */
  @Override
  public List<Project> findAllProjects(String username) {
    return projectRepositoryPort.findByOwnerId(userResolver.resolveId(username));
  }
}
