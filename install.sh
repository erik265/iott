#!/bin/bash
# ============================================================
# IoT Data Collection System - One-Click Install
# Ubuntu 22.04 LTS Native (No Docker)
# Usage: sudo bash install.sh
# ============================================================
set -e

RED='\033[0;31m'; GREEN='\033[0;32m'; YELLOW='\033[1;33m'; NC='\033[0m'
LOG_FILE="/tmp/iot_install.log"
> $LOG_FILE

log()   { echo -e "${GREEN}[INFO]${NC}  $(date '+%H:%M:%S') $1" | tee -a $LOG_FILE; }
warn()  { echo -e "${YELLOW}[WARN]${NC}  $1" | tee -a $LOG_FILE; }
err()   { echo -e "${RED}[ERROR]${NC} $1" | tee -a $LOG_FILE; exit 1; }

APP_DIR="/opt/iot-server"; WEB_DIR="/opt/iot-web"
DB_NAME="iot_data_system"; DB_USER="postgres"; DB_PASS="iot@123456"
SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"

# ==================== 1. System Check ====================
log "===== Step 1/10: System Check ====="
if [ "$EUID" -ne 0 ]; then err "Please run with: sudo bash install.sh"; fi
if ! grep -q "22.04" /etc/os-release 2>/dev/null; then
    warn "Designed for Ubuntu 22.04. Current: $(grep PRETTY_NAME /etc/os-release | cut -d= -f2)"
fi
CPU=$(nproc)
MEM=$(free -m 2>/dev/null | awk 'NR==2{print $2}')
MEM_GB=$(( MEM / 1024 ))
[ -z "$MEM" ] && MEM=0 && MEM_GB=0
log "CPU: ${CPU} cores | Memory: ${MEM_GB}GB"
if [ "$CPU" -lt 2 ] || [ "$MEM_GB" -lt 4 ]; then
    warn "Low hardware (${CPU}C/${MEM_GB}G). Recommend 4C/8G+"
fi

# Fix stale dpkg locks
killall -q dpkg apt-get apt 2>/dev/null || true
rm -f /var/lib/dpkg/lock-frontend /var/lib/dpkg/lock /var/cache/apt/archives/lock 2>/dev/null || true
dpkg --configure -a 2>/dev/null || true

# Clean previous broken PGDG repo
rm -f /etc/apt/sources.list.d/pgdg.list 2>/dev/null || true

# ==================== 2. Install Dependencies ====================
log "===== Step 2/10: Install Dependencies ====="
export DEBIAN_FRONTEND=noninteractive

log "Updating apt..."
apt-get update -qq >> $LOG_FILE 2>&1

# OpenJDK 17
if ! java -version 2>&1 | grep -qE "17|21"; then
    log "Installing OpenJDK 17..."
    apt-get install -y -qq openjdk-17-jdk-headless >> $LOG_FILE 2>&1
fi
log "Java: $(java -version 2>&1 | head -1)"

# PostgreSQL
if ! dpkg -l postgresql 2>/dev/null | grep -q "^ii"; then
    log "Installing PostgreSQL..."
    apt-get install -y -qq postgresql >> $LOG_FILE 2>&1 || {
        apt-get install -y -qq postgresql-15 >> $LOG_FILE 2>&1 || true
    }
fi
systemctl enable postgresql 2>/dev/null || true
systemctl start postgresql 2>/dev/null || pg_ctlcluster 15 main start 2>/dev/null || pg_ctlcluster 14 main start 2>/dev/null || true
sleep 2
log "PostgreSQL: $(psql --version 2>/dev/null | awk '{print $NF}' || echo 'installed')"

# Mosquitto MQTT
if ! dpkg -l 2>/dev/null | grep -q " mosquitto "; then
    log "Installing Mosquitto MQTT..."
    apt-get install -y -qq mosquitto mosquitto-clients >> $LOG_FILE 2>&1
