# Apache Kafka Event Flow

| Topic | Producer | Consumers | Purpose |
|---|---|---|---|
| `order-placed-events` | `order-service` | `inventory-service`, `delivery-service`, `notification-service` | Broadcast newly placed orders for asynchronous stock audit, fulfillment scheduling, and customer confirmation. |
| `order-status-events` | `order-service` | `notification-service` | Trigger customer status updates whenever an admin moves an order to `PACKED`, `SHIPPED`, `OUT_FOR_DELIVERY`, or `DELIVERED`. |
| `payment-events` | `payment-service` | `notification-service` | Broadcast simulated payment completion or decline events. |

## Sample Payload (`order-placed-events`)
```json
{
  "eventId": "d84c90a4-7d3e-46b0-9b4f-4fd4fa10f112",
  "timestamp": "2026-12-30T10:15:00Z",
  "orderId": 3,
  "orderNumber": "NC-2026-4821",
  "authUserId": 2,
  "status": "PLACED",
  "totalAmount": 30087.64
}
```

## Enabling Live Kafka Consumers
1. Start Kafka locally (or run `docker compose up -d zookeeper kafka`).
2. Set `$env:KAFKA_LISTENER_AUTO_STARTUP = "true"` before running `inventory-service`, `delivery-service`, and `notification-service`.
3. Place an order and watch the `[Kafka Producer]` and `[Kafka Consumer]` log entries across the consoles!
