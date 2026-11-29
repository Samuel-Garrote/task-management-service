package Maven.taskmaster_api_8.infra.out.persistence.entityMapper;

import org.springframework.stereotype.Component;

import Maven.taskmaster_api_8.domain.model.Project;
import Maven.taskmaster_api_8.infra.out.persistence.entity.ProjectEntity;

@Component
public class ProjectEntityMapper {
  public ProjectEntity toEntity(Project project) {
    return new ProjectEntity(project.getId(), project.getName());
  }

  public Project toDomain(ProjectEntity projectEntity) {
    Project project = new Project(projectEntity.getId(), projectEntity.getName(), null);
    if (projectEntity.getOwner() != null) {
      project.setOwnerId(projectEntity.getOwner().getId());
    }
    return project;
  }
}
