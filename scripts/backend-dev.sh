#!/usr/bin/env sh
set -eu

ROOT_DIR="$(cd "$(dirname "$0")/.." && pwd)"

export PET_DB_URL="${PET_DB_URL:-jdbc:mysql://127.0.0.1:3306/pet_platform?useUnicode=true&characterEncoding=utf8&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Shanghai}"
export PET_DB_USERNAME="${PET_DB_USERNAME:-pet_user}"
export PET_DB_PASSWORD="${PET_DB_PASSWORD:-pet_pass}"

cd "$ROOT_DIR/backend"
exec "$ROOT_DIR/scripts/mvnw-local.sh" spring-boot:run
