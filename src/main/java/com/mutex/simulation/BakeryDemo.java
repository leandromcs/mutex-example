package com.mutex.simulation;

import com.mutex.lock.BakeryLock;
import com.mutex.shared.SharedCounter;

/**
 * Demo 3: Algoritmo da Padaria de Lamport protegendo a seção crítica com N threads.
 *
 * Cada thread adquire o lock da Padaria (pegando uma senha numerada) antes de
 * incrementar o contador e o libera em seguida.
 *
 * RESULTADO ESPERADO: contador == THREAD_COUNT * INCREMENTS_EACH (nenhum dado perdido)
 */
public class BakeryDemo {

    public static final int THREAD_COUNT    = 5;  // N configurável — experimente mudar!
    public static final int INCREMENTS_EACH = 400;
    public static final int EXPECTED_TOTAL  = THREAD_COUNT * INCREMENTS_EACH;

    public static int run() throws InterruptedException {
        SharedCounter counter = new SharedCounter();
        BakeryLock    lock    = new BakeryLock(THREAD_COUNT);
        Thread[] threads = new Thread[THREAD_COUNT];

        System.out.println("  Threads:           " + THREAD_COUNT + " (Padaria suporta N threads)");
        System.out.println("  Incrementos cada:  " + INCREMENTS_EACH);
        System.out.println("  Total esperado:    " + EXPECTED_TOTAL);
        System.out.println("  Executando...");
        System.out.println();

        for (int i = 0; i < THREAD_COUNT; i++) {
            final int id = i;
            threads[i] = new Thread(() -> {
                for (int k = 0; k < INCREMENTS_EACH; k++) {
                    lock.lock(id);
                    try {
                        // SEÇÃO CRÍTICA: somente um thread aqui por vez
                        counter.increment();
                    } finally {
                        lock.unlock(id);
                    }
                }
                System.out.println("  [Thread-" + id + "] concluido");
            }, "BakeryThread-" + i);
        }

        for (Thread t : threads) t.start();
        for (Thread t : threads) t.join();

        return counter.getCount();
    }
}
