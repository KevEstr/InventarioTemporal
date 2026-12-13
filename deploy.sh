#!/usr/bin/env bash
set -euo pipefail

cd "$(dirname "$0")"

if [ ! -f .env ]; then
  DB_PASSWORD="$(openssl rand -hex 24)"
  JWT_SECRET="$(openssl rand -hex 32)"

  cat > .env <<EOF
DB_PASSWORD=$DB_PASSWORD
JWT_SECRET=$JWT_SECRET
VITE_API_URL=/inventario/api
HTTP_PORT=80
INVENTARIO_EMAIL_ENABLED=false
INVENTARIO_EMAIL_FROM=no-reply@udea.edu.co
MANAGEMENT_HEALTH_MAIL_ENABLED=false
SPRING_MAIL_USERNAME=
SPRING_MAIL_PASSWORD=
EOF

  chmod 600 .env
  echo "Archivo .env creado con secretos nuevos."
fi

docker compose up -d --build
docker compose ps
