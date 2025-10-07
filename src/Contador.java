public class Contador {
    private static int contador = 0;
    private static boolean activo = true;
    private static String ultimoCliente = "";
    private static int totalLlamadas = 0;
    private static int[] contadorPorCliente = new int[100];
    private static String[] clientesRegistrados = new String[100];
    private static int totalClientes = 0;
    
    public synchronized int incrementar(String idCliente) {
        totalLlamadas++;
        System.out.println("\n════════════════════════════════════════");
        System.out.println("LLAMADA #" + totalLlamadas + " - Cliente: " + idCliente);
        
        int indexCliente = registrarCliente(idCliente);
        
        if (!activo) {
            System.out.println("✗ Servidor inactivo. Contador finalizado.");
            return -1;
        }
        
        if (idCliente.equals(ultimoCliente)) {
            System.out.println("✗ Cliente " + idCliente + " rechazado: petición consecutiva");
            return -2;
        }
        
        if (contador >= 100) {
            System.out.println("✓ Contador alcanzó el límite (100). Deteniendo servidor...");
            activo = false;
            return contador;
        }
        
        if (!esTurnoJusto(indexCliente)) {
            System.out.println("⏳ Distribuyendo turnos: cliente " + idCliente + " debe esperar");
            return -3;
        }
        
        contador++;
        contadorPorCliente[indexCliente]++;
        ultimoCliente = idCliente;
        
        System.out.println("✓ Contador incrementado: " + (contador - 1) + " → " + contador);
        System.out.println("✓ Cliente atendido: " + idCliente);
        System.out.println("✓ Turnos de este cliente: " + contadorPorCliente[indexCliente]);
        System.out.println("════════════════════════════════════════");
        
        return contador;
    }
    
    private synchronized int registrarCliente(String idCliente) {
        for (int i = 0; i < totalClientes; i++) {
            if (clientesRegistrados[i].equals(idCliente)) {
                return i;
            }
        }
        clientesRegistrados[totalClientes] = idCliente;
        contadorPorCliente[totalClientes] = 0;
        System.out.println("✓ Nuevo cliente registrado: " + idCliente);
        return totalClientes++;
    }
    
    private synchronized boolean esTurnoJusto(int indexCliente) {
        if (totalClientes <= 1) return true;
        int promedio = totalLlamadas / totalClientes;
        int turnosEsteCliente = contadorPorCliente[indexCliente];
        return turnosEsteCliente <= promedio + 1;
    }
    
    public synchronized boolean estaActivo() {
        return activo && contador < 100;
    }
    
    public synchronized String obtenerEstadisticas() {
        StringBuilder stats = new StringBuilder();
        stats.append("════════════════════════════════════════\n");
        stats.append("       ESTADÍSTICAS DEL SERVIDOR\n");
        stats.append("════════════════════════════════════════\n");
        stats.append("Contador actual: ").append(contador).append("\n");
        stats.append("Total de llamadas: ").append(totalLlamadas).append("\n");
        stats.append("Total de clientes: ").append(totalClientes).append("\n");
        stats.append("Último cliente atendido: ").append(ultimoCliente).append("\n");
        stats.append("Servidor activo: ").append(activo).append("\n\n");
        stats.append("DISTRIBUCIÓN POR CLIENTE:\n");
        
        for (int i = 0; i < totalClientes; i++) {
            stats.append("  ").append(clientesRegistrados[i])
                 .append(": ").append(contadorPorCliente[i])
                 .append(" turnos\n");
        }
        stats.append("════════════════════════════════════════");
        
        return stats.toString();
    }
}