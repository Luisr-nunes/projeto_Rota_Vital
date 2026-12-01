package com.hemorede.captacao.apresentacao;

import com.hemorede.captacao.apresentacao.BolsaRegistradaResponse;
import com.hemorede.captacao.apresentacao.DoacaoRequest;
import com.hemorede.estoque.negocio.aplicacao.BolsaResumo;
import com.hemorede.captacao.negocio.aplicacao.DoacaoService;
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
        BolsaResumo bolsa = doacaoService.registrarDoacao(
                request.doadorId(),
                request.tipoSanguineo(),
                request.hemocomponente(),
                request.dataColeta(),
                request.validade()
        );

        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(bolsa.id())
                .toUri();

        return ResponseEntity.created(location).body(BolsaRegistradaResponse.de(bolsa));
    }
}
