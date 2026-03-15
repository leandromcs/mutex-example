package com.mutex.lock;

import java.util.concurrent.atomic.AtomicIntegerArray;

/**
 * Algoritmo de Peterson (1981) para exclusão mútua com exatamente 2 threads.
 *
 * VARIÁVEIS:
 *   flag[i] = 1  →  thread i quer entrar na seção crítica
 *   turn    = i  →  é a vez do thread i ceder (desempate em conflito)
 *
 * PROPRIEDADES GARANTIDAS:
 *   1. Exclusão mútua: no máximo um thread na seção crítica por vez
 *   2. Progresso: se nenhum thread está na seção crítica, algum entrará
 *   3. Espera limitada: cada thread espera no máximo uma vez pelo outro
 *
 * NOTA SOBRE AtomicIntegerArray vs volatile boolean[]:
 *   Em Java, 'volatile' em um array (volatile boolean[] flag) torna apenas a
 *   REFERÊNCIA do array volatile, NÃO os elementos individuais. Reads/writes
 *   em flag[0] e flag[1] por threads diferentes ainda podem ser reordenados
 *   ou ficar invisíveis. AtomicIntegerArray garante visibilidade por elemento
 *   via semântica de memória do JMM, sendo a abordagem correta aqui.
 */
public class PetersonLock implements MutexLock {

    // flag[i] = 1 significa que thread i quer entrar na seção crítica.
    // AtomicIntegerArray garante visibilidade entre threads por elemento.
    private final AtomicIntegerArray flag = new AtomicIntegerArray(2);

    // turn = outro thread → este thread cede sua vez em caso de conflito.
    // 'volatile' é suficiente para um campo escalar.
    private volatile int turn;

    private static final int MAX_THREADS = 2;

    public PetersonLock() {
        flag.set(0, 0);
        flag.set(1, 0);
        turn = 0;
    }

    /**
     * Pseudocódigo do algoritmo:
     *
     *   lock(i):
     *     other = 1 - i
     *     flag[i] = true       // "Eu quero entrar"
     *     turn = other         // "Você vai primeiro" (em caso de conflito)
     *     ESPERA enquanto flag[other] == true E turn == other
     *     // Seção crítica pode ser iniciada
     */
    @Override
    public void lock(int threadId) {
        int other = 1 - threadId;

        // Passo 1: sinaliza intenção de entrar na seção crítica
        flag.set(threadId, 1);

        // Passo 2: cede a vez ao outro thread (desempate)
        turn = other;

        // Passo 3: busy-wait enquanto o outro thread quer entrar E é a vez dele.
        // O loop termina quando:
        //   (a) o outro thread NÃO quer entrar (flag[other] == 0), OU
        //   (b) a vez é NOSSA (turn == threadId)
        while (flag.get(other) == 1 && turn == other) {
            // Hint para o JVM/CPU de que estamos em spin-wait.
            // Em x86 emite a instrução PAUSE, reduzindo consumo de energia
            // e melhorando desempenho em CPUs hyperthreaded.
            Thread.onSpinWait();
        }
        // Seção crítica pode ser iniciada agora.
    }

    /**
     * Pseudocódigo do algoritmo:
     *
     *   unlock(i):
     *     flag[i] = false      // "Terminei, não quero mais entrar"
     */
    @Override
    public void unlock(int threadId) {
        // Retira a intenção. O busy-wait do outro thread se tornará false,
        // permitindo que ele avance.
        flag.set(threadId, 0);
    }

    @Override
    public int getMaxThreads() {
        return MAX_THREADS;
    }
}
