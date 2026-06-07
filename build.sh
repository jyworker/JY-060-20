#!/bin/bash
set -e

SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"

echo "===== 编译 backendcloud (Spring Boot) ====="
cd "$SCRIPT_DIR/backendcloud"
chmod +x mvnw
./mvnw clean compile -q
echo "✓ backendcloud 编译完成"

echo ""
echo "===== 编译 myweb (Vue 3) ====="
cd "$SCRIPT_DIR/myweb"
npm install --silent
npm run build
echo "✓ myweb 编译完成"

echo ""
echo "===== 全部编译完成 ====="