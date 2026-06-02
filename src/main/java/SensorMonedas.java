// Librerías MQTT utilizadas para la conexión con Mosquitto
import org.eclipse.paho.client.mqttv3.MqttClient;
import org.eclipse.paho.client.mqttv3.MqttConnectOptions;
import org.eclipse.paho.client.mqttv3.MqttMessage;

// Librerías utilizadas para realizar solicitudes HTTP y leer respuestas
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

// Librería para codificación UTF-8
import java.nio.charset.StandardCharsets;

// Clase principal SensorMonedas
public class SensorMonedas {

    // Dirección del broker MQTT Mosquitto ejecutándose localmente
    private static final String BROKER = "tcp://localhost:1883";

    // Tópico MQTT utilizado para publicar Bitcoin
    private static final String TOPICO_BTC = "cripto/precios/btc";

    // Tópico MQTT utilizado para publicar Solana
    private static final String TOPICO_SOL = "cripto/precios/sol";

    // Método principal del programa
    public static void main(String[] args) {

        try {

            // Creación del cliente MQTT
            MqttClient cliente = new MqttClient(BROKER, "SensorMonedasJava");

            // Configuración de opciones de conexión MQTT
            MqttConnectOptions opciones = new MqttConnectOptions();

            // Se inicia una sesión limpia cada vez que el programa se ejecuta
            opciones.setCleanSession(true);

            // Conexión del cliente MQTT al broker Mosquitto
            cliente.connect(opciones);

            System.out.println("SensorMonedas conectado a Mosquitto");

            // Ciclo infinito para consultar y publicar precios continuamente
            while (true) {

                // Consulta del precio de Bitcoin desde Binance
                String precioBTC = obtenerPrecioBinance("BTCUSDT");

                // Consulta del precio de Solana desde Binance
                String precioSOL = obtenerPrecioBinance("SOLUSDT");

                // Publicación del precio de Bitcoin en MQTT
                publicar(cliente, TOPICO_BTC, precioBTC);

                // Publicación del precio de Solana en MQTT
                publicar(cliente, TOPICO_SOL, precioSOL);

                // Impresión de resultados en consola
                System.out.println("BTC publicado: " + precioBTC);
                System.out.println("SOL publicado: " + precioSOL);
                System.out.println("------------------------");

                // Espera de 10 segundos antes de una nueva consulta
                Thread.sleep(10000);
            }

        } catch (Exception e) {

            // Manejo de errores generales
            System.out.println("Error en SensorMonedas:");
            e.printStackTrace();
        }
    }

    // Método encargado de consultar el precio de una criptomoneda en Binance
    private static String obtenerPrecioBinance(String simbolo) throws Exception {

        // Construcción de la URL de consulta a Binance
        String urlApi = "https://api.binance.com/api/v3/ticker/price?symbol=" + simbolo;

        // Creación del objeto URL
        URL url = new URL(urlApi);

        // Apertura de conexión HTTP
        HttpURLConnection conexion = (HttpURLConnection) url.openConnection();

        // Definición del método GET para solicitar información
        conexion.setRequestMethod("GET");

        // Lectura de la respuesta enviada por Binance
        BufferedReader lector = new BufferedReader(
                new InputStreamReader(conexion.getInputStream(), StandardCharsets.UTF_8)
        );

        // Lectura de la respuesta JSON completa
        String respuesta = lector.readLine();

        // Cierre del lector
        lector.close();

        // Búsqueda de la posición donde inicia el campo "price"
        int inicio = respuesta.indexOf("\"price\":\"") + 9;

        // Búsqueda de la posición final del precio
        int fin = respuesta.indexOf("\"", inicio);

        // Extracción únicamente del valor del precio
        return respuesta.substring(inicio, fin);
    }

    //Método encargado de publicar mensajes MQTT
    private static void publicar(MqttClient cliente, String topico, String mensaje) throws Exception {

        // Conversión del mensaje a bytes UTF-8
        MqttMessage mqttMessage = new MqttMessage(mensaje.getBytes(StandardCharsets.UTF_8));

        // Configuración QoS 1:
        // el mensaje se entrega al menos una vez
        mqttMessage.setQos(1);

        // Publicación del mensaje en el tópico correspondiente
        cliente.publish(topico, mqttMessage);
    }
}