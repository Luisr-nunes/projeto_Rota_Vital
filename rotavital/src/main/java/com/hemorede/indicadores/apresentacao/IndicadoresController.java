package com.hemorede.indicadores.apresentacao;

import com.hemorede.indicadores.negocio.aplicacao.IndicadoresResponse;
import com.hemorede.indicadores.negocio.aplicacao.PrevisaoDemandaResponse;
import com.hemorede.indicadores.negocio.aplicacao.RiscoDesabastecimentoResponse;
import com.hemorede.indicadores.negocio.aplicacao.TaxaDescarteResponse;
import com.hemorede.indicadores.negocio.aplicacao.IndicadoresService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping({"/api/indicadores", "/api/v1/indicadores"})
public class IndicadoresController {

    private final IndicadoresService indicadoresService;

    public IndicadoresController(IndicadoresService indicadoresService) {
        this.indicadoresService = indicadoresService;
    }

    @GetMapping
    public IndicadoresResponse consultar(
            @RequestParam(defaultValue = "5") int diasProximoVencimento) {
        return indicadoresService.calcular(diasProximoVencimento);
    }

    @GetMapping("/descarte")
    public TaxaDescarteResponse consultarTaxaDescarte(
            @RequestParam(defaultValue = "7") int dias) {
        return indicadoresService.calcularTaxaDescarte(dias);
    }

    @GetMapping("/previsao-demanda")
    public PrevisaoDemandaResponse consultarPrevisaoDemanda(
            @RequestParam(defaultValue = "7") int dias) {
        return indicadoresService.calcularPrevisaoDemanda(dias);
    }

    @GetMapping("/risco-desabastecimento")
    public RiscoDesabastecimentoResponse consultarRiscoDesabastecimento(
            @RequestParam(defaultValue = "3") int dias) {
        return indicadoresService.calcularRiscoDesabastecimento(dias);
    }
}
