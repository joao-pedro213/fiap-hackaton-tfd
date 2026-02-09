package com.postech.servicosolicitacao.messaging;

import com.postech.servicosolicitacao.client.EmailClient;
import com.postech.servicosolicitacao.dto.AlteracaoStatusSolicitacaoEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.BackOff;
import org.springframework.kafka.annotation.DltHandler;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.annotation.RetryableTopic;
import org.springframework.kafka.retrytopic.DltStrategy;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class SolicitacaoMessageConsumer {
    private final EmailClient emailClient;

    @RetryableTopic(
            attempts = "4",
            backOff = @BackOff(delay = 1000, multiplier = 2.0, maxDelay = 10000),
            dltStrategy = DltStrategy.FAIL_ON_ERROR,
            autoCreateTopics = "true")
    @KafkaListener(topics = "${kafka.topic.solicitacao}", groupId = "solicitacao-group")
    public void onMessage(AlteracaoStatusSolicitacaoEvent event) {
        log.info("Mensagem recebida para solicitação: {}, status: {}", event.idSolicitacao(), event.status());
        this.emailClient.sendNotification(event);
        log.info("Email enviado para: {}", event.emailPaciente());
    }

    @DltHandler
    public void handleDlt(
            AlteracaoStatusSolicitacaoEvent event,
            @Header(KafkaHeaders.RECEIVED_TOPIC) String topic) {
        log.error(
                "Mensagem enviada ao DLT. Tópico: {}, solicitação: {}, paciente: {}",
                topic,
                event.idSolicitacao(),
                event.emailPaciente());
    }
}
