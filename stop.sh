#!/bin/bash
set -e

# ============================================================
#  起点中文网 — 一键停止脚本
# ============================================================

PROJECT_DIR="$(cd "$(dirname "$0")" && pwd)"
LOG_DIR="$PROJECT_DIR/logs"

GREEN='\033[0;32m'
YELLOW='\033[1;33m'
RED='\033[0;31m'
NC='\033[0m'

log()  { echo -e "${GREEN}[✓]${NC} $1"; }
warn() { echo -e "${YELLOW}[!]${NC} $1"; }
err()  { echo -e "${RED}[✗]${NC} $1"; }

echo ""
echo "=============================================="
echo "  正在停止 起点中文网 所有服务..."
echo "=============================================="
echo ""

# 1. 停止前端
if [ -f "$LOG_DIR/frontend.pid" ]; then
    PID=$(cat "$LOG_DIR/frontend.pid")
    if kill -0 $PID 2>/dev/null; then
        kill $PID 2>/dev/null && log "前端已停止 (PID: $PID)" || warn "无法停止前端进程 $PID"
    fi
    rm -f "$LOG_DIR/frontend.pid"
else
    # 兜底：按端口杀
    lsof -ti :3000 2>/dev/null | xargs kill 2>/dev/null && log "前端进程已清理" || true
fi

# 2. 停止 Java 后端服务
PORTS=(8080 8081 8082 8083)
NAMES=("novel-gateway" "novel-service-user" "novel-service-novel" "novel-service-reading")

for i in "${!PORTS[@]}"; do
    PORT=${PORTS[$i]}
    NAME=${NAMES[$i]}

    # 按 PID 文件
    if [ -f "$LOG_DIR/$NAME.pid" ]; then
        PID=$(cat "$LOG_DIR/$NAME.pid")
        if kill -0 $PID 2>/dev/null; then
            kill $PID 2>/dev/null && log "$NAME 已停止 (PID: $PID)"
        fi
        rm -f "$LOG_DIR/$NAME.pid"
    fi

    # 兜底：按端口杀
    lsof -ti :$PORT 2>/dev/null | xargs kill -9 2>/dev/null && log "端口 $PORT 已清理" || true
done

rm -f "$LOG_DIR/all.pids"

# 3. 停止 Docker 容器
echo ""
log "正在停止 Docker 容器..."
cd "$PROJECT_DIR"
docker-compose down 2>/dev/null && log "Docker 容器已停止" || true

echo ""
echo "=============================================="
echo "  所有服务已停止"
echo "=============================================="
echo ""
