package com.mutex.shared;

/**
 * Recurso compartilhado: um contador simples que threads competem para incrementar.
 *
 * IMPORTANTE: Propositalmente NÃO usa volatile nem AtomicInteger.
 * O objetivo é que o acesso sem sincronização produza condições de corrida visíveis,
 * demonstrando por que a exclusão mútua é necessária.
 */
public class SharedCounter {

    // NÃO volatile e NÃO atômico — qualquer acesso concorrente sem lock é uma corrida de dados.
    private int count;

    public SharedCounter() {
        this.count = 0;
    }

    /**
     * Incrementa o contador. Esta operação NÃO é thread-safe por design.
     *
     * A operação é dividida em três passos separados:
     *   1. Leitura de count
     *   2. Thread.yield() — força o scheduler a intercalar outros threads aqui
     *   3. Escrita de count + 1
     *
     * Isso torna a race condition confiável e visível no demo educacional.
     */
    public void increment() {
        int current = count;        // PASSO 1: leitura
        Thread.yield();             // PASSO 2: cede CPU — convite para interleaving
        count = current + 1;        // PASSO 3: escrita (pode sobrescrever incremento alheio)
    }

    public int getCount() {
        return count;
    }

    public void reset() {
        count = 0;
    }
}
