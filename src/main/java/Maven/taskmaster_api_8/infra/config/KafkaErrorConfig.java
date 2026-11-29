package Maven.taskmaster_api_8.infra.config;

import java.util.Map;

import org.apache.kafka.common.serialization.ByteArraySerializer;
import org.springframework.boot.kafka.autoconfigure.DefaultKafkaProducerFactoryCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaOperations;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.kafka.support.serializer.DelegatingByTypeSerializer;
import org.springframework.kafka.support.serializer.JacksonJsonSerializer;
import org.springframework.util.backoff.FixedBackOff;

import Maven.taskmaster_api_8.infra.in.web.dto.TaskCreatedEvent;

/** Define los reintentos del consumidor y la derivación de mensajes fallidos al tópico DLT. */
@Configuration
public class KafkaErrorConfig {
  /** Reintenta tres veces, con un segundo de espera, antes de derivar el mensaje. */
  @Bean
  public DefaultErrorHandler errorHandler(KafkaOperations<String, Object> KafkaOperations) {
    DeadLetterPublishingRecoverer recoverer = new DeadLetterPublishingRecoverer(KafkaOperations);
    return new DefaultErrorHandler(recoverer, new FixedBackOff(1000L, 3));
  }

  // Un mensaje que no se pudo deserializar se envía al DLT con sus bytes originales; los eventos, como JSON
  /** Selecciona el serializador según el tipo de valor publicado. */
  @Bean
  public DefaultKafkaProducerFactoryCustomizer valueSerializerCustomizer() {
    return this::configureValueSerializer;
  }

  @SuppressWarnings("unchecked")
  private void configureValueSerializer(DefaultKafkaProducerFactory<?, ?> producerFactory) {
    ((DefaultKafkaProducerFactory<Object, Object>) producerFactory)
        .setValueSerializer(new DelegatingByTypeSerializer(Map.of(
            byte[].class, new ByteArraySerializer(),
            TaskCreatedEvent.class, new JacksonJsonSerializer<TaskCreatedEvent>())));
  }
}
