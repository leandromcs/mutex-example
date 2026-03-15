package com.mutex.lock;

import java.util.concurrent.atomic.AtomicIntegerArray;

/**
 * Algoritmo da Padaria de Lamport (1974) para exclusão mútua com N threads.
 *
 * ANALOGIA: Como em uma padaria, cada cliente (thread) pega uma senha numerada.
 * Quem tem o menor número é atendido primeiro. Em caso de empate no número,
 * o thread com menor ID tem prioridade.
 *
 * VARIÁVEIS:
 *   choosing[i] = 1  →  thread i está no processo de pegar sua senha (seção de entrada)
 *   number[i]   = k  →  senha do thread i (0 = thread não está na fila)
 *
 * PROPRIEDADES GARANTIDAS:
 *   1. Exclusão mútua: no máximo um thread na seção crítica por vez
 *   2. Progresso: algum thread sempre avança
 *   3. Justiça FCFS (First-Come, First-Served): quem chegou primeiro é atendido primeiro
 *
 * NOTA SOBRE OVERFLOW: Em uma simulação longa, os números de senha cresceriam
 * indefinidamente. Para o demo educacional (número fixo de iterações) isso não
 * é um problema. Em produção, seria necessário resetar os números periodicamente.
 */
public class BakeryLock implements MutexLock {

    private final int n;

    // choosing[i] = 1 enquanto thread i está lendo o máximo e escolhendo sua senha.
    // Outros threads devem esperar choosing[i] == 0 antes de confiar em number[i].
    private final AtomicIntegerArray choosing;

    // number[i] = a senha do thread i. 0 = thread não está competindo.
    private final AtomicIntegerArray number;

    public BakeryLock(int n) {
        this.n = n;
        this.choosing = new AtomicIntegerArray(n); // todos 0
        this.number   = new AtomicIntegerArray(n); // todos 0
    }

    /**
     * Pseudocódigo do algoritmo:
     *
     *   lock(i):
     *     // SEÇÃO DE ENTRADA: pega uma senha
     *     choosing[i] = 1
     *     number[i] = 1 + max(number[0..n-1])
     *     choosing[i] = 0
     *
     *     // SEÇÃO DE ESPERA: aguarda sua vez
     *     para j de 0 a n-1 (exceto j == i):
     *       ESPERA enquanto choosing[j] == 1              // espera j terminar de escolher
     *       ESPERA enquanto number[j] != 0
     *              E (number[j], j) < (number[i], i)     // espera threads com prioridade maior
     */
    @Override
    public void lock(int threadId) {
        // SEÇÃO DE ENTRADA: escolha da senha
        choosing.set(threadId, 1);

        // Encontra o maior número atual e pega o próximo
        int maxNumber = 0;
        for (int i = 0; i < n; i++) {
            int v = number.get(i);
            if (v > maxNumber) maxNumber = v;
        }
        number.set(threadId, maxNumber + 1);

        // Sinaliza que terminou de escolher
        choosing.set(threadId, 0);

        // SEÇÃO DE ESPERA: aguarda sua vez em relação a todos os outros threads
        for (int j = 0; j < n; j++) {
            if (j == threadId) continue;

            // Espera o thread j terminar de escolher sua senha.
            // Não podemos comparar senhas com um thread que ainda está escolhendo,
            // pois seu number[j] pode ser 0 temporariamente (antes de ser definido).
            while (choosing.get(j) == 1) {
                Thread.onSpinWait();
            }

            // Espera enquanto thread j tem uma senha E sua senha tem prioridade maior.
            // Prioridade: (number[j], j) < (number[threadId], threadId)
            //   → número menor vence; empate de número: menor ID vence
            while (number.get(j) != 0
                    && (number.get(j) < number.get(threadId)
                        || (number.get(j) == number.get(threadId) && j < threadId))) {
                Thread.onSpinWait();
            }
        }
        // Seção crítica pode ser iniciada agora.
    }

    /**
     * Pseudocódigo do algoritmo:
     *
     *   unlock(i):
     *     number[i] = 0   // remove da fila
     */
    @Override
    public void unlock(int threadId) {
        // Reseta a senha para 0, removendo o thread da fila.
        number.set(threadId, 0);
    }

    @Override
    public int getMaxThreads() {
        return n;
    }
}
