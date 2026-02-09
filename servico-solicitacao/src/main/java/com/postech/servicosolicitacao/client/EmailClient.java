package com.postech.servicosolicitacao.client;

import com.postech.servicosolicitacao.dto.AlteracaoStatusSolicitacaoEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailClient {
    private final JavaMailSender mailSender;

    public void sendNotification(AlteracaoStatusSolicitacaoEvent event) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom("noreply@tfd.gov.br");
        message.setTo(event.emailPaciente());
        message.setSubject("TFD - Atualização da solicitação %s".formatted(event.idSolicitacao()));
        message.setText("""
                Olá, %s!
                
                Sua solicitação de TFD (%s) teve o status atualizado para: %s.
                %s
                Atenciosamente,
                Sistema TFD""".formatted(
                event.nomePaciente(),
                event.idSolicitacao(),
                event.status(),
                event.observacao() != null ? "\nObservação: %s\n".formatted(event.observacao()) : ""));
        this.mailSender.send(message);
    }
}
