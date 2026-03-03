import argparse
import json
import time
import pika
from datetime import datetime, timedelta

# Defaults; device id is provided via CLI arg
RABBITMQ_HOST = "localhost"
USERNAME = "admin"
PASSWORD = "admin"
QUEUE_NAME = "device.measurements.queue"


def generate_value(timestamp):
    """Simuleaza consum in functie de ora."""
    hour = timestamp.hour

    if 0 <= hour < 6:
        base = 6.0  
    elif 6 <= hour < 18:
        base = 4.0   
    else:
        base = 5.0  

    import random
    return round(base + random.uniform(0.0, 0.05), 3)


def parse_args():
    parser = argparse.ArgumentParser(description="Device simulator")
    parser.add_argument("--device-id", required=True, help="UUID-ul device-ului")
    parser.add_argument("--start", default="2025-01-01T00:00:00", help="Data start ISO (yyyy-mm-ddTHH:MM:SS)")
    parser.add_argument("--interval", type=int, default=2, help="Secunde intre mesaje (2 pentru demo, 600 pentru 10 min)")
    parser.add_argument("--host", default=RABBITMQ_HOST, help="RabbitMQ host")
    return parser.parse_args()


def start_simulator():
    args = parse_args()
    device_id = args.device_id
    timestamp = datetime.fromisoformat(args.start)

    credentials = pika.PlainCredentials(USERNAME, PASSWORD)
    connection = pika.BlockingConnection(
        pika.ConnectionParameters(host=args.host, credentials=credentials)
    )
    channel = connection.channel()

    # Creeaza coada daca nu exista
    channel.queue_declare(queue=QUEUE_NAME, durable=True)

    print(f"Starting simulator for device: {device_id}")
    print("Press CTRL+C to stop.\n")

    try:
        while True:
            measurement_value = generate_value(timestamp)
            message = {
                "timestamp": timestamp.isoformat(),
                "deviceId": device_id,  # UUID string din CLI
                "measurementValue": measurement_value
            }

            channel.basic_publish(
                exchange='',
                routing_key=QUEUE_NAME,
                body=json.dumps(message),
                properties=pika.BasicProperties(delivery_mode=2)
            )

            print(f"[{timestamp.strftime('%Y-%m-%d %H:%M')}] Sent {measurement_value} kWh")

            # Increment cu 10 minute
            timestamp += timedelta(minutes=10)

            # Interval configurabil (demo: 2s, real: 600s)
            time.sleep(args.interval)

    except KeyboardInterrupt:
        print("Simulator stopped")
        connection.close()


if __name__ == "__main__":
    start_simulator()
