#include <WiFi.h>
#include <PubSubClient.h>
 
#include <Wire.h>
#include <Adafruit_GFX.h>
#include <Adafruit_SSD1306.h>
 
// ==========================
// CONFIG OLED
// ==========================
 
#define SCREEN_WIDTH 128
#define SCREEN_HEIGHT 64
 
Adafruit_SSD1306 display(SCREEN_WIDTH, SCREEN_HEIGHT, &Wire, -1);
 
// ==========================
// WIFI
// ==========================
 
const char* ssid = "Maria iphone";
const char* password = "holacomoestas";
 
// ==========================
// MQTT
// ==========================
 
const char* mqtt_server = "172.20.10.8";
 
WiFiClient espClient;
PubSubClient client(espClient);
 
// ==========================
// BOTON
// ==========================
 
#define BTN1 0
 
// ==========================
// LEDS
// ==========================
 
#define LED_ROJO   17
#define LED_BLANCO 18
#define LED_VERDE  19
#define BUZZER 16
 
// ==========================
// VARIABLES
// ==========================
 
float btcPrice = 0;
float btcAnterior = 0;
 
float ethPrice = 0;
float ethAnterior = 0;
 
int monedaActual = 0;
 
// ==========================
// FUNCION DISPLAY
// ==========================
 
void mostrarPantalla()
{
    display.clearDisplay();
 
    display.setTextColor(WHITE);
 
    // TITULO
    display.setTextSize(2);
    display.setCursor(0, 0);
 
    if(monedaActual == 0)
    {
        display.println("BITCOIN");
 
        display.setTextSize(1);
 
        display.print("$ ");
        display.println(btcPrice, 2);
 
        display.println("");
 
        if(btcPrice > btcAnterior)
        {
            display.println("SUBIO");
        }
        else if(btcPrice == btcAnterior)
        {
            display.println("IGUAL");
        }
        else
        {
            display.println("BAJO");
        }
 
    }
    else
    {
        display.println("SOLANA");
 
        display.setTextSize(1);
 
        display.print("$ ");
        display.println(ethPrice, 2);
 
        display.println("");
 
        if(ethPrice > ethAnterior)
        {
            display.println("SUBIO");
        }
        else if(ethPrice == ethAnterior)
        {
            display.println("IGUAL");
        }
        else
        {
            display.println("BAJO");
        }

    }
 
    display.setTextSize(1);
 
    display.println("");
    display.println("MQTT OK");
 
    display.display();
}
 
// ==========================
// WIFI
// ==========================
 
void setup_wifi()
{
    display.clearDisplay();
 
    display.setTextSize(1);
    display.setCursor(0, 0);
 
    display.println("Conectando WiFi...");
    display.display();
 
    WiFi.begin(ssid, password);
 
    while (WiFi.status() != WL_CONNECTED)
    {
        delay(500);
    }
 
    display.clearDisplay();
 
    display.setCursor(0, 0);
    display.println("WiFi OK");
    display.display();
 
    delay(1000);
}
 
// ==========================
// CALLBACK MQTT
// ==========================
 
 void callback(char* topic, byte* payload, unsigned int length)
{
    String mensaje = "";
 
    for (int i = 0; i < length; i++)
    {
        mensaje += (char)payload[i];
    }
 
    Serial.print(topic);
    Serial.print(": ");
    Serial.println(mensaje);
 
    // ==========================
    // BTC
    // ==========================
 
    if(String(topic) == "cripto/precios/btc")
    {
        btcAnterior = btcPrice;
 
        btcPrice = mensaje.toFloat();
 
        // SOLO CONTROLAR LEDS SI BTC ESTA SELECCIONADO
 
        if(monedaActual == 0)
        {
            digitalWrite(LED_ROJO, LOW);
            digitalWrite(LED_BLANCO, LOW);
            digitalWrite(LED_VERDE, LOW);
 
            if(btcPrice > btcAnterior)
            {
                digitalWrite(LED_VERDE, HIGH);
            }
            else if(btcPrice == btcAnterior)
            {
                digitalWrite(LED_BLANCO, HIGH);
            }
            else
            {
                digitalWrite(LED_ROJO, HIGH);
                

            }
        }
    }
 
    // ==========================
    // ETH
    // ==========================
 
    if(String(topic) == "cripto/precios/sol")
    {
        ethAnterior = ethPrice;
 
        ethPrice = mensaje.toFloat();
 
        // SOLO CONTROLAR LEDS SI ETH ESTA SELECCIONADO
 
        if(monedaActual == 1)
        {
            digitalWrite(LED_ROJO, LOW);
            digitalWrite(LED_BLANCO, LOW);
            digitalWrite(LED_VERDE, LOW);
 
            if(ethPrice > ethAnterior)
            {
                digitalWrite(LED_VERDE, HIGH);
            }
            else if(ethPrice == ethAnterior)
            {
                digitalWrite(LED_BLANCO, HIGH);
            }
            else
            {
                digitalWrite(LED_ROJO, HIGH);
            }
        }
    }
 
    mostrarPantalla();
}
// ==========================
// MQTT RECONNECT
// ==========================
 
