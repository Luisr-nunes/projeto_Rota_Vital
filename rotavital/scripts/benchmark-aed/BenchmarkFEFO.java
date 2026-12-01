import com.hemorede.estoque.negocio.dominio.FilaFEFO;
import com.hemorede.algoritmos.ListaFEFO;
import com.hemorede.estoque.negocio.dominio.Bolsa;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Random;

/**
 * Y4: medição empírica de ListaFEFO (lista encadeada ordenada) vs FilaFEFO (min-heap).
 * Fica fora de src/main/java (como o BenchmarkAED), então não entra no mvn package nem no CI.
 * Uma execução = uma JVM; imprime linhas "TEMPO;..." e "MEM;..." que o consolidar.py junta (3 JVMs).
 */
public class BenchmarkFEFO {

    static volatile long sink;

    static final String LISTA = "ListaFEFO (lista encadeada)";
    static final String HEAP = "FilaFEFO (min-heap)";
    static final int[] NS = {1_000, 2_000, 5_000, 10_000, 20_000, 50_000, 100_000};
    static final LocalDate BASE = LocalDate.of(2026, 1, 1);

    interface Caso {
        Object preparar();

        long executar(Object estado);
    }

    enum Ordem { ALEATORIA, CRESCENTE, DECRESCENTE }

    static final Comparator<Bolsa> FEFO = Comparator
            .comparing(Bolsa::getDataValidade)
            .thenComparing(Bolsa::getDataColeta)
            .thenComparing(Bolsa::getId);

    static Bolsa[] gerar(int n, Ordem ordem) {
        Random rnd = new Random(42);
        List<Bolsa> l = new ArrayList<>(n);
        for (int i = 0; i < n; i++) {
            LocalDate validade = BASE.plusDays(1 + rnd.nextInt(5 * 365));
            l.add(Bolsa.builder().id((long) i).dataValidade(validade)
                    .dataColeta(validade.minusDays(35 + rnd.nextInt(10))).build());
        }
        if (ordem != Ordem.ALEATORIA) {
            l.sort(FEFO);
            if (ordem == Ordem.DECRESCENTE) {
                Collections.reverse(l);
            }
        }
        return l.toArray(new Bolsa[0]);
    }

    // ---------- casos ----------

    static Caso inserirLista(Bolsa[] d) {
        return new Caso() {
            public Object preparar() { return new ListaFEFO(); }

            public long executar(Object s) {
                ListaFEFO f = (ListaFEFO) s;
                for (Bolsa b : d) f.inserir(b);
                return f.tamanho();
            }
        };
    }

    static Caso inserirHeap(Bolsa[] d) {
        return new Caso() {
            public Object preparar() { return new FilaFEFO(); }

            public long executar(Object s) {
                FilaFEFO f = (FilaFEFO) s;
                for (Bolsa b : d) f.inserir(b);
                return f.tamanho();
            }
        };
    }

    static Caso alocarLista(Bolsa[] d) {
        return new Caso() {
            public Object preparar() {
                ListaFEFO f = new ListaFEFO();
                for (Bolsa b : d) f.inserir(b);
                return f;
            }

            public long executar(Object s) {
                ListaFEFO f = (ListaFEFO) s;
                long acc = 0;
                for (int i = 0; i < d.length; i++) acc += f.removerPrimeira().getId();
                return acc;
            }
        };
    }

    static Caso alocarHeap(Bolsa[] d) {
        return new Caso() {
            public Object preparar() {
                FilaFEFO f = new FilaFEFO();
                for (Bolsa b : d) f.inserir(b);
                return f;
            }

            public long executar(Object s) {
                FilaFEFO f = (FilaFEFO) s;
                long acc = 0;
                for (int i = 0; i < d.length; i++) acc += f.alocar().getId();
                return acc;
            }
        };
    }

    static Caso topoLista(Bolsa[] d) {
        return new Caso() {
            public Object preparar() {
                ListaFEFO f = new ListaFEFO();
                for (Bolsa b : d) f.inserir(b);
                return f;
            }

            public long executar(Object s) {
                ListaFEFO f = (ListaFEFO) s;
                long acc = 0;
                for (int i = 0; i < d.length; i++) acc += f.primeira().getId() + i;
                return acc;
            }
        };
    }

    static Caso topoHeap(Bolsa[] d) {
        return new Caso() {
            public Object preparar() {
                FilaFEFO f = new FilaFEFO();
                for (Bolsa b : d) f.inserir(b);
                return f;
            }

            public long executar(Object s) {
                FilaFEFO f = (FilaFEFO) s;
                long acc = 0;
                for (int i = 0; i < d.length; i++) acc += f.peek().getId() + i;
                return acc;
            }
        };
    }

    // ---------- medição ----------

