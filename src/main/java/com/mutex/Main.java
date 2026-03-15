package com.mutex;

import com.mutex.simulation.BakeryDemo;
import com.mutex.simulation.PetersonDemo;
import com.mutex.simulation.RaceConditionDemo;

/**
 * Ponto de entrada da simulação.
 *
 * Roda três demos em sequência:
 *   1. Condição de corrida (sem mutex) — mostra o problema
 *   2. Algoritmo de Peterson (2 threads) — solução para 2 threads
 *   3. Algoritmo da Padaria de Lamport (N threads) — solução generalizada
 *
 * Ao final, exibe uma tabela resumo com os resultados de cada demo.
 */
public class Main {

    public static void main(String[] args) throws InterruptedException {

        printBanner();

        // ----------------------------------------------------------------
        // DEMO 1: Condição de Corrida (sem mutex)
        // ----------------------------------------------------------------
        printSectionHeader("DEMO 1: Condicao de Corrida (Sem Mutex)");
        System.out.println("  Threads compartilham um contador sem nenhum lock.");
        System.out.println("  Incrementos sao perdidos porque leitura-escrita nao e atomica.");
        System.out.println();

        int raceResult = RaceConditionDemo.run();
        printResult("Sem Mutex (Race Condition)", raceResult, RaceConditionDemo.EXPECTED_TOTAL);

        // ----------------------------------------------------------------
        // DEMO 2: Algoritmo de Peterson (2 threads)
        // ----------------------------------------------------------------
        printSectionHeader("DEMO 2: Algoritmo de Peterson (2 Threads)");
        System.out.println("  Usa flag[] e turn (volatile) para garantir que");
        System.out.println("  no maximo um thread esteja na secao critica por vez.");
        System.out.println("  Garante: Exclusao Mutua, Progresso, Espera Limitada.");
        System.out.println();

        int petersonResult = PetersonDemo.run();
        printResult("Algoritmo de Peterson", petersonResult, PetersonDemo.EXPECTED_TOTAL);

        // ----------------------------------------------------------------
        // DEMO 3: Algoritmo da Padaria de Lamport (N threads)
        // ----------------------------------------------------------------
        printSectionHeader("DEMO 3: Algoritmo da Padaria de Lamport (5 Threads)");
        System.out.println("  Cada thread pega uma senha numerada. O menor numero entra primeiro.");
        System.out.println("  Empates de numero sao resolvidos pelo menor ID de thread.");
        System.out.println("  Garante: Exclusao Mutua, Progresso, Justica FCFS.");
        System.out.println();

        int bakeryResult = BakeryDemo.run();
        printResult("Algoritmo da Padaria de Lamport", bakeryResult, BakeryDemo.EXPECTED_TOTAL);

        // ----------------------------------------------------------------
        // Resumo
        // ----------------------------------------------------------------
        printSectionHeader("RESUMO");
        printSummaryRow("Sem Mutex (Race Condition)",     raceResult,     RaceConditionDemo.EXPECTED_TOTAL);
        printSummaryRow("Algoritmo de Peterson",          petersonResult, PetersonDemo.EXPECTED_TOTAL);
        printSummaryRow("Padaria de Lamport",             bakeryResult,   BakeryDemo.EXPECTED_TOTAL);
        System.out.println();
        System.out.println("=".repeat(65));
    }

    private static void printBanner() {
        System.out.println("=".repeat(65));
        System.out.println("  Simulacao de Algoritmos de Exclusao Mutua (Mutex)");
        System.out.println("  Algoritmos Classicos Implementados do Zero em Java");
        System.out.println("  (c) Leandro Mendes -- MIT License");
        System.out.println("=".repeat(65));
    }

    private static void printSectionHeader(String title) {
        System.out.println();
        System.out.println("-".repeat(65));
        System.out.println("  " + title);
        System.out.println("-".repeat(65));
    }

    private static void printResult(String label, int actual, int expected) {
        System.out.println();
        System.out.println("  --- Resultado: " + label + " ---");
        System.out.println("  Valor esperado do contador : " + expected);
        System.out.println("  Valor real do contador     : " + actual);
        if (actual == expected) {
            System.out.println("  Veredicto: CORRETO — contador bate com o esperado");
        } else {
            System.out.println("  Veredicto: ERRADO — " + (expected - actual)
                    + " incrementos perdidos pela race condition");
        }
    }

    private static void printSummaryRow(String label, int actual, int expected) {
        String verdict;
        if (actual == expected) {
            verdict = "CORRETO";
        } else {
            verdict = "ERRADO (esperado, demonstra o problema)";
        }
        System.out.printf("  %-33s  %5d / %-5d  %s%n", label, actual, expected, verdict);
    }
}
