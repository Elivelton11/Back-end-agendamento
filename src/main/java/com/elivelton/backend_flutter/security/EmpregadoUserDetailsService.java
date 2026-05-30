package com.elivelton.backend_flutter.security;

import com.elivelton.backend_flutter.Repository.EmpregadoRepository;
import com.elivelton.backend_flutter.model.Empregado;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Collections;

/**
 * Carrega o empregado pelo email para o Spring Security (login e filtro JWT).
 */
@Service
public class EmpregadoUserDetailsService implements UserDetailsService {

    private final EmpregadoRepository empregadoRepository;

    public EmpregadoUserDetailsService(EmpregadoRepository empregadoRepository) {
        this.empregadoRepository = empregadoRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        Empregado empregado = empregadoRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Usuário não encontrado: " + email));
        String role = Boolean.TRUE.equals(empregado.getAdmin()) ? "ROLE_ADMIN" : "ROLE_USER";
        return User.builder()
                .username(empregado.getEmail())
                .password(empregado.getSenhaHash())
                .authorities(Collections.singletonList(new SimpleGrantedAuthority(role)))
                .build();
    }
}
