import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;
import java.util.Scanner;

public class Master {

    private int[][] gradeAtual;
    private int linhas;
    private int colunas;
    private List<WorkerInterface> workers;

    // Construtor
    public Master(int linhas, int colunas) {
        this.linhas = linhas;
        this.colunas = colunas;
        this.gradeAtual = new int[linhas][colunas];
        this.workers = new ArrayList<>();
        inicializarGrade();
    }

    private void inicializarGrade() {
        Random rand = new Random();
        for (int i = 0; i < linhas; i++) {
            for (int j = 0; j < colunas; j++) {
                gradeAtual[i][j] = rand.nextDouble() < 0.3 ? 1 : 0; 
            }
        }
    }

    /**
     * Tenta se conectar a todos os Workers registrados no RMI Registry.
     */
    public boolean conectarWorkers(String[] workerNames, String host, int port) {
        try {
            Registry registry = LocateRegistry.getRegistry(host, port);
            
            System.out.println("Tentando conectar aos Workers:");
            for (String name : workerNames) {
                WorkerInterface worker = (WorkerInterface) registry.lookup(name);
                workers.add(worker);
                System.out.println("  - Conectado a: " + name);
            }
            return true;
        } catch (Exception e) {
            System.err.println("Erro ao conectar Workers. Certifique-se de que o rmiregistry está rodando e os Workers foram inicializados.");
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Implementa o cálculo da próxima geração de forma distribuída (Mestre/Worker).
     */
    public void proximaGeracao() {
        if (workers.isEmpty()) return;

        int numWorkers = workers.size();
        int rowsPerWorker = linhas / numWorkers;
        int remainingRows = linhas % numWorkers;

        int startRow = 0;
        
        // Esta lista irá segurar as tarefas de forma assíncrona (se usássemos Threads no Mestre)
        // Por simplificação, faremos a chamada síncrona, Worker por Worker.
        // O tempo de execução agora inclui a latência da chamada RMI.
        
        int[][] proximaGrade = new int[linhas][colunas]; // O Mestre monta a nova matriz aqui
        
        for (int i = 0; i < numWorkers; i++) {
            int endRow = startRow + rowsPerWorker + (i < remainingRows ? 1 : 0);
            int rowsToCalculate = endRow - startRow;

            // 1. Prepara a sub-matriz para enviar (Decomposição de Domínio)
            // No distribuído REAL, você enviaria as "ghost cells" (linhas vizinhas)
            // Aqui, enviamos apenas a faixa de trabalho. A lógica da vizinhança no Worker é simplificada.
            int[][] subGrade = new int[rowsToCalculate][colunas];
            for (int r = 0; r < rowsToCalculate; r++) {
                subGrade[r] = Arrays.copyOf(gradeAtual[startRow + r], colunas);
            }

            try {
                // 2. Chamada de Método Remoto (RPC)
                // O Mestre chama o método no Worker, que pode estar em outra máquina.
                WorkerInterface worker = workers.get(i);
                int[][] resultadoSubGrade = worker.calcularProximaGeracao(subGrade, startRow);

                // 3. Monta a grade global (agregação)
                for (int r = 0; r < rowsToCalculate; r++) {
                    proximaGrade[startRow + r] = resultadoSubGrade[r];
                }
            } catch (Exception e) {
                System.err.println("Erro RMI ao comunicar com o Worker " + (i+1) + ": " + e.getMessage());
            }

            startRow = endRow;
        }
        
        // 4. Atualiza a grade global
        this.gradeAtual = proximaGrade;
    }


    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        String host = "localhost";
        int port = 1099; 

        System.out.println("### Jogo da Vida - Servidor RMI (Master) ###");

        int tamanho = 0;
        // [Entrada de usuário para tamanho e iterações - igual ao sequencial/paralelo]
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
        
        scanner.nextLine(); // Limpa o buffer
        
        System.out.print("Digite os nomes dos Workers separados por vírgula (ex: Worker1,Worker2): ");
        String workerList = scanner.nextLine();
        String[] workerNames = workerList.split(",");
        
        scanner.close();
        
        Master master = new Master(tamanho, tamanho);
        
        // Tenta conectar aos workers
        if (!master.conectarWorkers(workerNames, host, port)) {
            System.out.println("Não foi possível iniciar o Mestre sem os Workers.");
            return;
        }
        
        System.out.printf("\nIniciando simulação distribuída de %dx%d por %d iterações com %d Workers...\n", 
            tamanho, tamanho, iteracoes, master.workers.size());
        
        // Medição de Tempo
        long startTime = System.nanoTime();
        
        for (int i = 0; i < iteracoes; i++) {
            master.proximaGeracao();
        }
        
        long endTime = System.nanoTime();
        double tempoSegundos = (endTime - startTime) / 1_000_000_000.0;
        
        System.out.println("\n--- RESULTADO DISTRIBUÍDO ---");
        System.out.printf("Número de Workers: %d\n", master.workers.size());
        System.out.printf("**Tempo Distribuído (TD): %.4f segundos**\n", tempoSegundos);
    }
}