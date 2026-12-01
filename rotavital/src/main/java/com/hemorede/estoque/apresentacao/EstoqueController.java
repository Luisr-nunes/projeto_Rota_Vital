package com.hemorede.estoque.apresentacao;

import com.hemorede.compartilhado.dominio.HemoComponente;
import com.hemorede.compartilhado.dominio.TipoSanguineo;
import com.hemorede.estoque.negocio.aplicacao.ConsultarEstoque;
import com.hemorede.estoque.negocio.dominio.Bolsa;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping({"/api/v1/estoques", "/api/estoques"})
public class EstoqueController {

    private final ConsultarEstoque consultarEstoque;

    public EstoqueController(ConsultarEstoque consultarEstoque) {
        this.consultarEstoque = consultarEstoque;
    }

    @GetMapping
    public List<EstoqueResponse> listar() {
        return consultarEstoque.listarEstoques().stream()
                .map(EstoqueResponse::de)
                .toList();
    }

    @GetMapping("/{id}/alerta")
    public Map<String, Boolean> verificarAlerta(@PathVariable Long id,
                                                  @RequestParam TipoSanguineo tipoSanguineo,
                                                  @RequestParam HemoComponente hemoComponente) {
        boolean abaixoDoMinimo = consultarEstoque.estoqueAbaixoDoMinimo(id, tipoSanguineo, hemoComponente);
        return Map.of("abaixoDoMinimo", abaixoDoMinimo);
    }

    /**
     * HU02 - Consultar estoque.
     * <p>
     * Lista as bolsas {@code DISPONIVEL} e não vencidas do tipo sanguíneo e
     * hemocomponente informados, ordenadas da validade mais próxima para a
     * mais distante ({@link ConsultarEstoque#consultarBolsasDisponiveis},
     * que combina {@code IndiceEstoque} + {@code FilaFEFO}).
     * </p>
     * <p>
     * Cenário 2 da HU02: quando não há bolsas para o filtro, retorna 200
     * com lista vazia e {@code mensagem: "nenhuma bolsa encontrada"}.
     * Um {@code tipo} ou {@code componente} inválido (fora do enum) resulta
     * em 400, tratado pelo {@code GlobalExceptionHandler}.
     * </p>
     * <p>
     * Caminho canônico: {@code GET /api/v1/estoques/bolsas} (PI2-182). O
     * caminho antigo {@code /api/estoques/bolsas} segue respondendo como alias.
     * O parâmetro opcional {@code venceEmDias} mantém só as bolsas que vencem
     * em até N dias (inclusive, contando hoje); negativo ou não numérico
     * resulta em 400.
     * </p>
     */
    @GetMapping("/bolsas")
    public ResponseEntity<ConsultaEstoqueResponse> consultarBolsas(@RequestParam TipoSanguineo tipo,
                                                                     @RequestParam HemoComponente componente,
                                                                     @RequestParam(required = false) Integer venceEmDias) {
        List<Bolsa> bolsas = consultarEstoque.consultarBolsasDisponiveis(tipo, componente, venceEmDias);
        List<BolsaDisponivelResponse> itens = bolsas.stream()
                .map(BolsaDisponivelResponse::fromEntidade)
                .toList();
        return ResponseEntity.ok(ConsultaEstoqueResponse.de(itens));
    }
}
