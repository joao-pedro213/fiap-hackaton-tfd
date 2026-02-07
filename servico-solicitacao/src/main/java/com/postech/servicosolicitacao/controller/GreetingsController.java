package com.postech.servicosolicitacao.controller;

import com.postech.servicosolicitacao.service.SecurityService;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@AllArgsConstructor
public class GreetingsController {
    private final SecurityService securityService;

    @PreAuthorize("@securityService.isCidadao()")
    @GetMapping("/greet/cidadao")
    public ResponseEntity<String> greetCidadao() {
        return ResponseEntity.ok("Hello Cidadão!");
    }

    @PreAuthorize("@securityService.isOperador()")
    @GetMapping("/greet/operador")
    public ResponseEntity<String> greetOperador() {
        return ResponseEntity.ok("Hello Operador!");
    }
}
