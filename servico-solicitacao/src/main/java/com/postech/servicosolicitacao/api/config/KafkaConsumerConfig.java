package com.postech.servicosolicitacao.api.config;

import com.postech.servicosolicitacao.dto.AlteracaoStatusSolicitacaoEvent;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.annotation.EnableKafka;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.core.ConsumerFactory;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
import org.springframework.kafka.support.serializer.JacksonJsonDeserializer;

import java.util.Map;

import static org.apache.kafka.clients.consumer.ConsumerConfig.AUTO_OFFSET_RESET_CONFIG;
import static org.apache.kafka.clients.consumer.ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG;
import static org.apache.kafka.clients.consumer.ConsumerConfig.GROUP_ID_CONFIG;

@Configuration
@EnableKafka
public class KafkaConsumerConfig {
    @Bean
    public ConsumerFactory<String, AlteracaoStatusSolicitacaoEvent> consumerFactory(
            @Value("${spring.kafka.bootstrap-servers}") String bootstrapServers,
            @Value("${spring.kafka.consumer.group-id}") String groupId,
            @Value("${spring.kafka.consumer.auto-offset-reset}") String autoOffsetReset) {
        Map<String, Object> props = Map.of(
                BOOTSTRAP_SERVERS_CONFIG, bootstrapServers,
                GROUP_ID_CONFIG, groupId,
                AUTO_OFFSET_RESET_CONFIG, autoOffsetReset);
        JacksonJsonDeserializer<AlteracaoStatusSolicitacaoEvent> valueDeserializer =
                new JacksonJsonDeserializer<>(AlteracaoStatusSolicitacaoEvent.class)
                        .trustedPackages("com.postech.servicosolicitacao.dto");
        return new DefaultKafkaConsumerFactory<>(props, new StringDeserializer(), valueDeserializer);
    }

    @Bean
    public ConcurrentKafkaListenerContainerFactory<String, AlteracaoStatusSolicitacaoEvent> kafkaListenerContainerFactory(
            ConsumerFactory<String, AlteracaoStatusSolicitacaoEvent> consumerFactory) {
        ConcurrentKafkaListenerContainerFactory factory =
                new ConcurrentKafkaListenerContainerFactory<String, AlteracaoStatusSolicitacaoEvent>();
        factory.setConsumerFactory(consumerFactory);
        return factory;
    }
}
