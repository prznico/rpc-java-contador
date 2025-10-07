import org.apache.xmlrpc.client.XmlRpcClient;
import org.apache.xmlrpc.client.XmlRpcClientConfigImpl;
import org.apache.xmlrpc.XmlRpcException;

import java.net.URL;
import java.net.MalformedURLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Scanner;

public class ClienteContador {
    private static XmlRpcClient client;
    private static String idCliente;
    private static List<Integer> valoresObtenidos = new ArrayList<>();
    private static Random random = new Random();
    private static int intentosFallidos = 0;
    private static final int MAX_INTENTOS_FALLIDOS = 10;

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        
        try {
            // Configurar cliente
            configurarCliente(scanner);
            
            // Generar ID único para el cliente
            idCliente = generarIdCliente();
            System.out.println("✓ Identificador único: " + idCliente);
            System.out.println("✓ Iniciando proceso de incremento...\n");

            // Ciclo principal
            ejecutarCicloPrincipal();

        } catch (Exception e) {
            System.err.println("\n✗ ERROR INESPERADO EN EL CLIENTE:");
            e.printStackTrace();
        } finally {
            scanner.close();
        }
    }

    private static void configurarCliente(Scanner scanner) throws MalformedURLException {
        System.out.println("════════════════════════════════════════");
        System.out.println("    CLIENTE CONTADOR DISTRIBUIDO RPC");
        System.out.println("════════════════════════════════════════");
        System.out.println("Usando librerías XML-RPC 3.1.3\n");
        
        System.out.print("¿Conectar a servidor remoto? (s/n): ");
        String respuesta = scanner.nextLine().trim().toLowerCase();

        String urlServidor;
        if (respuesta.equals("s")) {
            System.out.print("IP del servidor: ");
            String ip = scanner.nextLine().trim();
            System.out.print("Puerto (8080): ");
            String puertoStr = scanner.nextLine().trim();
            int puerto = puertoStr.isEmpty() ? 8080 : Integer.parseInt(puertoStr);
            urlServidor = "http://" + ip + ":" + puerto + "/";
        } else {
            urlServidor = "http://localhost:8080/";
        }

        System.out.println("Conectando a: " + urlServidor);

        XmlRpcClientConfigImpl config = new XmlRpcClientConfigImpl();
        config.setServerURL(new URL(urlServidor));
        config.setConnectionTimeout(3000);
        config.setReplyTimeout(3000);

        client = new XmlRpcClient();
        client.setConfig(config);
    }

    private static String generarIdCliente() {
        String hostname = "localhost";
        try {
            hostname = java.net.InetAddress.getLocalHost().getHostName();
        } catch (Exception e) {
            // Usar localhost por defecto
        }
        return hostname + "-" + (random.nextInt(9000) + 1000);
    }

    private static void ejecutarCicloPrincipal() {
        while (intentosFallidos < MAX_INTENTOS_FALLIDOS) {
            try {
                // Verificar si el servidor está activo
                Boolean servidorActivo = (Boolean) client.execute("Contador.estaActivo", new Object[]{});
                
                if (!servidorActivo) {
                    System.out.println("⚑ El servidor ha finalizado. Contador alcanzó el límite.");
                    break;
                }
                
                // Intentar incrementar el contador
                System.out.println("→ Enviando petición de incremento...");
                Integer resultado = (Integer) client.execute("Contador.incrementar", new Object[]{idCliente});
                
                // Procesar respuesta
                switch (resultado) {
                    case -1:
                        System.out.println("✗ Servidor inactivo. Finalizando cliente...");
                        intentosFallidos = MAX_INTENTOS_FALLIDOS;
                        break;
                    case -2:
                        System.out.println("⏳ Petición rechazada: debe esperar turno (no consecutivo)");
                        intentosFallidos++;
                        esperarReintento();
                        break;
                    case -3:
                        System.out.println("⏳ Distribución justa: esperando turno equitativo");
                        intentosFallidos++;
                        esperarReintento();
                        break;
                    default:
                        if (resultado > 0) {
                            valoresObtenidos.add(resultado);
                            intentosFallidos = 0; // Resetear contador de fallos
                            System.out.println("✓ Valor obtenido: " + resultado);
                            
                            if (resultado >= 100) {
                                System.out.println("⚑ Contador finalizado. Valor máximo alcanzado.");
                                return;
                            }
                        }
                        break;
                }
                
                // Pausa entre peticiones exitosas
                if (resultado > 0) {
                    Thread.sleep(800 + random.nextInt(400));
                }
                
            } catch (XmlRpcException e) {
                System.err.println("✗ Error RPC: " + e.getMessage());
                intentosFallidos++;
                esperarReintento();
            } catch (Exception e) {
                System.err.println("✗ Error: " + e.getMessage());
                intentosFallidos++;
                esperarReintento();
            }
        }
        
        if (intentosFallidos >= MAX_INTENTOS_FALLIDOS) {
            System.out.println("\n⚑ Demasiados intentos fallidos. Finalizando cliente...");
        }
        
        mostrarResumen();
    }

    private static void esperarReintento() {
        try {
            int tiempoEspera = 1000 + random.nextInt(2000);
            System.out.println("Reintentando en " + tiempoEspera + "ms...");
            Thread.sleep(tiempoEspera);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private static void mostrarResumen() {
        System.out.println("\n════════════════════════════════════════");
        System.out.println("           RESUMEN FINAL - " + idCliente);
        System.out.println("════════════════════════════════════════");
        System.out.println("Total de valores obtenidos: " + valoresObtenidos.size());
        System.out.println("Valores obtenidos: " + valoresObtenidos);
        
        if (!valoresObtenidos.isEmpty()) {
            System.out.println("Primer valor: " + valoresObtenidos.get(0));
            System.out.println("Último valor: " + valoresObtenidos.get(valoresObtenidos.size() - 1));
            System.out.println("Contribución: " + valoresObtenidos.size() + "/100");
        }
        
        try {
            // Obtener estadísticas finales del servidor
            String estadisticas = (String) client.execute("Contador.obtenerEstadisticas", new Object[]{});
            System.out.println("\n" + estadisticas);
        } catch (Exception e) {
            System.out.println("No se pudieron obtener estadísticas del servidor: " + e.getMessage());
        }
    }
}