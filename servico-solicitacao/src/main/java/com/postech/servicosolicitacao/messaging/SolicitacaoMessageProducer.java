package com.postech.servicosolicitacao.messaging;

import com.postech.servicosolicitacao.dto.AlteracaoStatusSolicitacaoEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class SolicitacaoMessageProducer {
    private final KafkaTemplate<String, AlteracaoStatusSolicitacaoEvent> kafkaTemplate;
    private final String topicName;

    public SolicitacaoMessageProducer(
            KafkaTemplate<String, AlteracaoStatusSolicitacaoEvent> kafkaTemplate,
            @Value("${kafka.topic.solicitacao}") String topicName) {
        this.kafkaTemplate = kafkaTemplate;
        this.topicName = topicName;
    }

    public void sendMessage(AlteracaoStatusSolicitacaoEvent event) {
        this.kafkaTemplate.send(topicName, event.idSolicitacao().toString(), event)
                .whenComplete((result, error) -> {
                    if (error != null) {
                        log.error(
                                "Falha ao enviar mensagem da solicitação com id: {}. Erro: {}",
                                event.idSolicitacao(),
                                error.getMessage());
                    } else {
                        log.info(
                                "Mensagem da solicitação enviada com sucesso. id: {}, partição: {}, offset: {}",
                                event.idSolicitacao(),
                                result.getRecordMetadata().partition(),
                                result.getRecordMetadata().offset());
                    }
                });
    }
}