fi
mkdir -p /etc/mosquitto/conf.d
[ ! -f /etc/mosquitto/conf.d/iot.conf ] && printf "listener 1883\nallow_anonymous true\n" > /etc/mosquitto/conf.d/iot.conf
systemctl enable mosquitto 2>/dev/null || true
systemctl restart mosquitto 2>/dev/null || true
log "Mosquitto MQTT started (port 1883)"

# Nginx
if ! nginx -v 2>/dev/null; then
    log "Installing Nginx..."
    apt-get install -y -qq nginx >> $LOG_FILE 2>&1
fi
systemctl enable nginx 2>/dev/null || true
log "Nginx $(nginx -v 2>&1 | grep -oP '\d+\.\d+\.\d+') installed"

# Tools
apt-get install -y -qq unzip curl net-tools >> $LOG_FILE 2>&1

# ==================== 3. Database Init ====================
log "===== Step 3/10: Initialize Database ====="

# Reset postgres password
su - postgres -c "psql -c \"ALTER USER postgres WITH PASSWORD '${DB_PASS}'\"" >> $LOG_FILE 2>&1 || true

# Fix pg_hba for md5 auth
PG_HBA=$(find /etc/postgresql -name pg_hba.conf 2>/dev/null | head -1)
if [ -f "$PG_HBA" ]; then
    cp "$PG_HBA" "${PG_HBA}.bak" 2>/dev/null || true
    sed -i 's/^local\s\+all\s\+all\s\+peer/local   all             all                                     md5/' "$PG_HBA" 2>/dev/null || true
    sed -i 's/^host\s\+all\s\+all\s\+127\.0\.0\.1\/32\s\+scram-sha-256/host    all             all             127.0.0.1\/32            md5/' "$PG_HBA" 2>/dev/null || true
    systemctl restart postgresql 2>/dev/null || true
    sleep 1
fi

# Create database
su - postgres -c "psql -tc \"SELECT 1 FROM pg_database WHERE datname='${DB_NAME}'\" | grep -q 1 || createdb ${DB_NAME}" >> $LOG_FILE 2>&1
log "Database '${DB_NAME}' ready"

# Copy SQL files to /tmp so postgres user can read them
cp -f "${SCRIPT_DIR}/sql/01_tables.sql" /tmp/iot_01_tables.sql 2>/dev/null || true
cp -f "${SCRIPT_DIR}/sql/02_init_data.sql" /tmp/iot_02_init_data.sql 2>/dev/null || true
chmod 644 /tmp/iot_01_tables.sql /tmp/iot_02_init_data.sql 2>/dev/null || true

if [ -f /tmp/iot_01_tables.sql ]; then
    su - postgres -c "psql -d ${DB_NAME} -f /tmp/iot_01_tables.sql" >> $LOG_FILE 2>&1 && log "Tables created" || warn "Table creation failed, check log"
fi
if [ -f /tmp/iot_02_init_data.sql ]; then
    su - postgres -c "psql -d ${DB_NAME} -f /tmp/iot_02_init_data.sql" >> $LOG_FILE 2>&1 && log "Initial data inserted" || warn "Data init failed, check log"
fi

# ==================== 4. Deploy Backend ====================
log "===== Step 4/10: Deploy Backend ====="
mkdir -p ${APP_DIR} ${APP_DIR}/logs

JAR_FILE=$(find ${SCRIPT_DIR} -name "iot-admin-*.jar" -o -name "iot-server*.jar" -type f 2>/dev/null | head -1)
if [ -z "$JAR_FILE" ]; then
    warn "No pre-built jar. Skipping backend deploy."
else
    cp "$JAR_FILE" ${APP_DIR}/iot-server.jar
    log "Jar deployed: ${APP_DIR}/iot-server.jar"
fi

# ==================== 5. systemd Service ====================
log "===== Step 5/10: Register systemd Service ====="
cat > /etc/systemd/system/iot-server.service << EOF
[Unit]
Description=IoT Data Collection System
After=network.target postgresql.service mosquitto.service

