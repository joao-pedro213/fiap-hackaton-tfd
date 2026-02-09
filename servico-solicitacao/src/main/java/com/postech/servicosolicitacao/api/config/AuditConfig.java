package com.postech.servicosolicitacao.api.config;

import com.postech.servicosolicitacao.service.SecurityService;
import lombok.AllArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.AuditorAware;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

import java.util.Optional;

@Configuration
@EnableJpaAuditing
@AllArgsConstructor
public class AuditConfig {
    private final SecurityService securityService;

    @Bean
    public AuditorAware<String> auditorAware() {
        return () -> Optional.ofNullable(this.securityService.getTokenSub());
    }
}
