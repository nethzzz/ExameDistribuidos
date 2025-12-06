import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.UnicastRemoteObject;
import java.util.Scanner;

// 2. Implementação da Interface Remota
public class Worker extends UnicastRemoteObject implements WorkerInterface {

    private final int colunas; 
    private final int linhas;  

    
    public Worker(int linhas, int colunas) throws RemoteException {
        this.linhas = linhas;
        this.colunas = colunas;
    }

    /**
     * O método remoto principal chamado pelo Mestre.
     * @param subGrade - O Mestre envia a sub-matriz para o Worker.
     * @param offset - O Worker precisa saber onde essa sub-matriz se encaixa na grade original para calcular as bordas.
     */
    @Override
    public int[][] calcularProximaGeracao(int[][] subGrade, int offset) throws RemoteException {
        
        // A subGrade enviada é a que o Mestre quer calcular.
        int subLinhas = subGrade.length;
        int subColunas = subGrade[0].length;
        int[][] proximaSubGrade = new int[subLinhas][subColunas];

        
        for (int i = 0; i < subLinhas; i++) {
            for (int j = 0; j < subColunas; j++) {
                
                // O vizinho agora usa a linha 'i + offset' para verificar as bordas da matriz total.
                int vizinhosVivos = contarVizinhosVivos(subGrade, i, j, i + offset, offset);
                int estadoAtual = subGrade[i][j];

                // --- Regras do Jogo da Vida ---
                if (estadoAtual == 1) { // VIVA
                    proximaSubGrade[i][j] = (vizinhosVivos == 2 || vizinhosVivos == 3) ? 1 : 0;
                } else { // MORTA
                    proximaSubGrade[i][j] = (vizinhosVivos == 3) ? 1 : 0;
                }
            }
        }
        return proximaSubGrade;
    }

    // Adaptado para usar a subGrade, mas checando as bordas globais usando o offset
    private int contarVizinhosVivos(int[][] subGrade, int linha, int coluna, int linhaGlobal, int offset) {
        int contagem = 0;
        
        for (int i = -1; i <= 1; i++) {
            for (int j = -1; j <= 1; j++) {
                if (i == 0 && j == 0) continue; 
                
                int vizinhoLinha = linhaGlobal + i; // Linha na matriz total
                int vizinhoColuna = coluna + j;
                
                // Trata as Bordas da Matriz TOTAL (usa this.linhas e this.colunas)
                if (vizinhoLinha >= 0 && vizinhoLinha < this.linhas && 
                    vizinhoColuna >= 0 && vizinhoColuna < this.colunas) {
                    
                    if (vizinhoLinha >= offset && vizinhoLinha < offset + subGrade.length) {
                        // Se o vizinho estiver dentro da subGrade que o Worker possui
                         contagem += subGrade[linha + i][coluna + j]; 
                    } 
                    // Se o vizinho estiver fora, assumimos que está morto (ou o mestre gerencia isso)
                }
            }
        }
        return contagem;
    }


    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        String host = "localhost"; // Assume que o Mestre está em localhost
        int port = 1099; // Porta padrão do RMI
        
        System.out.println("### Jogo da Vida - Cliente RMI (Worker) ###");
        System.out.print("Digite um nome único para este Worker (ex: Worker1): ");
        String workerName = scanner.nextLine();
        
        System.out.print("Digite o tamanho total de linhas da grade (ex: 400): ");
        int totalLinhas = scanner.nextInt();
        System.out.print("Digite o tamanho total de colunas da grade (ex: 400): ");
        int totalColunas = scanner.nextInt();
        
        scanner.close();

        try {
            // Cria a instância do objeto Worker
            Worker worker = new Worker(totalLinhas, totalColunas);
            
            // Registra o objeto no Registry do RMI
            Registry registry = LocateRegistry.getRegistry(host, port);
            registry.rebind(workerName, worker);
            
            System.out.println("\nWorker '" + workerName + "' pronto e aguardando tarefas do Mestre em rmi://" + host + ":" + port + "/" + workerName);
            
        } catch (Exception e) {
            System.err.println("Erro no Worker: " + e.toString());
            e.printStackTrace();
        }
    }
}