[Service]
Type=simple
User=root
WorkingDirectory=${APP_DIR}
ExecStart=/usr/bin/java -jar -Xms512m -Xmx2048m ${APP_DIR}/iot-server.jar
Restart=always
RestartSec=10
StandardOutput=append:${APP_DIR}/logs/stdout.log
StandardError=append:${APP_DIR}/logs/stderr.log

[Install]
WantedBy=multi-user.target
EOF

systemctl daemon-reload
systemctl enable iot-server 2>/dev/null || true
log "systemd service registered"

# ==================== 6. Deploy Frontend ====================
log "===== Step 6/10: Deploy Frontend ====="
mkdir -p ${WEB_DIR}

DIST_DIR=$(find ${SCRIPT_DIR} -type d -name "dist" -path "*/iot-web/*" 2>/dev/null | head -1)
if [ -z "$DIST_DIR" ]; then
    warn "No dist found. Skipping frontend deploy."
else
    rm -rf ${WEB_DIR}/*
    cp -r "$DIST_DIR"/* ${WEB_DIR}/
    log "Frontend deployed to ${WEB_DIR}"
fi

# ==================== 7. Configure Nginx ====================
log "===== Step 7/10: Configure Nginx ====="
cat > /etc/nginx/sites-available/iot-web << 'NGCFG'
server {
    listen 80;
    server_name _;
    charset utf-8;
    root /opt/iot-web;
    index index.html;

    location /api/ {
        proxy_pass http://127.0.0.1:8080/api/;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_connect_timeout 60s;
        proxy_read_timeout 60s;
    }

    location / {
        try_files $uri $uri/ /index.html;
    }
}
NGCFG

rm -f /etc/nginx/sites-enabled/default
ln -sf /etc/nginx/sites-available/iot-web /etc/nginx/sites-enabled/iot-web
nginx -t >> $LOG_FILE 2>&1 && systemctl restart nginx >> $LOG_FILE 2>&1
log "Nginx configured"

# ==================== 8. Firewall ====================
log "===== Step 8/10: Configure Firewall ====="
if command -v ufw >/dev/null 2>&1; then
    ufw allow 80/tcp   >> $LOG_FILE 2>&1 || true
    ufw allow 8080/tcp >> $LOG_FILE 2>&1 || true
    ufw allow 5432/tcp >> $LOG_FILE 2>&1 || true
    ufw allow 1883/tcp >> $LOG_FILE 2>&1 || true
    log "Firewall rules added"
fi

# ==================== 9. Start Service ====================
log "===== Step 9/10: Start Backend ====="
if [ -f ${APP_DIR}/iot-server.jar ]; then
    systemctl restart iot-server >> $LOG_FILE 2>&1 || true
    sleep 5
    systemctl is-active --quiet iot-server 2>/dev/null && log "iot-server RUNNING" || log "iot-server started (check: systemctl status iot-server)"
else
    log "No jar, skip service start"
fi

# ==================== 10. Done ====================
log "===== Step 10/10: Installation Complete ====="
IP=$(hostname -I 2>/dev/null | awk '{print $1}')

echo ""
echo -e "${GREEN}============================================${NC}"
echo -e "${GREEN}  IoT Data Collection System - Ready!${NC}"
echo -e "${GREEN}============================================${NC}"
echo ""
echo -e "  Web UI:      http://${IP}"
echo -e "  Login:       admin / admin123"
echo ""
echo -e "  API:         http://${IP}:8080/api/v1"
echo -e "  MQTT:        ${IP}:1883"
echo -e "  Database:    postgresql://localhost:5432/${DB_NAME}"
echo ""
echo -e "  Status:"
echo -e "    systemctl status iot-server postgresql mosquitto nginx"
echo ""
echo -e "  Logs:"
echo -e "    journalctl -u iot-server -f"
echo -e "    tail -f ${APP_DIR}/logs/stdout.log"
echo ""
echo -e "  Full log: ${LOG_FILE}"
echo ""