package com.mutex.simulation;

import com.mutex.lock.PetersonLock;
import com.mutex.shared.SharedCounter;

/**
 * Demo 2: Algoritmo de Peterson protegendo a seção crítica com 2 threads.
 *
 * Cada thread adquire o lock de Peterson antes de incrementar o contador
 * e o libera em seguida (sempre no finally, garantindo liberação mesmo com erros).
 *
 * RESULTADO ESPERADO: contador == THREAD_COUNT * INCREMENTS_EACH (nenhum dado perdido)
 */
public class PetersonDemo {

    // Peterson suporta exatamente 2 threads.
    public static final int THREAD_COUNT    = 2;
    public static final int INCREMENTS_EACH = 1000;
    public static final int EXPECTED_TOTAL  = THREAD_COUNT * INCREMENTS_EACH;

    public static int run() throws InterruptedException {
        SharedCounter counter = new SharedCounter();
        PetersonLock  lock    = new PetersonLock();
        Thread[] threads = new Thread[THREAD_COUNT];

        System.out.println("  Threads:           " + THREAD_COUNT + " (Peterson suporta exatamente 2)");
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
                        // Libera o lock SEMPRE, mesmo que increment() lance uma exceção.
                        // Sem o finally, uma exceção causaria deadlock permanente.
                        lock.unlock(id);
                    }
                }
                System.out.println("  [Thread-" + id + "] concluido");
            }, "PetersonThread-" + i);
        }

        for (Thread t : threads) t.start();
        for (Thread t : threads) t.join();

        return counter.getCount();
    }
}
