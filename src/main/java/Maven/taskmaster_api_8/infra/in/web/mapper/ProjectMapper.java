package Maven.taskmaster_api_8.infra.in.web.mapper;

import org.springframework.stereotype.Component;

import Maven.taskmaster_api_8.domain.model.Project;
import Maven.taskmaster_api_8.infra.in.web.dto.ProjectResponse;

@Component
public class ProjectMapper {
  public ProjectResponse toResponse(Project project) {
    ProjectResponse response = new ProjectResponse(project.getId(), project.getName());
    return response;
  }
}
