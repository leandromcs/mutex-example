# Plano: Simulação de Algoritmos Mutex em Java

## Contexto

O usuário quer um projeto Java que simule o algoritmo Mutex (Exclusão Mútua). O repositório `/home/user/mutex-example` existe mas está vazio (apenas LICENSE e .git). O objetivo é criar um projeto Maven educacional que demonstre:
1. O problema da condição de corrida (sem mutex)
2. O Algoritmo de Peterson (2 threads)
3. O Algoritmo da Padaria de Lamport (N threads)

## Branch de desenvolvimento
`claude/mutex-algorithm-java-DnL0B`

## Estrutura de Arquivos

```
mutex-example/
├── LICENSE (existente)
├── pom.xml
└── src/
    └── main/
        └── java/
            └── com/
                └── mutex/
                    ├── Main.java
                    ├── lock/
                    │   ├── MutexLock.java       (interface)
                    │   ├── PetersonLock.java     (algoritmo para 2 threads)
                    │   └── BakeryLock.java       (algoritmo para N threads)
                    ├── shared/
                    │   └── SharedCounter.java    (recurso compartilhado)
                    └── simulation/
                        ├── RaceConditionDemo.java
                        ├── PetersonDemo.java
                        └── BakeryDemo.java
```

## Arquivos a Criar

### 1. `pom.xml`
- Java 17, sem dependências externas
- `maven-jar-plugin` configurado com `mainClass=com.mutex.Main`
- Gera jar executável

### 2. `com/mutex/lock/MutexLock.java`
Interface com métodos:
- `void lock(int threadId)`
- `void unlock(int threadId)`
- `int getMaxThreads()`

### 3. `com/mutex/lock/PetersonLock.java`
- `AtomicIntegerArray flag` (2 elementos, 0=false, 1=true)
- `volatile int turn`
- `lock(i)`: sinaliza intenção, cede vez ao outro, busy-wait com `Thread.onSpinWait()`
- `unlock(i)`: retira intenção

### 4. `com/mutex/lock/BakeryLock.java`
- `AtomicIntegerArray choosing` (escolhendo número)
- `AtomicIntegerArray number` (ticket da fila)
- `lock(i)`: pega próximo ticket, espera escolhas alheias, espera threads com prioridade maior
- `unlock(i)`: reseta ticket para 0

### 5. `com/mutex/shared/SharedCounter.java`
- `int count` (NÃO volatile/atomic — intencional para raça)
- `increment()`: lê, chama `Thread.yield()`, escreve (força interleaving)
- `getCount()`, `reset()`

### 6. `com/mutex/simulation/RaceConditionDemo.java`
- 4 threads × 500 incrementos = 2000 esperado
- Sem lock — resultado será menor que 2000

### 7. `com/mutex/simulation/PetersonDemo.java`
- 2 threads × 1000 incrementos = 2000 esperado
- Protegido por `PetersonLock` — resultado sempre 2000

### 8. `com/mutex/simulation/BakeryDemo.java`
- 5 threads × 400 incrementos = 2000 esperado
- Protegido por `BakeryLock` — resultado sempre 2000

### 9. `com/mutex/Main.java`
- Roda os 3 demos em sequência
- Banner, separadores, resultado e veredicto para cada demo
- Tabela resumo ao final

## Decisões Técnicas

- **`AtomicIntegerArray` para arrays** em vez de `volatile boolean[]`: a palavra-chave `volatile` em Java garante visibilidade apenas da *referência* do array, não dos elementos. `AtomicIntegerArray` garante visibilidade por elemento via JMM.
- **`Thread.onSpinWait()`** nos busy-wait loops: hint de Java 9+ para o JVM/CPU (emite `PAUSE` em x86).
- **`Thread.yield()`** dentro de `increment()`: força o scheduler a intercalar threads entre leitura e escrita, tornando a condição de corrida confiável no demo.
- **`try/finally`** ao redor da seção crítica: garante unlock mesmo em exceções inesperadas.

## Verificação

```bash
# Criar branch e fazer checkout
git checkout -b claude/mutex-algorithm-java-DnL0B

# Compilar
mvn package -q

# Executar
java -jar target/mutex-example-1.0-SNAPSHOT.jar
```

**Saída esperada:**
- Demo 1: contador < 2000 (corrida de dados)
- Demo 2: contador = 2000 (Peterson correto)
- Demo 3: contador = 2000 (Bakery correto)
- Tabela resumo com WRONG / CORRECT / CORRECT

## Sequência de Implementação

1. Criar branch `claude/mutex-algorithm-java-DnL0B`
2. Criar `pom.xml`
3. Criar diretórios `src/main/java/com/mutex/lock/`, `shared/`, `simulation/`
4. Criar `MutexLock.java` (interface)
5. Criar `SharedCounter.java`
6. Criar `PetersonLock.java`
7. Criar `BakeryLock.java`
8. Criar `RaceConditionDemo.java`
9. Criar `PetersonDemo.java`
10. Criar `BakeryDemo.java`
11. Criar `Main.java`
12. Commit e push para o branch
