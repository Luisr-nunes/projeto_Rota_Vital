package com.hemorede.controller;

import com.hemorede.dto.BolsaRegistradaResponse;
import com.hemorede.dto.DoacaoRequest;
import com.hemorede.estoque.negocio.dominio.Bolsa;
import com.hemorede.service.DoacaoService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

@RestController
@RequestMapping("/api/doacoes")
public class DoacaoController {

    private final DoacaoService doacaoService;

    public DoacaoController(DoacaoService doacaoService) {
        this.doacaoService = doacaoService;
    }

    @PostMapping
    public ResponseEntity<BolsaRegistradaResponse> registrar(@Valid @RequestBody DoacaoRequest request) {
        Bolsa bolsa = doacaoService.registrarDoacao(
                request.doadorId(),
                request.tipoSanguineo(),
                request.hemocomponente(),
                request.dataColeta(),
                request.validade()
        );

        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(bolsa.getId())
                .toUri();

        return ResponseEntity.created(location).body(BolsaRegistradaResponse.de(bolsa));
    }
}
