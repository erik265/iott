# IoT Data Collection System

物联网数据采集系统，支持 MQTT / Modbus 协议接入、设备管理、数据溯源与告警。

## Architecture

| Layer | Stack |
|---|---|
| Backend | Spring Boot 3.2 + JPA + PostgreSQL + Mosquitto MQTT |
| Frontend | React 18 + Ant Design 5 + Vite |
| Deploy | Ubuntu 22.04 + Nginx + systemd |

## Modules

`
iot-server/
  iot-common     Shared entities, DTOs, security, utils
  iot-system     Users, roles, auth
  iot-device     Device management, data query, dashboard
  iot-collect    MQTT / Modbus protocol adapters
  iot-alert      Alert rules and records
  iot-admin      Spring Boot entry (packaged jar)
iot-web/         React SPA frontend
sql/             Database initialization scripts
`

## Quick Start

### Prerequisites

- Ubuntu 22.04
- Java 17+, Maven 3.8+
- PostgreSQL 15+, Mosquitto MQTT, Nginx

### One-Click Install

`ash
sudo bash install.sh
`

### Manual Build

`ash
# Backend
cd iot-server
mvn clean package -DskipTests

# Frontend
cd iot-web
npm install
npm run build
`

### Default Account

| Role | Username | Password |
|---|---|---|
| Admin | admin | admin123 |

## MQTT Data Format

Publish to iot/{deviceSn}/data:

`json
[
  {"dataKey": "temperature", "dataType": "analog", "unit": "°C", "value": 25.6},
  {"dataKey": "pressure", "dataType": "analog", "unit": "hPa", "value": 1013.2}
]
`

## API

Base: http://{host}:8080/api/v1

| Method | Path | Description |
|---|---|---|
| POST | /auth/login | Login |
| GET | /devices | List devices |
| POST | /devices | Create device |
| GET | /data | Query data trace |
| GET | /dashboard/stats | Dashboard stats |
| POST | /collect/http | HTTP data upload |

## License

MIT