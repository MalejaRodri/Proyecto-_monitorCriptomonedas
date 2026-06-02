// Librerías MQTT utilizadas para conectarse al broker Mosquitto
// y publicar mensajes MQTT.
import org.eclipse.paho.client.mqttv3.*;

// Librería utilizada para codificación UTF-8.
import java.nio.charset.StandardCharsets;

// Librería utilizada para leer datos desde consola.
import java.util.Scanner;

// Clase principal Configurador.
public class Configurador {

    // Dirección del broker MQTT Mosquitto ejecutándose localmente.
    private static final String BROKER = "tcp://localhost:1883";

    // Tópico MQTT utilizado para enviar configuraciones al monitor.
    private static final String TOPICO_CONFIG = "cripto/config/monitor01";

    // Método principal del programa.
    public static void main(String[] args) {

        try {

            // Creación del cliente MQTT llamado ConfiguradorJava.
            MqttClient cliente = new MqttClient(BROKER, "ConfiguradorJava");

            // Conexión del cliente MQTT al broker Mosquitto.
            cliente.connect();

            // Objeto Scanner utilizado para leer información ingresada por el usuario.
            Scanner scanner = new Scanner(System.in);

            System.out.println("Configurador conectado");

            // Ciclo infinito para permitir enviar configuraciones continuamente.
            while (true) {

                // Solicita al usuario el límite para Bitcoin.
                System.out.print("Ingrese limite BTC: ");
                String limiteBTC = scanner.nextLine();

                // Solicita al usuario el límite para Solana.
                System.out.print("Ingrese limite SOL: ");
                String limiteSOL = scanner.nextLine();

                // Construcción manual del mensaje JSON de configuración.
                String json = "{"
                        + "\"limiteBTC\":" + limiteBTC + ","
                        + "\"limiteSOL\":" + limiteSOL
                        + "}";

                // Creación del mensaje MQTT utilizando el JSON generado.
                MqttMessage mensaje = new MqttMessage(
                        json.getBytes(StandardCharsets.UTF_8)
                );

                // Configuración QoS 2:
                // garantiza que el mensaje llegue exactamente una vez.
                mensaje.setQos(2);

                // Publicación del mensaje MQTT en el tópico de configuración.
                cliente.publish(TOPICO_CONFIG, mensaje);

                // Impresión en consola de la configuración enviada.
                System.out.println("Configuracion enviada:");
                System.out.println(json);
            }

        } catch (Exception e) {

            // Manejo de errores generales.
            System.out.println("Error en Configurador");
            e.printStackTrace();
        }
    }
}