    static void medir(String grupo, String operacao, int n, int ops, Caso c) {
        // aquecimento: >= 2 execuções e >= 300 ms, mas para em 3 s (casos quadráticos grandes)
        long ini = System.nanoTime();
        int w = 0;
        while (w < 2 || ((System.nanoTime() - ini) < 300_000_000L && (System.nanoTime() - ini) < 3_000_000_000L)) {
            Object st = c.preparar();
            sink += c.executar(st);
            w++;
            if ((System.nanoTime() - ini) > 3_000_000_000L) break;
        }
        // primeira amostra decide quantas repetições cabem em ~2 s (mín. 3, máx. 31)
        Object st0 = c.preparar();
        long t0 = System.nanoTime();
        sink += c.executar(st0);
        long primeira = System.nanoTime() - t0;
        int reps = (int) Math.max(3, Math.min(31, 2_000_000_000L / Math.max(1, primeira)));
        long[] t = new long[reps];
        t[0] = primeira;
        for (int i = 1; i < reps; i++) {
            Object st = c.preparar();
            System.gc();
            long a = System.nanoTime();
            sink += c.executar(st);
            t[i] = System.nanoTime() - a;
        }
        Arrays.sort(t);
        double med = t[reps / 2] / 1e6;
        double p95 = t[Math.min(reps - 1, (int) Math.ceil(reps * 0.95) - 1)] / 1e6;
        double min = t[0] / 1e6;
        System.out.println(String.format(Locale.ROOT, "TEMPO;%s;%s;%d;%d;%.6f;%.6f;%.6f;%d",
                grupo, operacao, n, ops, med, p95, min, reps));
        System.out.flush();
    }

    static long usada() {
        for (int i = 0; i < 4; i++) System.gc();
        Runtime r = Runtime.getRuntime();
        return r.totalMemory() - r.freeMemory();
    }

    /**
     * Bytes retidos pela estrutura por bolsa (sem contar as bolsas, que existem nas duas).
     * Rodar com -XX:+UseSerialGC para a contagem de memória ser exata. A lista é montada inserindo em
     * ordem inversa (O(1) por inserção): a estrutura final é idêntica à montada em ordem aleatória.
     */
    static void memoria(int n) {
        Bolsa[] alea = gerar(n, Ordem.ALEATORIA);
        Bolsa[] decresc = gerar(n, Ordem.DECRESCENTE);
        long base = usada();
        ListaFEFO l = new ListaFEFO();
        for (Bolsa b : decresc) l.inserir(b);
        long com = usada();
        sink += l.tamanho();
        System.out.println(String.format(Locale.ROOT, "MEM;%s;%d;%.2f", LISTA, n, (com - base) / (double) n));
        l = null;
        long base2 = usada();
        FilaFEFO h = new FilaFEFO();
        for (Bolsa b : alea) h.inserir(b);
        long com2 = usada();
        sink += h.tamanho() + alea.length;
        System.out.println(String.format(Locale.ROOT, "MEM;%s;%d;%.2f", HEAP, n, (com2 - base2) / (double) n));
    }

    public static void main(String[] args) {
        boolean leve = args.length > 0 && args[0].equals("leve");
        if (args.length > 0 && args[0].equals("mem")) {
            for (int n : new int[]{10_000, 100_000, 1_000_000}) {
                memoria(n);
            }
            System.out.println("SINK;" + sink);
            return;
        }
        for (int n : NS) {
            Bolsa[] alea = gerar(n, Ordem.ALEATORIA);
            Bolsa[] cresc = gerar(n, Ordem.CRESCENTE);
            Bolsa[] decresc = gerar(n, Ordem.DECRESCENTE);

            // modo "leve": pula as inserções quadráticas da lista em n = 100.000 (~3 min cada por JVM)
            boolean pular = leve && n >= 100_000;
            if (!pular) {
                medir(LISTA, "inserir n (ordem aleatoria)", n, n, inserirLista(alea));
                medir(LISTA, "inserir n (ordem FEFO crescente: pior caso da lista)", n, n, inserirLista(cresc));
            }
            medir(LISTA, "inserir n (ordem FEFO inversa: melhor caso da lista)", n, n, inserirLista(decresc));
            // a lista é montada inserindo em ordem inversa (O(1) por inserção): fica idêntica à montada em ordem aleatória, mas a preparação não custa O(n²)
            medir(LISTA, "alocar n (esvaziar a lista)", n, n, alocarLista(decresc));
            medir(LISTA, "primeira() n chamadas", n, n, topoLista(decresc));

            medir(HEAP, "inserir n (ordem aleatoria)", n, n, inserirHeap(alea));
            medir(HEAP, "inserir n (ordem FEFO crescente: melhor caso do heap)", n, n, inserirHeap(cresc));
            medir(HEAP, "inserir n (ordem FEFO inversa: pior caso do heap)", n, n, inserirHeap(decresc));
            medir(HEAP, "alocar n (esvaziar a fila)", n, n, alocarHeap(alea));
            medir(HEAP, "peek() n chamadas", n, n, topoHeap(alea));
        }
        System.out.println("SINK;" + sink);
    }
}
