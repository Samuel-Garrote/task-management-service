package Maven.taskmaster_api_8.infra.out.messaging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import Maven.taskmaster_api_8.infra.in.web.dto.TaskCreatedEvent;

/** Publica en Kafka los eventos de creación de tareas. */
@Component
public class TaskEventProducer {
  private static final Logger log = LoggerFactory.getLogger(TaskEventProducer.class);

  private final KafkaTemplate<String, TaskCreatedEvent> kafkaTemplate;
  private final boolean kafkaEnabled;

  TaskEventProducer(KafkaTemplate<String, TaskCreatedEvent> kafkaTemplate,
      @Value("${app.kafka.enabled:true}") boolean kafkaEnabled) {
    this.kafkaTemplate = kafkaTemplate;
    this.kafkaEnabled = kafkaEnabled;
  }

  /** Envía el evento al tópico task-created, salvo que Kafka esté desactivado. */
  public void publishTaskCreated(TaskCreatedEvent event) {
    // Sin broker disponible (p. ej. en Railway) no se intenta enviar: evita que la petición espere al timeout de Kafka
    if (!kafkaEnabled) {
      log.info("Kafka deshabilitado, no se publica el evento {}", event);
      return;
    }
    kafkaTemplate.send("task-created", event);
  }
}
