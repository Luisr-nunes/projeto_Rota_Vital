package com.hemorede.estoque.negocio.dominio;

import com.hemorede.compartilhado.dominio.TipoSanguineo;
import com.hemorede.exception.EstoqueCompativelInsuficienteException;
import com.hemorede.exception.NenhumaBolsaCompativelException;
import com.hemorede.exception.TransicaoStatusInvalidaException;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;

/**
 * Raiz do agregado Estoque (Seção B): único ponto de entrada para mudar uma {@link Bolsa}.
 * Java puro, sem Spring nem JPA.
 * <p>
 * Invariantes protegidas aqui:
 * </p>
 * <ul>
 *   <li><b>I1</b> bolsa vencida nunca é reservada;</li>
 *   <li><b>I2</b> só bolsa compatível ABO/Rh atende o receptor ({@link TipoSanguineo#doaPara});</li>
 *   <li><b>I3</b> FEFO: entre as compatíveis, sai primeiro a que vence antes;</li>
 *   <li><b>I4</b> tudo ou nada: sem bolsas suficientes, nenhuma muda de status;</li>
 *   <li><b>I5</b> só bolsa DISPONIVEL pode ser reservada ({@link Bolsa#reservar()}).</li>
 * </ul>
 * <p>
 * O Hospital fica fora do agregado: o Estoque guarda só o identificador dele. O repositório
 * carrega o agregado com as bolsas da operação em curso, não com todas (um estoque pode ter
 * dezenas de milhares): {@link #dasBolsas} monta a visão das bolsas carregadas.
 * </p>
 */
public final class Estoque {

    private static final MatrizCompatibilidade MATRIZ = new MatrizCompatibilidade();

    private final Long id;
    private final Long hospitalId;
    private final Integer capacidadeMaxima;
    private final List<Bolsa> bolsas;

    private Estoque(Long id, Long hospitalId, Integer capacidadeMaxima, Collection<Bolsa> bolsas) {
        this.id = id;
        this.hospitalId = hospitalId;
        this.capacidadeMaxima = capacidadeMaxima;
        this.bolsas = new ArrayList<>(bolsas);
    }

    /** Estoque novo (ainda sem identidade), de um hospital. */
    public static Estoque novo(Long hospitalId, int capacidadeMaxima) {
        if (hospitalId == null) {
            throw new IllegalArgumentException("O hospital do estoque é obrigatório");
        }
        if (capacidadeMaxima <= 0) {
            throw new IllegalArgumentException("A capacidade máxima deve ser maior que zero: " + capacidadeMaxima);
        }
        return new Estoque(null, hospitalId, capacidadeMaxima, List.of());
    }

    /** Reconstitui um estoque que já existe (uso do repositório). */
    public static Estoque reconstituir(Long id, Long hospitalId, Integer capacidadeMaxima, Collection<Bolsa> bolsas) {
        return new Estoque(id, hospitalId, capacidadeMaxima, bolsas);
    }

    /**
     * Visão do estoque geral sobre as bolsas informadas, sem hospital nem capacidade. É assim que
     * os casos de uso operam sobre as bolsas já carregadas do banco.
     */
    public static Estoque dasBolsas(Collection<Bolsa> bolsas) {
        return new Estoque(null, null, null, bolsas);
    }

    // ---------------------------------------------------------------- comportamento

    /**
     * Entrada de uma bolsa coletada. Confere as datas (RN-03) e cria a bolsa DISPONIVEL; o doador
     * entra só pelo identificador.
     */
    public Bolsa registrar(BolsaColetada coleta, LocalDate hoje) {
        coleta.validarDatas(hoje);
        Bolsa bolsa = Bolsa.builder()
                .tipoSanguineo(coleta.tipoSanguineo())
                .hemoComponente(coleta.hemoComponente())
                .dataColeta(coleta.dataColeta())
                .dataValidade(coleta.validade())
                .status(StatusBolsa.DISPONIVEL)
                .doadorId(coleta.doadorId())
                .estoqueId(id)
                .build();
        bolsas.add(bolsa);
        return bolsa;
    }

