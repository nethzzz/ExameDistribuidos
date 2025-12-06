import java.rmi.Remote;
import java.rmi.RemoteException;

// 1. Interface Remota
// Define os métodos que o Servidor (Mestre) pode chamar no Cliente (Worker).
public interface WorkerInterface extends Remote {
    
    /**
     * O Mestre envia a porção da grade (junto com bordas, se necessário) para o Worker calcular.
     * @param subGrade A porção da matriz que o worker deve calcular.
     * @param startRow A linha de início da subGrade original.
     * @return A subGrade com os novos estados calculados.
     * @throws RemoteException
     */
    int[][] calcularProximaGeracao(int[][] subGrade, int startRow) throws RemoteException;
}