package Maven.taskmaster_api_8.infra.in.web.dto;

/** Evento publicado en Kafka tras crear una tarea. */
public record TaskCreatedEvent(Long id, String title) {

}
