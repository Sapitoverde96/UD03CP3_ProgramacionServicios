import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.time.LocalDateTime;

public class ServidorMetricasUDP {
    final public static int PUERTO = 7070;
    final public static int KIBIBYTE = 1024;
    final public static int MEGABYTE = 1024 * KIBIBYTE;

    static void main() {
        try (DatagramSocket socket = new DatagramSocket(PUERTO)) {
            IO.println("Servidor UDP de métricas escuchando en el puerto 7070");
            byte[] bufferReceptor = new byte[KIBIBYTE];

            while (true) {
                DatagramPacket paqueteReceptor = new DatagramPacket(bufferReceptor, bufferReceptor.length);
                socket.receive(paqueteReceptor);

                String peticion = new String(paqueteReceptor.getData(), 0, paqueteReceptor.getLength());
                IO.println("Petición de %s:%s -> %s".formatted(paqueteReceptor.getAddress(), paqueteReceptor.getPort(), peticion));

                String respuesta;
                switch (peticion) {
                    case "TIME" -> respuesta = LocalDateTime.now().toString();
                    case "RAM"  -> respuesta = String.format("RAM: Libre = %s MB (%s bytes); Instalada = %s MB (%s bytes); Máxima = %s MB (%s bytes)",
                            Runtime.getRuntime().freeMemory() / MEGABYTE,
                            Runtime.getRuntime().freeMemory(),
                            Runtime.getRuntime().totalMemory() / MEGABYTE,
                            Runtime.getRuntime().totalMemory(),
                            Runtime.getRuntime().maxMemory() / MEGABYTE,
                            Runtime.getRuntime().maxMemory());
                    case "PING" -> respuesta = "PONG";
                    default     -> respuesta = "ERROR: COMANDO DESCONOCIDO";
                }

                byte[] bufferEmisor = respuesta.getBytes();
                DatagramPacket paqueteEmisor = new DatagramPacket(
                        bufferEmisor,
                        bufferEmisor.length,
                        paqueteReceptor.getAddress(),
                        paqueteReceptor.getPort());
                socket.send(paqueteEmisor);
            }
        } catch (Exception excepcion) {
            IO.println("Ha ocurrido un error: %s".formatted(excepcion.getMessage()));
        }
    }
}