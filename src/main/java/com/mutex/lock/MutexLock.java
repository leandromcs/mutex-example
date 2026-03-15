package com.mutex.lock;

/**
 * Interface comum para implementações de exclusão mútua.
 * Ambos os algoritmos (Peterson e Padaria de Lamport) implementam este contrato.
 */
public interface MutexLock {

    /**
     * Adquire o lock para o thread dado. Bloqueia (busy-wait) até o lock ser concedido.
     *
     * @param threadId identificador do thread (0-based)
     */
    void lock(int threadId);

    /**
     * Libera o lock mantido pelo thread dado.
     *
     * @param threadId identificador do thread (0-based)
     */
    void unlock(int threadId);

    /**
     * Retorna o número máximo de threads suportado por esta implementação.
     */
    int getMaxThreads();
}
