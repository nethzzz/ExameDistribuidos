import java.util.Scanner;
import java.util.Random;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class JogoDaVidaParalelo {

    private int[][] gradeAtual;
    private int linhas;
    private int colunas;
    private int numThreads;

    // A nova grade que todas as threads irão preencher em paralelo
    private int[][] proximaGrade; 

    // Construtor
    public JogoDaVidaParalelo(int linhas, int colunas, int numThreads) {
        this.linhas = linhas;
        this.colunas = colunas;
        this.numThreads = numThreads;
        this.gradeAtual = new int[linhas][colunas];
        inicializarGrade();
    }

    private void inicializarGrade() {
        Random rand = new Random();
        for (int i = 0; i < linhas; i++) {
            for (int j = 0; j < colunas; j++) {
                // Mesmo estado inicial aleatório
                gradeAtual[i][j] = rand.nextDouble() < 0.3 ? 1 : 0; 
            }
        }
    }

    /**
     * Classe interna que define a tarefa (faixa de linhas) que cada Thread irá executar.
     */
    private class WorkerThread implements Runnable {
        private final int startRow;
        private final int endRow;

        public WorkerThread(int startRow, int endRow) {
            this.startRow = startRow;
            this.endRow = endRow;
        }

        @Override
        public void run() {
            // Cada thread calcula apenas o seu intervalo de linhas [startRow, endRow)
            for (int i = startRow; i < endRow; i++) {
                for (int j = 0; j < colunas; j++) {
                    int vizinhosVivos = contarVizinhosVivos(i, j);
                    int estadoAtual = gradeAtual[i][j];

                    // Aplicação das Regras: (Exatamente a mesma lógica sequencial)
                    if (estadoAtual == 1) { // VIVA
                        if (vizinhosVivos < 2 || vizinhosVivos > 3) {
                            proximaGrade[i][j] = 0; // Morre (Solidão ou Superpopulação)
                        } else {
                            proximaGrade[i][j] = 1; // Sobrevive
                        }
                    } else { // MORTA
                        if (vizinhosVivos == 3) {
                            proximaGrade[i][j] = 1; // Reproduz
                        } else {
                            proximaGrade[i][j] = 0; // Permanece morta
                        }
                    }
                }
            }
        }
    }

    /**
     * Implementa o cálculo da próxima geração de forma paralela usando threads.
     */
    public void proximaGeracao() {
        // 1. Prepara o buffer para a nova geração
        proximaGrade = new int[linhas][colunas];
        
        // 2. Cria o serviço de execução de threads
        ExecutorService executor = Executors.newFixedThreadPool(numThreads);

        // 3. Divide o trabalho e atribui as tarefas às threads
        int rowsPerThread = linhas / numThreads;
        int remainingRows = linhas % numThreads; // Para lidar com divisões não exatas

        int startRow = 0;
        for (int i = 0; i < numThreads; i++) {
            int endRow = startRow + rowsPerThread + (i < remainingRows ? 1 : 0);
            
            // Cria e envia a tarefa (faixa de linhas) para o ExecutorService
            executor.execute(new WorkerThread(startRow, endRow));
            
            startRow = endRow;
        }

        // 4. Aguarda a conclusão de TODAS as threads (sincronização)
        executor.shutdown();
        try {
            // Espera no máximo 1 hora (tempo excessivo, mas seguro)
            executor.awaitTermination(1, TimeUnit.HOURS); 
        } catch (InterruptedException e) {
            System.err.println("A execução paralela foi interrompida.");
            Thread.currentThread().interrupt();
        }

        // 5. Atualiza a grade global após todas as threads terminarem
        this.gradeAtual = proximaGrade;
    }

    // O método contarVizinhosVivos é exatamente o mesmo da versão sequencial
    private int contarVizinhosVivos(int linha, int coluna) {
        int contagem = 0;
        for (int i = -1; i <= 1; i++) {
            for (int j = -1; j <= 1; j++) {
                if (i == 0 && j == 0) continue;
                
                int vizinhoLinha = linha + i;
                int vizinhoColuna = coluna + j;
                
                if (vizinhoLinha >= 0 && vizinhoLinha < linhas && 
                    vizinhoColuna >= 0 && vizinhoColuna < colunas) {
                    
                    contagem += gradeAtual[vizinhoLinha][vizinhoColuna];
                }
            }
        }
        return contagem;
    }

    // --- Método Principal (Execução e Entrada do Usuário) ---
    public static void main(String[] args) {
        
        Scanner scanner = new Scanner(System.in);
        
        System.out.println("### Simulação Paralela do Jogo da Vida (Threads) ###");
        
        int tamanho = 0;
        while (tamanho <= 0) {
            System.out.print("Digite o tamanho da grade (ex: 400 para 400x400): ");
            if (scanner.hasNextInt()) {
                tamanho = scanner.nextInt();
            } else {
                System.out.println("Entrada inválida. Tente novamente.");
                scanner.next(); 
            }
        }
        
        int iteracoes = 0;
        while (iteracoes <= 0) {
            System.out.print("Digite o número de iterações/gerações a simular (ex: 5000): ");
            if (scanner.hasNextInt()) {
                iteracoes = scanner.nextInt();
            } else {
                System.out.println("Entrada inválida. Tente novamente.");
                scanner.next(); 
            }
        }
        
        int numThreads = 0;
        while (numThreads <= 0) {
            System.out.print("Digite o número de Threads a usar (ex: 2, 4, 8): ");
            if (scanner.hasNextInt()) {
                numThreads = scanner.nextInt();
            } else {
                System.out.println("Entrada inválida. Tente novamente.");
                scanner.next(); 
            }
        }
        
        scanner.close(); 
        
        System.out.printf("\nIniciando simulação de %dx%d por %d iterações com %d Threads...\n", 
            tamanho, tamanho, iteracoes, numThreads);
        
        JogoDaVidaParalelo jogo = new JogoDaVidaParalelo(tamanho, tamanho, numThreads);
        
        // Medição de Tempo
        long startTime = System.nanoTime();
        
        for (int i = 0; i < iteracoes; i++) {
            jogo.proximaGeracao();
        }
        
        long endTime = System.nanoTime();
        double tempoSegundos = (endTime - startTime) / 1_000_000_000.0;
        
        System.out.println("\n--- RESULTADO PARALELO ---");
        System.out.printf("Tamanho da Grade: %dx%d\n", tamanho, tamanho);
        System.out.printf("Número de Iterações: %d\n", iteracoes);
        System.out.printf("Número de Threads (N): %d\n", numThreads);
        System.out.printf("**Tempo Paralelo (TP): %.4f segundos**\n", tempoSegundos);
    }
}