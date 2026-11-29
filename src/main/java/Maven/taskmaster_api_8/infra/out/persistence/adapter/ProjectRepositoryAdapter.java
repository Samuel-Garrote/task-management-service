package Maven.taskmaster_api_8.infra.out.persistence.adapter;

import java.util.List;

import org.springframework.stereotype.Component;

import Maven.taskmaster_api_8.app.port.out.ProjectRepositoryPort;
import Maven.taskmaster_api_8.domain.model.Project;
import Maven.taskmaster_api_8.infra.out.persistence.entity.ProjectEntity;
import Maven.taskmaster_api_8.infra.out.persistence.entityMapper.ProjectEntityMapper;
import Maven.taskmaster_api_8.infra.out.persistence.repo.ProjectRepository;
import Maven.taskmaster_api_8.infra.out.persistence.repo.UserRepository;

@Component
public class ProjectRepositoryAdapter implements ProjectRepositoryPort {
  private ProjectRepository projectRepository;
  private ProjectEntityMapper projectEntityMapper;
  private UserRepository userRepository;

  ProjectRepositoryAdapter(ProjectRepository projectRepository, ProjectEntityMapper projectEntityMapper,
      UserRepository userRepository) {
    this.projectRepository = projectRepository;
    this.projectEntityMapper = projectEntityMapper;
    this.userRepository = userRepository;
  }

  @Override
  public Project save(Project project) {
    ProjectEntity entity = projectEntityMapper.toEntity(project);
    if (project.getOwnerId() != null) {
      entity.setOwner(userRepository.getReferenceById(project.getOwnerId()));
    }
    ProjectEntity savedEntity = projectRepository.save(entity);
    Project domain = projectEntityMapper.toDomain(savedEntity);
    return domain;
  }

  @Override
  public List<Project> findAll() {
    return projectRepository.findAll().stream()
        .map(entity -> projectEntityMapper.toDomain(entity))
        .toList();
  }
}
