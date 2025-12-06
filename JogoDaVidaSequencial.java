import java.util.Scanner;
import java.util.Random;

public class JogoDaVidaSequencial {

    private int[][] gradeAtual;
    private int linhas;
    private int colunas;


    public JogoDaVidaSequencial(int linhas, int colunas) {
        this.linhas = linhas;
        this.colunas = colunas;
        this.gradeAtual = new int[linhas][colunas];
        inicializarGrade();
    }

    /**
     * Inicializa a grade com um estado inicial aleatório (aproximadamente 30% de células vivas).
     */
    private void inicializarGrade() {
        Random rand = new Random();
        for (int i = 0; i < linhas; i++) {
            for (int j = 0; j < colunas; j++) {
                // 30% de chance de estar viva (1)
                gradeAtual[i][j] = rand.nextDouble() < 0.3 ? 1 : 0; 
            }
        }
    }

    /**
     * Calcula o estado da próxima geração, seguindo as regras de Conway.
     */
    public void proximaGeracao() {
        int[][] proximaGrade = new int[linhas][colunas];

        for (int i = 0; i < linhas; i++) {
            for (int j = 0; j < colunas; j++) {
                int vizinhosVivos = contarVizinhosVivos(i, j);
                int estadoAtual = gradeAtual[i][j];

                // --- Regras do Jogo da Vida ---
                if (estadoAtual == 1) { // Célula VIVA
                    if (vizinhosVivos < 2) {
                        // 1. Solidão: Morre
                        proximaGrade[i][j] = 0;
                    } else if (vizinhosVivos == 2 || vizinhosVivos == 3) {
                        // 2. Sobrevivência: Continua viva
                        proximaGrade[i][j] = 1;
                    } else if (vizinhosVivos > 3) {
                        // 3. Superpopulação: Morre
                        proximaGrade[i][j] = 0;
                    }
                } else { // Célula MORTA (estadoAtual == 0)
                    if (vizinhosVivos == 3) {
                        // 4. Reprodução: Se torna viva
                        proximaGrade[i][j] = 1;
                    } else {
                        // Permanece morta
                        proximaGrade[i][j] = 0;
                    }
                }
            }
        }
        // Atualiza a grade para a próxima iteração
        this.gradeAtual = proximaGrade; 
    }

    /**
     * Conta o número de vizinhos vivos na Vizinhança de Moore (8 vizinhos).
     * @param linha Índice da linha da célula central.
     * @param coluna Índice da coluna da célula central.
     * @return O número de vizinhos vivos.
     */
    private int contarVizinhosVivos(int linha, int coluna) {
        int contagem = 0;
        
        // Percorre a vizinhança 3x3 (incluindo a própria célula)
        for (int i = -1; i <= 1; i++) {
            for (int j = -1; j <= 1; j++) {
                if (i == 0 && j == 0) continue; // Pula a própria célula
                
                int vizinhoLinha = linha + i;
                int vizinhoColuna = coluna + j;
                
                // Trata as Bordas: Abordagem de Borda Fixa (células fora da grade são consideradas mortas/0)
                if (vizinhoLinha >= 0 && vizinhoLinha < linhas && 
                    vizinhoColuna >= 0 && vizinhoColuna < colunas) {
                    
                    contagem += gradeAtual[vizinhoLinha][vizinhoColuna];
                }
            }
        }
        return contagem;
    }
    
    /**
     * Método de visualização (opcional, para testes iniciais)
     */
    public void exibirGrade() {
        for (int i = 0; i < linhas; i++) {
            for (int j = 0; j < colunas; j++) {
                System.out.print(gradeAtual[i][j] == 1 ? "O " : ". ");
            }
            System.out.println();
        }
        System.out.println("---");
    }


    // --- Método Principal (Execução e Entrada do Usuário) ---
    public static void main(String[] args) {
        
        // Citação da origem (Requisito do trabalho): 
        // A lógica sequencial foi desenvolvida com base nas regras de Conway e estruturada com auxílio do modelo de IA.
        
        Scanner scanner = new Scanner(System.in);
        
        System.out.println("### Simulação Sequencial do Jogo da Vida ###");
        
        int tamanho = 0;
        while (tamanho <= 0) {
            System.out.print("Digite o tamanho da grade (ex: 100 para 100x100): ");
            if (scanner.hasNextInt()) {
                tamanho = scanner.nextInt();
            } else {
                System.out.println("Entrada inválida. Tente novamente.");
                scanner.next(); // Limpa o buffer
            }
        }
        
        int iteracoes = 0;
        while (iteracoes <= 0) {
            System.out.print("Digite o número de iterações/gerações a simular (ex: 1000): ");
            if (scanner.hasNextInt()) {
                iteracoes = scanner.nextInt();
            } else {
                System.out.println("Entrada inválida. Tente novamente.");
                scanner.next(); // Limpa o buffer
            }
        }
        
        // Fecha o scanner após obter todas as entradas
        scanner.close(); 
        
        System.out.printf("\nIniciando simulação de %dx%d por %d iterações...\n", tamanho, tamanho, iteracoes);
        
        JogoDaVidaSequencial jogo = new JogoDaVidaSequencial(tamanho, tamanho);
        
        // Medição de Tempo (Requisito: comparar tempos)
        long startTime = System.nanoTime();
        
        for (int i = 0; i < iteracoes; i++) {
            jogo.proximaGeracao();
          
        }
        
        long endTime = System.nanoTime();
        double tempoSegundos = (endTime - startTime) / 1_000_000_000.0;
        
        System.out.println("\n--- RESULTADO SEQUENCIAL ---");
        System.out.printf("Tamanho da Grade: %dx%d\n", tamanho, tamanho);
        System.out.printf("Número de Iterações: %d\n", iteracoes);
        System.out.printf("**Tempo Sequencial (TS): %.4f segundos**\n", tempoSegundos);
    }
}