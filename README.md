# 📈 Sistema de Monitoreo de Criptomonedas con MQTT, Java y Mosquitto

<div align="center">

![Java](https://img.shields.io/badge/Java-17+-orange)
![MQTT](https://img.shields.io/badge/MQTT-Paho-blue)
![Mosquitto](https://img.shields.io/badge/Broker-Mosquitto-green)
![Binance](https://img.shields.io/badge/API-Binance-yellow)
![Estado](https://img.shields.io/badge/Estado-Funcional-success)

</div>

---

# 📌 Descripción del Proyecto

Este proyecto implementa un sistema distribuido de monitoreo de criptomonedas utilizando el protocolo MQTT sobre un broker Mosquitto.

El sistema consulta periódicamente los precios de Bitcoin (BTC) y Solana (SOL) desde la API pública de Binance, publica dichos valores mediante MQTT y permite que un monitor simulado procese los datos recibidos, detectando cambios de precio y reaccionando de forma similar a un sistema IoT embebido.

Adicionalmente, un módulo configurador permite modificar dinámicamente los límites de monitoreo mediante mensajes MQTT en formato JSON.

---

# 🎯 Objetivo General

Desarrollar un sistema de monitoreo de criptomonedas basado en comunicación MQTT que permita obtener precios en tiempo real, transmitirlos mediante publicación/suscripción y procesarlos en un monitor configurable remotamente.

---

# 🎯 Objetivos Específicos

- Obtener precios de criptomonedas desde la API de Binance.
- Publicar precios utilizando MQTT.
- Implementar comunicación Publisher/Subscriber.
- Simular un monitor IoT receptor.
- Detectar cambios en los precios recibidos.
- Configurar dinámicamente parámetros de monitoreo.
- Aplicar conceptos de sistemas distribuidos e IoT.

---

# 🏗 Arquitectura del Sistema

```text
                ┌─────────────────────┐
                │     Binance API     │
                └──────────┬──────────┘
                           │
                           ▼
                ┌─────────────────────┐
                │   SensorMonedas     │
                │     Publisher       │
                └──────────┬──────────┘
                           │ MQTT
                           ▼
                ┌─────────────────────┐
                │      Mosquitto      │
                │       Broker        │
                └───────┬─────┬───────┘
                        │     │
                        │     │
                        ▼     ▼
              ┌─────────────┐ ┌─────────────┐
              │ Monitor     │ │Configurador │
              │ Simulado    │ │             │
              └─────────────┘ └─────────────┘
