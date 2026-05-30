package com.elivelton.backend_flutter.Repository;

import com.elivelton.backend_flutter.model.Empregado;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface EmpregadoRepository extends JpaRepository<Empregado, Long> {

    Optional<Empregado> findByEmail(String email);

    Optional<Empregado> findByEmailIgnoreCase(String email);

    boolean existsByEmail(String email);

    boolean existsByEmailIgnoreCase(String email);
}
