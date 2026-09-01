package Maven.taskmaster_api_8.app.service.taskService;

import java.util.List;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import Maven.taskmaster_api_8.app.port.in.taskUseCases.CreateTaskUseCase;
import Maven.taskmaster_api_8.app.port.in.taskUseCases.DeleteTaskUseCase;
import Maven.taskmaster_api_8.app.port.in.taskUseCases.FindByProjectIdUseCase;
import Maven.taskmaster_api_8.app.port.in.taskUseCases.FindTaskByIdUseCase;
import Maven.taskmaster_api_8.app.port.in.taskUseCases.UpdateTaskUseCase;
import Maven.taskmaster_api_8.app.port.out.TaskRepositoryPort;
import Maven.taskmaster_api_8.domain.model.Task;
import Maven.taskmaster_api_8.infra.in.web.dto.TaskCreatedEvent;
import Maven.taskmaster_api_8.infra.out.messaging.TaskEventProducer;

@Service
public class TaskService
    implements CreateTaskUseCase, FindByProjectIdUseCase, FindTaskByIdUseCase, DeleteTaskUseCase,
    UpdateTaskUseCase {

  private static final Logger log = LoggerFactory.getLogger(TaskService.class);

  private final TaskRepositoryPort taskRepositoryPort;
  private final TaskEventProducer taskEventProducer;

  TaskService(TaskRepositoryPort taskRepositoryPort, TaskEventProducer taskEventProducer) {
    this.taskRepositoryPort = taskRepositoryPort;
    this.taskEventProducer = taskEventProducer;
  }

  @Override
  public Task createTask(Task task) {
    Task savedTask = taskRepositoryPort.save(task);

    try {
      taskEventProducer.publishTaskCreated(new TaskCreatedEvent(savedTask.getId(), savedTask.getTitle()));
    } catch (Exception e) {
      log.error("Failed to publish TaskCreatedEvent for task id={}", savedTask.getId(), e);
    }

    return savedTask;
  }

  @Override
  public Task updateTask(Long id, Task task) {
    return taskRepositoryPort.updateTask(id, task);
  }

  @Override
  public Optional<Task> findTaskById(Long id) {
    return taskRepositoryPort.findTaskById(id);
  }

  @Override
  public void deleteTask(Long id) {
    taskRepositoryPort.deleteTask(id);
  }

  @Override
  public List<Task> findByProjectId(Long id) {
    return taskRepositoryPort.findByProjectId(id);
  }
}