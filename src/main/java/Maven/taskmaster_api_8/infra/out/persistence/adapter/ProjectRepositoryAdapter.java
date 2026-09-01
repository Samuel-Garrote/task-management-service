package Maven.taskmaster_api_8.infra.out.persistence.adapter;

import java.util.List;

import org.springframework.stereotype.Component;

import Maven.taskmaster_api_8.app.port.out.ProjectRepositoryPort;
import Maven.taskmaster_api_8.domain.model.Project;
import Maven.taskmaster_api_8.infra.out.persistence.entity.ProjectEntity;
import Maven.taskmaster_api_8.infra.out.persistence.entityMapper.ProjectEntityMapper;
import Maven.taskmaster_api_8.infra.out.persistence.repo.ProjectRepository;

@Component
public class ProjectRepositoryAdapter implements ProjectRepositoryPort {
  private ProjectRepository projectRepository;
  private ProjectEntityMapper projectEntityMapper;

  ProjectRepositoryAdapter(ProjectRepository projectRepository, ProjectEntityMapper projectEntityMapper) {
    this.projectRepository = projectRepository;
    this.projectEntityMapper = projectEntityMapper;
  }

  @Override
  public Project save(Project project) {
    ProjectEntity entity = projectEntityMapper.toEntity(project);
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
