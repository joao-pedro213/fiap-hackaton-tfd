package com.postech.servicosolicitacao.api.config;

import com.postech.servicosolicitacao.dto.AlteracaoStatusSolicitacaoEvent;
import org.apache.kafka.common.serialization.StringSerializer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.core.ProducerFactory;
import org.springframework.kafka.support.serializer.JacksonJsonSerializer;

import java.util.Map;

import static org.apache.kafka.clients.producer.ProducerConfig.BOOTSTRAP_SERVERS_CONFIG;

@Configuration
public class KafkaProducerConfig {
    @Bean
    public ProducerFactory<String, AlteracaoStatusSolicitacaoEvent> producerFactory(
            @Value("${spring.kafka.bootstrap-servers}") String bootstrapServers) {
        Map<String, Object> props = Map.of(BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        return new DefaultKafkaProducerFactory<>(props, new StringSerializer(), new JacksonJsonSerializer<>());
    }

    @Bean
    public KafkaTemplate<String, AlteracaoStatusSolicitacaoEvent> kafkaTemplate(
            ProducerFactory<String, AlteracaoStatusSolicitacaoEvent> producerFactory) {
        return new KafkaTemplate<>(producerFactory);
    }
}
