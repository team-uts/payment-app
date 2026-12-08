package dev.teamuts.payment.infra.event.adapter;

import dev.teamuts.payment.domain.event.model.OutboxEvent;
import dev.teamuts.payment.domain.event.port.infra.EventMessageProducePort;
import dev.teamuts.shared.data.AppObjectMapperConfig;
import dev.teamuts.shared.domain.annotation.InfraAdapter;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import tools.jackson.databind.ObjectMapper;

@InfraAdapter
@RequiredArgsConstructor
public class KafkaEventMessageProduceAdapter implements EventMessageProducePort {
  private final KafkaTemplate<String, String> kafkaTemplate;

  private static final ObjectMapper objectMapper = AppObjectMapperConfig.baseObjectMapper();

  @Override
  public void produce(OutboxEvent outboxEvent) {
    String eventJson = objectMapper.writeValueAsString(outboxEvent.getEventMessage());

    kafkaTemplate.send(outboxEvent.getEventType().getTopic(), eventJson).join();
  }
}