    /**
     * Reserva as bolsas do pedido: compatíveis, não vencidas, na ordem FEFO (I1 a I5). A seleção
     * usa {@link IndiceEstoque} (hash por tipo) e {@link FilaFEFO} (min-heap por validade).
     * <p>
     * Em caso de empate na validade, vale o tipo idêntico ao do receptor (preserva o O-) e depois a
     * coleta mais antiga ({@link RegraFEFO#comparar}).
     * </p>
     *
     * @return as bolsas reservadas, na ordem de saída
     * @throws NenhumaBolsaCompativelException           sem nenhuma bolsa elegível
     * @throws EstoqueCompativelInsuficienteException    com menos bolsas elegíveis do que o pedido (I4)
     */
    public List<Bolsa> reservar(PedidoDeReserva pedido, LocalDate hoje) {
        int quantidade = pedido.quantidade().valor();
        TipoSanguineo receptor = pedido.tipoDoReceptor();

        List<Bolsa> candidatas = bolsas.stream()
                .filter(Bolsa::estaDisponivel)                                          // I5
                .filter(b -> b.getHemoComponente() == pedido.componente())
                .filter(b -> !b.vencidaEm(hoje))                                        // I1
                .filter(b -> b.getTipoSanguineo().doaPara(receptor))                    // I2
                .toList();

        if (candidatas.isEmpty()) {
            throw new NenhumaBolsaCompativelException("Nenhuma bolsa compatível disponível");
        }
        if (candidatas.size() < quantidade) {                                           // I4
            throw new EstoqueCompativelInsuficienteException(quantidade, candidatas.size());
        }

        IndiceEstoque indice = new IndiceEstoque();
        candidatas.forEach(indice::adicionarBolsa);
        List<TipoSanguineo> tiposCompativeis = MATRIZ.matching(receptor);

        List<Bolsa> selecionadas = new ArrayList<>();
        for (int i = 0; i < quantidade; i++) {                                          // I3
            Bolsa proxima = proximaPorFefo(indice, tiposCompativeis, receptor);
            if (proxima == null) {
                throw new EstoqueCompativelInsuficienteException(quantidade, selecionadas.size());
            }
            selecionadas.add(proxima);
        }

        Set<Bolsa> saiu = Collections.newSetFromMap(new IdentityHashMap<>());
        saiu.addAll(selecionadas);
        List<LocalDate> ficaram = candidatas.stream()
                .filter(b -> !saiu.contains(b))
                .map(Bolsa::getDataValidade)
                .toList();
        if (!RegraFEFO.respeitaFEFO(selecionadas.stream().map(Bolsa::getDataValidade).toList(), ficaram)) {
            throw new IllegalStateException("Seleção de bolsas violaria o FEFO; reserva abortada");
        }

        // Só aqui alguma bolsa muda de status: até este ponto, qualquer falha deixa tudo como estava (I4).
        selecionadas.forEach(Bolsa::reservar);
        return List.copyOf(selecionadas);
    }

    /** Descarta as bolsas DISPONIVEL vencidas em {@code hoje} (RN-03) e devolve as descartadas. */
    public List<Bolsa> expurgarVencidas(LocalDate hoje) {
        List<Bolsa> descartadas = bolsas.stream()
                .filter(Bolsa::estaDisponivel)
                .filter(b -> b.vencidaEm(hoje))
                .toList();
        descartadas.forEach(Bolsa::descartar);
        return descartadas;
    }

    /** Saída para a rota: das bolsas pedidas, as RESERVADA passam a EM_TRANSITO; as demais ficam como estão. */
    public List<Bolsa> despachar(Collection<Long> idsDasBolsas) {
        List<Bolsa> despachadas = doIds(idsDasBolsas).stream()
                .filter(b -> b.getStatus() == StatusBolsa.RESERVADA)
                .toList();
        despachadas.forEach(Bolsa::despachar);
        return despachadas;
    }

