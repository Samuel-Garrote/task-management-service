package Maven.taskmaster_api_8.infra.in.web.controller;

import java.security.Principal;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import Maven.taskmaster_api_8.app.port.in.projectUseCases.CreateProjectUseCase;
import Maven.taskmaster_api_8.app.port.in.projectUseCases.FindAllProjectsUseCase;
import Maven.taskmaster_api_8.domain.model.Project;
import Maven.taskmaster_api_8.infra.in.web.dto.ProjectRequest;
import Maven.taskmaster_api_8.infra.in.web.dto.ProjectResponse;
import Maven.taskmaster_api_8.infra.in.web.mapper.ProjectMapper;
import jakarta.validation.Valid;

/** API REST de proyectos del usuario autenticado. */
@RestController
@RequestMapping("/projects")
public class ProjectController {
  private final CreateProjectUseCase createProjectUseCase;
  private final FindAllProjectsUseCase findAllProjectsUseCase;
  private final ProjectMapper projectMapper;

  ProjectController(CreateProjectUseCase createProjectUseCase, FindAllProjectsUseCase findAllProjectsUseCase,
      ProjectMapper projectMapper) {
    this.createProjectUseCase = createProjectUseCase;
    this.findAllProjectsUseCase = findAllProjectsUseCase;
    this.projectMapper = projectMapper;
  }

  /** Crea un proyecto cuyo propietario es el usuario del token. */
  @PostMapping
  public ResponseEntity<ProjectResponse> createProject(@Valid @RequestBody ProjectRequest request,
      Principal principal) {
    Project project = new Project(null, request.name(), null);
    Project createdProject = createProjectUseCase.createProject(project, principal.getName());
    return ResponseEntity.ok(projectMapper.toResponse(createdProject));
  }

  /** Lista los proyectos propios. */
  @GetMapping
  public ResponseEntity<List<ProjectResponse>> findAll(Principal principal) {
    List<ProjectResponse> projects = findAllProjectsUseCase.findAllProjects(principal.getName()).stream()
        .map(project -> projectMapper.toResponse(project)).toList();
    return ResponseEntity.ok(projects);
  }
}
