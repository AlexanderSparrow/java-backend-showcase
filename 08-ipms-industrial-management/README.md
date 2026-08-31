# 🏭 IPMS: Industrial Project Management System (equipment-installation-app)

[![Domain](https://img.shields.io/badge/Domain-Industrial%20Engineering%20%26%20EPCM-blue.svg)](https://ipms.gorobets-dev.ru)
[![Architecture](https://img.shields.io/badge/Architecture-DDD%20%2F%20Execution%20Graph-purple.svg)](https://ipms.gorobets-dev.ru)
[![Live Demo](https://img.shields.io/badge/Live%20Demo-ipms.gorobets--dev.ru-green.svg)](https://ipms.gorobets-dev.ru)
[![Audit](https://img.shields.io/badge/Audit-Append--Only%20Trail-orange.svg)](https://ipms.gorobets-dev.ru)

Комплексная система управления проектами монтажа, пусконаладки и ввода в эксплуатацию промышленных объектов (**IPMS — Industrial Project Management System**). 

Объединяет 28-летний управленческий опыт в промышленности с современными архитектурными подходами: **Domain-Driven Design (DDD)**, **Execution Graphs (графы причин и следствий)**, **Project Cockpit** и **Append-Only Audit**.

🌐 **Рабочий публичный снимок системы:** [**ipms.gorobets-dev.ru**](https://ipms.gorobets-dev.ru)  
🔗 **Репозиторий:** [**github.com/AlexanderSparrow/equipment-installation-app**](https://github.com/AlexanderSparrow/equipment-installation-app)

---

## 🎯 Проблема и ключевая идея продукта

В промышленных проектах контекст решений часто распадается между протоколами совещаний, чатами, Excel-таблицами и файловыми хранилищами. Руководитель видит просрочку контрольной точки, но не видит первичного основания, источника обязательства и актуальной ревизии документации.

### Неразрывная цепочка исполнения (Execution Graph):

```mermaid
flowchart LR
    Event["Событие (Факт / Инцидент)"] --> Decision["Решение (Протокол)"]
    Decision --> Obligation["Обязательство (Ответственный)"]
    Obligation --> Task["Задача (Исполнение)"]
    Task --> Milestone["Контрольная точка (Milestone Health)"]
    Milestone --> Result["Результат (Акт / Ввод в эксплуатацию)"]
```

Из любой записи можно пройти **назад к основанию** и **вперёд к последствиям**. Любой показатель раскрывается до первичных фактов.

---

## 🏗 Архитектура и доменные модули

```mermaid
graph TD
    subgraph CoreDomain ["Ядро домена (DDD)"]
        ExecGraph["Execution Graph Engine<br/>(Причинно-следственные связи)"]
        Cockpit["Project Cockpit Engine<br/>(Milestone Health, Прогнозирование рисков)"]
        DocControl["Industrial Document Control<br/>(Ревизии, спецификации, акты)"]
        AuditTrail["Append-Only Audit Engine<br/>(Неизменяемый журнал действий)"]
    end

    subgraph Storage ["Персистентность и Инфраструктура"]
        DB[("Server-side Persistence<br/>(Durable SQLite / PostgreSQL)")]
        Deploy["NAS / Private Cloud Deployment<br/>(Self-hosted, On-Premise)"]
    end

    ExecGraph --> DB
    Cockpit --> DB
    DocControl --> DB
    AuditTrail --> DB
    DB --> Deploy
```

---

## ⚡ Ключевые архитектурные решения

1. **Транзакционная целостность решений и обязательств:**
   - Порождение решения, обязательства и задачи выполняется в единой неделимой транзакции с валидацией инвариантов домена.
2. **Project Cockpit с автоматическим пересчетом рисков:**
   - Индикаторы здоровья контрольных точек и сроков рассчитываются напрямую из канонических первичных записей без промежуточных искажений.
3. **Строгий контроль ревизий документации (Document Control):**
   - Управление актуальными версиями чертежей, паспортов оборудования и актов с блокировкой работы по устаревшим ревизиям.
4. **Explainable Audit Trail:**
   - Неизменяемый журнал всех изменений сущностей с фиксацией контекста («Кто, Когда, На основании какого протокола»).