    /**
     * Entrega confirmada: as bolsas pedidas passam a UTILIZADA. Tudo ou nada: se alguma não estiver
     * RESERVADA ou EM_TRANSITO, nenhuma muda.
     */
    public List<Bolsa> confirmarEntrega(Collection<Long> idsDasBolsas) {
        List<Bolsa> entregues = doIds(idsDasBolsas);
        for (Bolsa bolsa : entregues) {
            if (!bolsa.podeSerEntregue()) {
                throw new TransicaoStatusInvalidaException("Bolsa " + bolsa.getId() + " está "
                        + bolsa.getStatus() + " e não pode ser entregue");
            }
        }
        entregues.forEach(Bolsa::utilizar);
        return entregues;
    }

    /**
     * Correção do tipo sanguíneo confirmada pelo hemocentro: as bolsas DISPONIVEL do doador passam ao
     * novo tipo; UTILIZADA e DESCARTADA ficam como estão (histórico). Recusa sem mudar nada se o doador
     * tiver bolsa RESERVADA ou EM_TRANSITO, para não alterar uma alocação ou entrega em andamento.
     */
    public List<Bolsa> corrigirTipoDoDoador(Long doadorId, TipoSanguineo novoTipo) {
        List<Bolsa> doDoador = bolsas.stream().filter(b -> doadorId != null && doadorId.equals(b.getDoadorId())).toList();
        boolean emUso = doDoador.stream().anyMatch(b ->
                b.getStatus() == StatusBolsa.RESERVADA || b.getStatus() == StatusBolsa.EM_TRANSITO);
        if (emUso) {
            throw new TransicaoStatusInvalidaException("O doador " + doadorId
                    + " tem bolsa reservada ou em trânsito; conclua ou cancele a requisição antes de corrigir o tipo.");
        }
        List<Bolsa> corrigidas = doDoador.stream().filter(Bolsa::estaDisponivel).toList();
        corrigidas.forEach(b -> b.corrigirTipo(novoTipo));
        return corrigidas;
    }

    private List<Bolsa> doIds(Collection<Long> ids) {
        Set<Long> procurados = ids == null ? Set.of() : Set.copyOf(ids);
        return bolsas.stream().filter(b -> b.getId() != null && procurados.contains(b.getId())).toList();
    }

    private static Bolsa proximaPorFefo(IndiceEstoque indice, List<TipoSanguineo> tiposCompativeis,
                                        TipoSanguineo tipoDoReceptor) {
        TipoSanguineo tipoSelecionado = null;
        Bolsa bolsaSelecionada = null;

        for (TipoSanguineo tipoDoador : tiposCompativeis) {
            Bolsa candidata = indice.consultarEstoque(tipoDoador).peek();
            if (candidata != null && (bolsaSelecionada == null || RegraFEFO.comparar(
                    candidata.getDataValidade(), candidata.getTipoSanguineo(), candidata.getDataColeta(),
                    bolsaSelecionada.getDataValidade(), bolsaSelecionada.getTipoSanguineo(),
                    bolsaSelecionada.getDataColeta(), tipoDoReceptor) < 0)) {
                tipoSelecionado = tipoDoador;
                bolsaSelecionada = candidata;
            }
        }
        return tipoSelecionado == null ? null : indice.alocarBolsa(tipoSelecionado);
    }

    // ---------------------------------------------------------------- consulta

    public Long getId() {
        return id;
    }

    public Long getHospitalId() {
        return hospitalId;
    }

    public Integer getCapacidadeMaxima() {
        return capacidadeMaxima;
    }

    /** Bolsas carregadas neste agregado (visão somente leitura). */
    public List<Bolsa> getBolsas() {
        return Collections.unmodifiableList(bolsas);
    }
}
