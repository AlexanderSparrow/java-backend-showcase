# 💬 Group Chat Engine (max-groupchat-back)

[![Java 21](https://img.shields.io/badge/Java-21-orange.svg)](https://openjdk.org/)
[![Spring WebSocket](https://img.shields.io/badge/Spring-WebSocket%20%2F%20STOMP-brightgreen.svg)](https://spring.io/)
[![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-blue.svg)](https://www.postgresql.org/)

Высоконагруженный сервис обмена сообщениями в реальном времени с поддержкой групповых комнат, персональных диалогов, статусов присутствия (online/offline) и постраничной загрузки истории.

---

## ⚡ Архитектура передачи сообщений (STOMP over WebSocket)

```mermaid
flowchart LR
    ClientA["Клиент А (Sender)"] -->|SEND /app/chat.send| Broker["Spring WebSocket Broker (STOMP)"]
    Broker --> Controller["ChatController (@MessageMapping)"]
    Controller --> Service["ChatHistoryService (PostgreSQL)"]
    Controller -->|SUBSCRIBE /topic/room.{roomId}| RoomSubscribers["Подписчики комнаты (Клиенты B, C, D)"]
```

---

## 🚀 Оптимизация истории сообщений (Cursor-based Pagination)
Для предотвращения деградации производительности при миллионах сообщений вместо смещения (`OFFSET`) используется пагинация по курсору (`id < last_seen_id ORDER BY id DESC LIMIT 50`):

```sql
-- Индекс по составному ключу для мгновенного чтения
CREATE INDEX idx_chat_messages_room_id_desc ON chat_messages (room_id, id DESC);
```