void reconnect()
{
    while (!client.connected())
    {
        display.clearDisplay();
 
        display.setCursor(0, 0);
        display.setTextSize(1);
 
        display.println("Conectando MQTT...");
        display.display();
 
        if (client.connect("ESP32_CLIENT_01"))
        {
            client.subscribe("cripto/precios/btc");
            client.subscribe("cripto/precios/sol");
 
            display.clearDisplay();
 
            display.setCursor(0, 0);
            display.println("MQTT OK");
            display.display();
 
            delay(1000);
        }
        else
        {
            delay(2000);
        }
    }
}
 
// ==========================
// SETUP
// ==========================
 
void setup()
{
    Serial.begin(115200);
 
    pinMode(BTN1, INPUT_PULLUP);
 
    // ==========================
    // LEDS
    // ==========================
 
    pinMode(LED_ROJO, OUTPUT);
    pinMode(LED_BLANCO, OUTPUT);
    pinMode(LED_VERDE, OUTPUT);
 
    digitalWrite(LED_ROJO, LOW);
    digitalWrite(LED_BLANCO, LOW);
    digitalWrite(LED_VERDE, LOW);
 
    // OLED I2C
 
    Wire.begin(21, 22);
 
    if(!display.begin(SSD1306_SWITCHCAPVCC, 0x3C))
    {
        Serial.println("OLED no detectado");
 
        while(true);
    }
 
    display.clearDisplay();
    display.display();
 
    // WIFI
 
    setup_wifi();
 
    // MQTT
 
    client.setServer(mqtt_server, 1883);
 
    client.setCallback(callback);
 
    mostrarPantalla();
}
 
// ==========================
// LOOP
// ==========================
 
void loop()
{
    if (!client.connected())
    {
        reconnect();
    }
 
    client.loop();
 
    // BOTON
 
   /* if(digitalRead(BTN1) == LOW)
    {
        monedaActual = (monedaActual + 1) % 2;
 
        mostrarPantalla();
 
        delay(300);
    }*/
    if(digitalRead(BTN1) == LOW)
    {

        monedaActual = (monedaActual + 1) % 2;
 
        // ==========================
        // APAGAR TODO
        // ==========================
 
        digitalWrite(LED_ROJO, LOW);
        digitalWrite(LED_BLANCO, LOW);
        digitalWrite(LED_VERDE, LOW);
 
        digitalWrite(BUZZER, LOW);
 
        // ==========================
        // BTC
        // ==========================
 
        if(monedaActual == 0)
        {
            if(btcPrice > btcAnterior)
            {
                digitalWrite(LED_VERDE, HIGH);
            }
            else if(btcPrice == btcAnterior)
            {
                digitalWrite(LED_BLANCO, HIGH);
            }
            else
            {
                digitalWrite(LED_ROJO, HIGH);
 
                digitalWrite(BUZZER, HIGH);
            }
        }
 
        // ==========================
        // ETH
        // ==========================
 
        else
        {
            if(ethPrice > ethAnterior)
            {
                digitalWrite(LED_VERDE, HIGH);
            }
            else if(ethPrice == ethAnterior)
            {
                digitalWrite(LED_BLANCO, HIGH);
            }
            else
            {
                digitalWrite(LED_ROJO, HIGH);
 
                digitalWrite(BUZZER, HIGH);
            }
        }
 
        mostrarPantalla();
 
        delay(300);
    }

}