package com.elivelton.backend_flutter.service;

import com.elivelton.backend_flutter.Repository.EmpregadoRepository;
import com.elivelton.backend_flutter.dto.NotificacaoPreferenciasDto;
import com.elivelton.backend_flutter.model.Empregado;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EmpregadoNotificacaoPreferenciasService {

    private final EmpregadoRepository empregadoRepository;

    public EmpregadoNotificacaoPreferenciasService(EmpregadoRepository empregadoRepository) {
        this.empregadoRepository = empregadoRepository;
    }

    @Transactional(readOnly = true)
    public NotificacaoPreferenciasDto obterPorEmailUsuario(String emailUsuario) {
        Empregado e = empregadoRepository.findByEmailIgnoreCase(emailUsuario)
                .orElseThrow(() -> new IllegalStateException("Usuário não encontrado"));
        return toDto(e);
    }

    @Transactional
    public NotificacaoPreferenciasDto atualizar(String emailUsuario, NotificacaoPreferenciasDto dto) {
        Empregado e = empregadoRepository.findByEmailIgnoreCase(emailUsuario)
                .orElseThrow(() -> new IllegalStateException("Usuário não encontrado"));
        if (dto.getNotificarEmailNovaReserva() != null) {
            e.setNotificarEmailNovaReserva(dto.getNotificarEmailNovaReserva());
        }
        if (dto.getNotificarEmailReservaExcluida() != null) {
            e.setNotificarEmailReservaExcluida(dto.getNotificarEmailReservaExcluida());
        }
        if (dto.getNotificarEmailLembreteDiaAnterior() != null) {
            e.setNotificarEmailLembreteDiaAnterior(dto.getNotificarEmailLembreteDiaAnterior());
        }
        empregadoRepository.save(e);
        return toDto(e);
    }

    private static NotificacaoPreferenciasDto toDto(Empregado e) {
        return NotificacaoPreferenciasDto.builder()
                .notificarEmailNovaReserva(Boolean.TRUE.equals(e.getNotificarEmailNovaReserva()))
                .notificarEmailReservaExcluida(Boolean.TRUE.equals(e.getNotificarEmailReservaExcluida()))
                .notificarEmailLembreteDiaAnterior(Boolean.TRUE.equals(e.getNotificarEmailLembreteDiaAnterior()))
                .build();
    }
}
