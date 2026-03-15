package com.mutex.simulation;

import com.mutex.shared.SharedCounter;

/**
 * Demo 1: Condição de Corrida sem nenhum mecanismo de sincronização.
 *
 * Múltiplos threads incrementam um contador compartilhado sem qualquer lock.
 * Como increment() faz leitura-yield-escrita em três passos separados, o scheduler
 * pode intercalar threads entre esses passos, causando perda de incrementos.
 *
 * RESULTADO ESPERADO: contador < THREAD_COUNT * INCREMENTS_EACH (dados perdidos)
 */
public class RaceConditionDemo {

    public static final int THREAD_COUNT    = 4;
    public static final int INCREMENTS_EACH = 500;
    public static final int EXPECTED_TOTAL  = THREAD_COUNT * INCREMENTS_EACH;

    public static int run() throws InterruptedException {
        SharedCounter counter = new SharedCounter();
        Thread[] threads = new Thread[THREAD_COUNT];

        System.out.println("  Threads:           " + THREAD_COUNT);
        System.out.println("  Incrementos cada:  " + INCREMENTS_EACH);
        System.out.println("  Total esperado:    " + EXPECTED_TOTAL);
        System.out.println("  Executando...");
        System.out.println();

        for (int i = 0; i < THREAD_COUNT; i++) {
            final int id = i;
            threads[i] = new Thread(() -> {
                for (int k = 0; k < INCREMENTS_EACH; k++) {
                    counter.increment(); // SEM lock — race condition garantida
                }
                System.out.println("  [Thread-" + id + "] concluido");
            }, "RaceThread-" + i);
        }

        for (Thread t : threads) t.start();
        for (Thread t : threads) t.join();

        return counter.getCount();
    }
}
