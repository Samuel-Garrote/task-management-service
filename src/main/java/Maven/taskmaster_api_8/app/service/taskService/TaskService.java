package Maven.taskmaster_api_8.app.service.taskService;

import java.util.List;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import Maven.taskmaster_api_8.app.exception.ResourceNotFoundException;
import Maven.taskmaster_api_8.app.port.in.taskUseCases.CreateTaskUseCase;
import Maven.taskmaster_api_8.app.port.in.taskUseCases.DeleteTaskUseCase;
import Maven.taskmaster_api_8.app.port.in.taskUseCases.FindByProjectIdUseCase;
import Maven.taskmaster_api_8.app.port.in.taskUseCases.FindTaskByIdUseCase;
import Maven.taskmaster_api_8.app.port.in.taskUseCases.UpdateTaskUseCase;
import Maven.taskmaster_api_8.app.port.out.ProjectRepositoryPort;
import Maven.taskmaster_api_8.app.port.out.TaskRepositoryPort;
import Maven.taskmaster_api_8.app.service.authService.AuthenticatedUserResolver;
import Maven.taskmaster_api_8.domain.model.Project;
import Maven.taskmaster_api_8.domain.model.Task;
import Maven.taskmaster_api_8.infra.in.web.dto.TaskCreatedEvent;
import Maven.taskmaster_api_8.infra.out.messaging.TaskEventProducer;

/**
 * Coordina las operaciones sobre tareas y aplica el control de propiedad.
 * Los recursos ajenos se tratan como inexistentes para no revelar sus identificadores.
 */
@Service
public class TaskService
    implements CreateTaskUseCase, FindByProjectIdUseCase, FindTaskByIdUseCase, DeleteTaskUseCase,
    UpdateTaskUseCase {
  private static final Logger log = LoggerFactory.getLogger(TaskService.class);

  private final TaskRepositoryPort taskRepositoryPort;
  private final ProjectRepositoryPort projectRepositoryPort;
  private final AuthenticatedUserResolver userResolver;
  private final TaskEventProducer taskEventProducer;

  public TaskService(TaskRepositoryPort taskRepositoryPort, ProjectRepositoryPort projectRepositoryPort,
      AuthenticatedUserResolver userResolver, TaskEventProducer taskEventProducer) {
    this.taskRepositoryPort = taskRepositoryPort;
    this.projectRepositoryPort = projectRepositoryPort;
    this.userResolver = userResolver;
    this.taskEventProducer = taskEventProducer;
  }

  /**
   * Crea una tarea en un proyecto propio y publica después su evento. Un fallo al publicar
   * se registra, pero no impide conservar la tarea.
   * 
   * @throws ResourceNotFoundException si el proyecto no existe o pertenece a otro usuario
   */
  @Override
  public Task createTask(String title, Long projectId, String username) {
    Project project = findOwnedProject(projectId, userResolver.resolveId(username));
    Task savedTask = taskRepositoryPort.save(new Task(null, title, project));

    try {
      taskEventProducer.publishTaskCreated(new TaskCreatedEvent(savedTask.getId(), savedTask.getTitle()));
    } catch (Exception e) {
      log.error("Failed to publish TaskCreatedEvent for task id={}", savedTask.getId(), e);
    }

    return savedTask;
  }

  /**
   * Modifica el título y el proyecto, comprobando la propiedad de la tarea y del proyecto de destino.
   * 
   * @throws ResourceNotFoundException si alguno no existe o es ajeno
   */
  @Override
  public Task updateTask(Long id, String title, Long projectId, String username) {
    Long ownerId = userResolver.resolveId(username);
    Task task = findOwnedTask(id, ownerId);
    task.setTitle(title);
    task.setProject(findOwnedProject(projectId, ownerId));
    return taskRepositoryPort.save(task);
  }

  /** Busca una tarea del usuario; devuelve vacío si no existe o es ajena. */
  @Override
  public Optional<Task> findTaskById(Long id, String username) {
    return taskRepositoryPort.findByIdAndOwnerId(id, userResolver.resolveId(username));
  }

  /**
   * Elimina una tarea propia.
   * 
   * @throws ResourceNotFoundException si no existe o es ajena
   */
  @Override
  public void deleteTask(Long id, String username) {
    Task task = findOwnedTask(id, userResolver.resolveId(username));
    taskRepositoryPort.deleteTask(task.getId());
  }

  /**
   * Lista las tareas de un proyecto propio.
   * 
   * @throws ResourceNotFoundException si el proyecto no existe o es ajeno
   */
  @Override
  public List<Task> findByProjectId(Long projectId, String username) {
    Project project = findOwnedProject(projectId, userResolver.resolveId(username));
    return taskRepositoryPort.findByProjectId(project.getId());
  }

  private Project findOwnedProject(Long projectId, Long ownerId) {
    return projectRepositoryPort.findByIdAndOwnerId(projectId, ownerId)
        .orElseThrow(() -> new ResourceNotFoundException("Project not found"));
  }

  private Task findOwnedTask(Long id, Long ownerId) {
    return taskRepositoryPort.findByIdAndOwnerId(id, ownerId)
        .orElseThrow(() -> new ResourceNotFoundException("Task not found"));
  }
}
