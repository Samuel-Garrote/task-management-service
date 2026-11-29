package Maven.taskmaster_api_8.infra.in.web.controller;

import java.security.Principal;
import java.util.List;
import java.util.Optional;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import Maven.taskmaster_api_8.app.port.in.taskUseCases.CreateTaskUseCase;
import Maven.taskmaster_api_8.app.port.in.taskUseCases.DeleteTaskUseCase;
import Maven.taskmaster_api_8.app.port.in.taskUseCases.FindByProjectIdUseCase;
import Maven.taskmaster_api_8.app.port.in.taskUseCases.FindTaskByIdUseCase;
import Maven.taskmaster_api_8.app.port.in.taskUseCases.UpdateTaskUseCase;
import Maven.taskmaster_api_8.domain.model.Task;
import Maven.taskmaster_api_8.infra.in.web.dto.TaskRequest;
import Maven.taskmaster_api_8.infra.in.web.dto.TaskResponse;
import Maven.taskmaster_api_8.infra.in.web.mapper.TaskMapper;
import jakarta.validation.Valid;

/** API REST de tareas. La identidad del token se traslada a cada caso de uso. */
@RestController
@RequestMapping("/tasks")
public class TaskController {
  private final CreateTaskUseCase createTaskUseCase;
  private final FindTaskByIdUseCase findTaskByIdUseCase;
  private final UpdateTaskUseCase updateTaskUseCase;
  private final DeleteTaskUseCase deleteTaskUseCase;
  private final FindByProjectIdUseCase findByProjectIdUseCase;
  private final TaskMapper taskMapper;

  TaskController(CreateTaskUseCase createTaskUseCase, FindTaskByIdUseCase findTaskByIdUseCase,
      UpdateTaskUseCase updateTaskUseCase, DeleteTaskUseCase deleteTaskUseCase,
      FindByProjectIdUseCase findByProjectIdUseCase, TaskMapper taskMapper) {
    this.createTaskUseCase = createTaskUseCase;
    this.findTaskByIdUseCase = findTaskByIdUseCase;
    this.updateTaskUseCase = updateTaskUseCase;
    this.deleteTaskUseCase = deleteTaskUseCase;
    this.findByProjectIdUseCase = findByProjectIdUseCase;
    this.taskMapper = taskMapper;
  }

  /** Crea una tarea; el identificador lo asigna la base de datos. */
  @PostMapping()
  public ResponseEntity<TaskResponse> createTask(@Valid @RequestBody TaskRequest request, Principal principal) {
    Task createTask = createTaskUseCase.createTask(request.title(), request.project().id(), principal.getName());
    return ResponseEntity.ok(taskMapper.toResponse(createTask));
  }

  /** Devuelve la tarea o 404 si no existe o es ajena. */
  @GetMapping("/{id}")
  public ResponseEntity<TaskResponse> findById(@PathVariable Long id, Principal principal) {
    Optional<Task> taskFound = findTaskByIdUseCase.findTaskById(id, principal.getName());

    if (taskFound.isPresent()) {
      return ResponseEntity.ok(taskMapper.toResponse(taskFound.get()));
    } else {
      return ResponseEntity.notFound().build();
    }
  }

  /** Actualiza el título y el proyecto de una tarea propia. */
  @PutMapping("/{id}")
  public ResponseEntity<TaskResponse> updateTask(@PathVariable Long id, @Valid @RequestBody TaskRequest request,
      Principal principal) {
    Task updatedTask = updateTaskUseCase.updateTask(id, request.title(), request.project().id(),
        principal.getName());
    return ResponseEntity.ok(taskMapper.toResponse(updatedTask));
  }

  /** Elimina una tarea propia y responde 204. */
  @DeleteMapping("/{id}")
  public ResponseEntity<Void> deleteTask(@PathVariable Long id, Principal principal) {
    deleteTaskUseCase.deleteTask(id, principal.getName());
    return ResponseEntity.noContent().build();
  }

  /** Lista las tareas de un proyecto propio. */
  @GetMapping("/project/{projectId}")
  public ResponseEntity<List<TaskResponse>> findByProjectId(@PathVariable Long projectId, Principal principal) {
    List<TaskResponse> tasks = findByProjectIdUseCase.findByProjectId(projectId, principal.getName()).stream()
        .map(task -> taskMapper.toResponse(task))
        .toList();
    return ResponseEntity.ok(tasks);
  }
}
