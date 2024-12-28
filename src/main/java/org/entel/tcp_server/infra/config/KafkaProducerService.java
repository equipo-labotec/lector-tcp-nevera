package org.entel.tcp_server.infra.config;

import lombok.AllArgsConstructor;
import org.entel.tcp_server.domain.model.Position;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class KafkaProducerService {

    private static final Logger log = LoggerFactory.getLogger(KafkaProducerService.class);
    private final KafkaTemplate<String, Position> kafkaTemplate;

    public void sendPosition(String topic ,Position position) {
        kafkaTemplate.send(topic, position);
        log.info("Mensaje enviado al tópico: {} con contenido: {}", topic, position);
    }
}
