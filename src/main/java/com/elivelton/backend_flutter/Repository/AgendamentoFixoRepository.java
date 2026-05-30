package com.elivelton.backend_flutter.Repository;

import com.elivelton.backend_flutter.model.AgendamentoFixo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface AgendamentoFixoRepository extends JpaRepository<AgendamentoFixo, Long> {

    @Query("SELECT f FROM AgendamentoFixo f JOIN FETCH f.empregado ORDER BY f.diaSemana, f.andar, f.assento")
    List<AgendamentoFixo> findAllWithEmpregado();

    boolean existsByDiaSemanaAndAndarAndAssento(Integer diaSemana, String andar, String assento);

    boolean existsByEmpregado_IdAndDiaSemana(Long empregadoId, Integer diaSemana);
}
