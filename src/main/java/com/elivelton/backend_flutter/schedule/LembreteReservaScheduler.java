package com.elivelton.backend_flutter.schedule;

import com.elivelton.backend_flutter.Repository.AgendamentoRepository;
import com.elivelton.backend_flutter.Repository.EmpregadoRepository;
import com.elivelton.backend_flutter.model.Agendamento;
import com.elivelton.backend_flutter.service.NotificacaoEmailService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

/**
 * Dispara lembretes no dia anterior à data da reserva (uma vez por dia, ~8h).
 */
@Component
public class LembreteReservaScheduler {

    private final AgendamentoRepository agendamentoRepository;
    private final EmpregadoRepository empregadoRepository;
    private final NotificacaoEmailService notificacaoEmailService;

    public LembreteReservaScheduler(AgendamentoRepository agendamentoRepository,
                                    EmpregadoRepository empregadoRepository,
                                    NotificacaoEmailService notificacaoEmailService) {
        this.agendamentoRepository = agendamentoRepository;
        this.empregadoRepository = empregadoRepository;
        this.notificacaoEmailService = notificacaoEmailService;
    }

    @Scheduled(cron = "${app.schedule.lembrete-reserva:0 0 8 * * *}")
    public void enviarLembretes() {
        LocalDate amanha = LocalDate.now().plusDays(1);
        
        // Processar em chunks de 100 para otimizar memória
        int pageSize = 100;
        int pageNumber = 0;
        Page<Agendamento> pagina;
        
        do {
            Pageable pageable = PageRequest.of(pageNumber++, pageSize);
            pagina = agendamentoRepository.findByDataAgendamento(amanha, pageable);
            
            for (Agendamento ag : pagina) {
                empregadoRepository.findByEmailIgnoreCase(ag.getUsuarioEmail())
                        .ifPresent(emp -> notificacaoEmailService.enviarLembreteDiaAnterior(emp, ag));
            }
        } while (pagina.hasNext());
    }
}
