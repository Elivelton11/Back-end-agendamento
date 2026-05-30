package com.elivelton.backend_flutter.service;

import com.elivelton.backend_flutter.Repository.EmpregadoRepository;
import com.elivelton.backend_flutter.model.Agendamento;
import com.elivelton.backend_flutter.model.Empregado;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * Envia e-mails quando {@code spring.mail.host} estiver configurado; caso contrário apenas registra em log.
 */
@Service
public class NotificacaoEmailService {

    private static final Logger log = LoggerFactory.getLogger(NotificacaoEmailService.class);

    private final ObjectProvider<JavaMailSender> mailSender;
    private final EmpregadoRepository empregadoRepository;

    @Value("${spring.mail.host:}")
    private String mailHost;

    @Value("${app.mail.from:noreply@localhost}")
    private String mailFrom;

    public NotificacaoEmailService(ObjectProvider<JavaMailSender> mailSender,
                                   EmpregadoRepository empregadoRepository) {
        this.mailSender = mailSender;
        this.empregadoRepository = empregadoRepository;
    }

    public void onNovaReserva(Empregado quemReservou, Agendamento ag) {
        String body = String.format(
                "Olá %s,\n\nSua reserva foi confirmada.\nData: %s\nAndar: %s\nAssento: %s\n\n",
                quemReservou.getNomeCompleto(),
                ag.getDataAgendamento(),
                ag.getAndarAssento(),
                ag.getAssentoAssento());
        enviar(quemReservou.getEmail(), "Nova reserva confirmada", body);
    }

    public void onReservaExcluida(String emailUsuario, Agendamento ag) {
        Optional<Empregado> opt = empregadoRepository.findByEmailIgnoreCase(emailUsuario);
        if (opt.isEmpty() || !Boolean.TRUE.equals(opt.get().getNotificarEmailReservaExcluida())) {
            return;
        }
        Empregado e = opt.get();
        String body = String.format(
                "Olá %s,\n\nSua reserva foi excluída.\nData: %s\nAndar: %s\nAssento: %s\n\n",
                e.getNomeCompleto(),
                ag.getDataAgendamento(),
                ag.getAndarAssento(),
                ag.getAssentoAssento());
        enviar(e.getEmail(), "Reserva excluída", body);
    }

    public void enviarLembreteDiaAnterior(Empregado e, Agendamento ag) {
        if (e == null || !Boolean.TRUE.equals(e.getNotificarEmailLembreteDiaAnterior())) {
            return;
        }
        String body = String.format(
                "Olá %s,\n\nLembrete: amanhã (%s) você tem reserva de presença.\nAndar: %s\nAssento: %s\n\n",
                e.getNomeCompleto(),
                ag.getDataAgendamento(),
                ag.getAndarAssento(),
                ag.getAssentoAssento());
        enviar(e.getEmail(), "Lembrete: reserva amanhã", body);
    }

    private void enviar(String para, String assunto, String texto) {
        if (mailHost == null || mailHost.isBlank()) {
            log.debug("E-mail não enviado (spring.mail.host vazio). Para: {} Assunto: {}", para, assunto);
            return;
        }
        JavaMailSender sender = mailSender.getIfAvailable();
        if (sender == null) {
            log.warn("JavaMailSender indisponível; não foi possível enviar para {}", para);
            return;
        }
        try {
            SimpleMailMessage msg = new SimpleMailMessage();
            msg.setFrom(mailFrom);
            msg.setTo(para);
            msg.setSubject(assunto);
            msg.setText(texto);
            sender.send(msg);
        } catch (Exception ex) {
            log.error("Falha ao enviar e-mail para {}: {}", para, ex.getMessage());
        }
    }
}
