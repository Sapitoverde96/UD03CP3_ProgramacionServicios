import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.*;

public class ClienteMetricasUDP {
    final public static String DIRECCION = "localhost";
    final public static int PUERTO = 7070;
    final public static int KIBIBYTE = 1024;

    static void main() {
        try (DatagramSocket socket = new DatagramSocket(); BufferedReader teclado = new BufferedReader(new InputStreamReader(System.in))) {
            InetAddress direccionServidor = InetAddress.getByName(DIRECCION);
            byte[] bufferReceptor = new byte[KIBIBYTE];
            IO.println("Cliente UDP de métricas. Servidor: %s:%s".formatted(direccionServidor, PUERTO));
            IO.println("Comandos: TIME, RAM, PING, SALIR.");

            String linea;
            do  {
                IO.print("Comando> ");
                if ((linea = teclado.readLine()) != null && !linea.equalsIgnoreCase("SALIR")) {
                    byte[] bufferEmisor = linea.toUpperCase().getBytes();
                    DatagramPacket paqueteEmisor = new DatagramPacket(
                            bufferEmisor,
                            bufferEmisor.length,
                            direccionServidor,
                            PUERTO);
                    socket.send(paqueteEmisor);

                    try {
                        socket.setSoTimeout(3000);
                        DatagramPacket paqueteReceptor = new DatagramPacket(bufferReceptor, bufferReceptor.length);
                        socket.receive(paqueteReceptor);
                        String respuesta = new String(paqueteReceptor.getData(), 0, paqueteReceptor.getLength());
                        IO.println("Respuesta: %s".formatted(respuesta));
                    } catch (SocketTimeoutException exception) {
                        IO.println("Error: Se ha superado el límite de tiempo para esta petición");
                    }
                }
            } while (linea != null && !linea.equalsIgnoreCase("SALIR"));
        } catch (SocketException exception) {
            IO.println("Error de socket: %s".formatted(exception.getMessage()));
        } catch (IOException exception) {
            IO.println("Error de escritura/lectura: %s".formatted(exception.getMessage()));
        } catch (IllegalStateException exception) {
            IO.println("Puerto fuera de rango: %s".formatted(exception.getMessage()));
        }
    }
}