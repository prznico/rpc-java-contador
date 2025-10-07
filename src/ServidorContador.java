import org.apache.xmlrpc.server.PropertyHandlerMapping;
import org.apache.xmlrpc.server.XmlRpcServer;
import org.apache.xmlrpc.webserver.WebServer;

public class ServidorContador {
    public static void main(String[] args) {
        try {
            int puerto = 8080;
            
            System.out.println("════════════════════════════════════════");
            System.out.println("    SERVIDOR CONTADOR DISTRIBUIDO RPC");
            System.out.println("════════════════════════════════════════");
            System.out.println("Iniciando servidor en el puerto " + puerto + "...");

            WebServer webServer = new WebServer(puerto);
            XmlRpcServer xmlRpcServer = webServer.getXmlRpcServer();

            PropertyHandlerMapping phm = new PropertyHandlerMapping();
            phm.addHandler("Contador", Contador.class);
            xmlRpcServer.setHandlerMapping(phm);

            webServer.start();

            System.out.println("✓ Servidor XML-RPC iniciado correctamente");
            System.out.println("✓ Esperando peticiones de clientes...");
            System.out.println("✓ URL: http://localhost:" + puerto + "/");
            System.out.println("════════════════════════════════════════");

        } catch (Exception e) {
            System.err.println("\n✗ ERROR AL INICIAR EL SERVIDOR:");
            e.printStackTrace();
        }
    }
}