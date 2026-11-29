package Maven.taskmaster_api_8;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import Maven.taskmaster_api_8.app.exception.ResourceNotFoundException;
import Maven.taskmaster_api_8.app.port.out.ProjectRepositoryPort;
import Maven.taskmaster_api_8.app.port.out.TaskRepositoryPort;
import Maven.taskmaster_api_8.app.service.authService.AuthenticatedUserResolver;
import Maven.taskmaster_api_8.app.service.taskService.TaskService;
import Maven.taskmaster_api_8.domain.model.Project;
import Maven.taskmaster_api_8.domain.model.Task;
import Maven.taskmaster_api_8.infra.in.web.dto.TaskCreatedEvent;
import Maven.taskmaster_api_8.infra.out.messaging.TaskEventProducer;

@ExtendWith(MockitoExtension.class)
public class TaskServiceTest {
  private static final Long OWNER_ID = 7L;

  @Mock
  private TaskRepositoryPort taskRepositoryPort;
  @Mock
  private ProjectRepositoryPort projectRepositoryPort;
  @Mock
  private AuthenticatedUserResolver userResolver;
  @Mock
  private TaskEventProducer taskEventProducer;
  @InjectMocks
  private TaskService taskService;

  private final Project project = new Project(1L, "Groceries", new ArrayList<>());

  @BeforeEach
  void setUp() {
    when(userResolver.resolveId("ana")).thenReturn(OWNER_ID);
  }

  @Test
  void shouldCreateTaskWithoutIdInOwnedProject() {
    when(projectRepositoryPort.findByIdAndOwnerId(1L, OWNER_ID)).thenReturn(Optional.of(project));
    when(taskRepositoryPort.save(any(Task.class))).thenReturn(new Task(1L, "Buy milk", project));

    Task result = taskService.createTask("Buy milk", 1L, "ana");

    ArgumentCaptor<Task> saved = ArgumentCaptor.forClass(Task.class);
    verify(taskRepositoryPort).save(saved.capture());
    assertThat(saved.getValue().getId()).isNull();
    assertThat(saved.getValue().getProject()).isEqualTo(project);
    assertThat(result.getId()).isEqualTo(1L);
    verify(taskEventProducer).publishTaskCreated(new TaskCreatedEvent(1L, "Buy milk"));
  }

  @Test
  void shouldKeepTaskWhenPublishingFails() {
    when(projectRepositoryPort.findByIdAndOwnerId(1L, OWNER_ID)).thenReturn(Optional.of(project));
    when(taskRepositoryPort.save(any(Task.class))).thenReturn(new Task(1L, "Buy milk", project));
    doThrow(new IllegalStateException("no broker")).when(taskEventProducer).publishTaskCreated(any());

    assertThat(taskService.createTask("Buy milk", 1L, "ana").getId()).isEqualTo(1L);
  }

  @Test
  void shouldNotCreateTaskInForeignProject() {
    when(projectRepositoryPort.findByIdAndOwnerId(2L, OWNER_ID)).thenReturn(Optional.empty());

    assertThatThrownBy(() -> taskService.createTask("Buy milk", 2L, "ana"))
        .isInstanceOf(ResourceNotFoundException.class);
    verify(taskRepositoryPort, never()).save(any());
    verifyNoInteractions(taskEventProducer);
  }

  @Test
  void shouldReturnTaskFound() {
    when(taskRepositoryPort.findByIdAndOwnerId(1L, OWNER_ID)).thenReturn(Optional.of(new Task(1L, "task1", project)));

    assertThat(taskService.findTaskById(1L, "ana")).get().extracting(Task::getTitle).isEqualTo("task1");
  }

  @Test
  void shouldReturnTaskNotFound() {
    when(taskRepositoryPort.findByIdAndOwnerId(99L, OWNER_ID)).thenReturn(Optional.empty());

    assertThat(taskService.findTaskById(99L, "ana")).isEmpty();
  }

  @Test
  void shouldUpdateOwnedTask() {
    Task task = new Task(1L, "task1", project);
    when(taskRepositoryPort.findByIdAndOwnerId(1L, OWNER_ID)).thenReturn(Optional.of(task));
    when(projectRepositoryPort.findByIdAndOwnerId(1L, OWNER_ID)).thenReturn(Optional.of(project));
    when(taskRepositoryPort.save(task)).thenReturn(task);

    Task result = taskService.updateTask(1L, "Task1", 1L, "ana");

    assertThat(result.getTitle()).isEqualTo("Task1");
    assertThat(result.getProject()).isEqualTo(project);
  }

  @Test
  void shouldNotUpdateForeignTask() {
    when(taskRepositoryPort.findByIdAndOwnerId(1L, OWNER_ID)).thenReturn(Optional.empty());

    assertThatThrownBy(() -> taskService.updateTask(1L, "Task1", 1L, "ana"))
        .isInstanceOf(ResourceNotFoundException.class);
    verify(taskRepositoryPort, never()).save(any());
  }

  @Test
  void shouldNotMoveTaskToForeignProject() {
    when(taskRepositoryPort.findByIdAndOwnerId(1L, OWNER_ID)).thenReturn(Optional.of(new Task(1L, "task1", project)));
    when(projectRepositoryPort.findByIdAndOwnerId(2L, OWNER_ID)).thenReturn(Optional.empty());

    assertThatThrownBy(() -> taskService.updateTask(1L, "Task1", 2L, "ana"))
        .isInstanceOf(ResourceNotFoundException.class);
    verify(taskRepositoryPort, never()).save(any());
  }

  @Test
  void shouldDeleteOwnedTask() {
    when(taskRepositoryPort.findByIdAndOwnerId(1L, OWNER_ID)).thenReturn(Optional.of(new Task(1L, "task1", project)));

    taskService.deleteTask(1L, "ana");

    verify(taskRepositoryPort).deleteTask(1L);
  }

  @Test
  void shouldNotDeleteForeignTask() {
    when(taskRepositoryPort.findByIdAndOwnerId(1L, OWNER_ID)).thenReturn(Optional.empty());

    assertThatThrownBy(() -> taskService.deleteTask(1L, "ana")).isInstanceOf(ResourceNotFoundException.class);
    verify(taskRepositoryPort, never()).deleteTask(any());
  }

  @Test
  void shouldReturnTasksWhenProjectHasTasks() {
    when(projectRepositoryPort.findByIdAndOwnerId(1L, OWNER_ID)).thenReturn(Optional.of(project));
    when(taskRepositoryPort.findByProjectId(1L))
        .thenReturn(List.of(new Task(1L, "hello", project), new Task(2L, "bye", project)));

    assertThat(taskService.findByProjectId(1L, "ana")).extracting(Task::getTitle).containsExactly("hello", "bye");
  }
}
