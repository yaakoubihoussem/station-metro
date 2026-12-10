"""
Simulateur de capteurs : publie une mesure par capteur toutes les 3 secondes
sur le topic meteo/capteur/<ID>/data.

Usage : pip install paho-mqtt
        python simulateur.py C01 C02
"""
import json
import random
import sys
import time

import paho.mqtt.client as mqtt

BROKER = "localhost"
PORT = 1883

capteurs = sys.argv[1:] or ["C01"]

client = mqtt.Client(mqtt.CallbackAPIVersion.VERSION2)
client.connect(BROKER, PORT)
client.loop_start()
print(f"Simulation des capteurs {capteurs} sur {BROKER}:{PORT} (Ctrl+C pour arreter)")

try:
    while True:
        for capteur in capteurs:
            mesure = {
                "sensorId": capteur,
                "temperature": round(random.uniform(18, 28), 1),
                "humidity": round(random.uniform(40, 80), 1),
            }
            topic = f"meteo/capteur/{capteur}/data"
            client.publish(topic, json.dumps(mesure), qos=1)
            print(topic, mesure)
        time.sleep(3)
except KeyboardInterrupt:
    client.loop_stop()
    client.disconnect()
