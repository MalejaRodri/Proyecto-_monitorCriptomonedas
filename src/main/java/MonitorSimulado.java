// Se importa la librería Paho MQTT.
// Esta librería permite que la aplicación se conecte al broker Mosquitto,
// se suscriba a tópicos y reciba mensajes MQTT.
import org.eclipse.paho.client.mqttv3.*;

// Clase principal que simula el comportamiento del monitor físico.
public class MonitorSimulado {

    // Dirección del broker MQTT Mosquitto ejecutándose localmente.
    private static final String BROKER = "tcp://localhost:1883";

    // Variables utilizadas para guardar el precio anterior de cada criptomoneda.
    // Esto permite comparar si el precio subió, bajó o se mantuvo estable.
    private static double precioAnteriorBTC = 0;
    private static double precioAnteriorSOL = 0;

    // Límites iniciales configurados para Bitcoin y Solana.
    // Estos valores pueden ser actualizados mediante el tópico de configuración.
    private static double limiteBTC = 105000;
    private static double limiteSOL = 200;

    // Método principal del programa.
    public static void main(String[] args) {

        try {

            // Creación del cliente MQTT que representa al monitor simulado.
            MqttClient cliente = new MqttClient(BROKER, "MonitorSimuladoJava");

            // Se define un callback.
            // El callback se ejecuta automáticamente cuando ocurre un evento MQTT,
            // por ejemplo, cuando llega un mensaje nuevo.
            cliente.setCallback(new MqttCallback() {

                // Método que se ejecuta si se pierde la conexión con el broker MQTT.
                @Override
                public void connectionLost(Throwable cause) {
                    System.out.println("Conexion perdida");
                }

                // Método que se ejecuta cada vez que llega un mensaje MQTT.
                @Override
                public void messageArrived(String topic, MqttMessage message) {

                    // Se convierte el mensaje recibido a texto.
                    String mensaje = new String(message.getPayload());

                    // Si el mensaje llega por el tópico de Bitcoin.
                    if (topic.equals("cripto/precios/btc")) {

                        // Se convierte el precio recibido de texto a número decimal.
                        double precioActual = Double.parseDouble(mensaje);

                        // Se procesa el precio para determinar si subió, bajó o se mantuvo.
                        procesarPrecio(
                                "BTC",
                                precioActual,
                                precioAnteriorBTC,
                                limiteBTC
                        );

                        // Se actualiza el precio anterior de Bitcoin.
                        precioAnteriorBTC = precioActual;
                    }

                    // Si el mensaje llega por el tópico de Solana.
                    if (topic.equals("cripto/precios/sol")) {

                        // Se convierte el precio recibido de texto a número decimal.
                        double precioActual = Double.parseDouble(mensaje);

                        // Se procesa el precio para determinar si subió, bajó o se mantuvo.
                        procesarPrecio(
                                "SOL",
                                precioActual,
                                precioAnteriorSOL,
                                limiteSOL
                        );

                        // Se actualiza el precio anterior de Solana.
                        precioAnteriorSOL = precioActual;
                    }

                    // Si el mensaje llega por el tópico de configuración.
                    if (topic.equals("cripto/config/monitor01")) {

                        System.out.println();
                        System.out.println("===== NUEVA CONFIGURACION =====");
                        System.out.println(mensaje);

                        try {

                            // Se busca dentro del mensaje JSON el valor de limiteBTC.
                            int inicioBTC = mensaje.indexOf("limiteBTC") + 12;
                            int finBTC = mensaje.indexOf(",", inicioBTC);

                            // Se extrae y actualiza el nuevo límite de Bitcoin.
                            limiteBTC = Double.parseDouble(
                                    mensaje.substring(inicioBTC, finBTC)
                            );

                            // Se busca dentro del mensaje JSON el valor de limiteSOL.
                            int inicioSOL = mensaje.indexOf("limiteSOL") + 12;
                            int finSOL = mensaje.indexOf("}", inicioSOL);

                            // Se extrae y actualiza el nuevo límite de Solana.
                            limiteSOL = Double.parseDouble(
                                    mensaje.substring(inicioSOL, finSOL)
                            );

                            // Se muestran en consola los nuevos límites configurados.
                            System.out.println("Nuevo limite BTC: " + limiteBTC);
                            System.out.println("Nuevo limite SOL: " + limiteSOL);

                        } catch (Exception e) {

                            // Mensaje de error si la configuración recibida no puede leerse.
                            System.out.println("Error leyendo configuracion");
                        }

                        System.out.println("================================");
                    }
                }

                // Método requerido por la interfaz MQTT.
                // En este caso no se usa porque el monitor principalmente recibe mensajes.
                @Override
                public void deliveryComplete(IMqttDeliveryToken token) {
                }
            });

            // Conexión del monitor simulado al broker Mosquitto.
            cliente.connect();

            // Suscripción al tópico donde se publican los precios de Bitcoin.
            cliente.subscribe("cripto/precios/btc", 1);

            // Suscripción al tópico donde se publican los precios de Solana.
            cliente.subscribe("cripto/precios/sol", 1);

            // Suscripción al tópico de configuración del monitor.
            cliente.subscribe("cripto/config/monitor01", 2);

            System.out.println("Monitor simulado conectado");
            System.out.println("Esperando precios...");

        } catch (Exception e) {

            // Manejo de errores generales del programa.
            System.out.println("Error en MonitorSimulado:");
            e.printStackTrace();
        }
    }

    // Método encargado de procesar el precio recibido.
    // Compara el precio actual con el precio anterior y simula la respuesta del sistema físico.
    private static void procesarPrecio(
            String moneda,
            double actual,
            double anterior,
            double limite
    ) {

        System.out.println();
        System.out.println("====== OLED SIMULADA ======");

        // Simulación de la información que se mostraría en la pantalla OLED.
        System.out.println(moneda + ": " + actual);

        // Si no existe un precio anterior, significa que es el primer dato recibido.
        if (anterior == 0) {

            System.out.println("Primer dato recibido");

        } else if (actual > anterior) {

            // Si el precio actual es mayor al anterior, se simula LED verde.
            System.out.println("LED VERDE -> precio subio");

        } else if (actual < anterior) {

            // Si el precio actual es menor al anterior, se simula LED rojo.
            System.out.println("LED ROJO -> precio bajo");

        } else {

            // Si el precio no cambia, se simula LED blanco.
            System.out.println("LED BLANCO -> precio estable");
        }

        // Activación simulada del buzzer.
        // En este caso se activa cuando el precio disminuye.
        if (anterior != 0 && actual < anterior) {

            System.out.println("BUZZER ACTIVADO -> precio bajo");

        } else {

            System.out.println("BUZZER APAGADO");
        }

        System.out.println("===========================");
    }
}