package Maven.taskmaster_api_8.infra.out.messaging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import Maven.taskmaster_api_8.infra.in.web.dto.TaskCreatedEvent;

/** Recibe los eventos de creación de tareas. Sus fallos los gestiona KafkaErrorConfig. */
@Component
public class TaskEventConsumer {
  private static final Logger log = LoggerFactory.getLogger(TaskEventConsumer.class);

  /** Procesa un evento; por ahora se limita a registrarlo. */
  @KafkaListener(topics = "task-created", groupId = "taskmaster-group")
  public void consume(TaskCreatedEvent event) {
    log.info("Received event {}", event);
  }
}
