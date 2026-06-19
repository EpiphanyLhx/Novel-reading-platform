#!/bin/bash
set -e

# ============================================================
#  起点中文网 — 一键启动脚本
#  启动顺序: Docker基础设施 → Maven构建 → 后端服务 → 前端
# ============================================================

PROJECT_DIR="$(cd "$(dirname "$0")" && pwd)"
LOG_DIR="$PROJECT_DIR/logs"
mkdir -p "$LOG_DIR"

GREEN='\033[0;32m'
YELLOW='\033[1;33m'
RED='\033[0;31m'
CYAN='\033[0;36m'
NC='\033[0m'

log()  { echo -e "${GREEN}[✓]${NC} $1"; }
warn() { echo -e "${YELLOW}[!]${NC} $1"; }
err()  { echo -e "${RED}[✗]${NC} $1"; }
info() { echo -e "${CYAN}[→]${NC} $1"; }

cleanup() {
    echo ""
    warn "收到中断信号，正在关闭所有服务..."
    bash "$PROJECT_DIR/stop.sh" 2>/dev/null || true
    exit 0
}
trap cleanup SIGINT SIGTERM

# ============================================================
# Step 1: 检查必要环境
# ============================================================
echo ""
echo "=============================================="
echo "  起点中文网 — 一键启动"
echo "=============================================="
echo ""

info "正在检查运行环境..."

command -v java  >/dev/null 2>&1 || { err "未找到 Java，请安装 JDK 11+"; exit 1; }
command -v mvn   >/dev/null 2>&1 || { err "未找到 Maven，请先安装 Maven";  exit 1; }
command -v node  >/dev/null 2>&1 || { err "未找到 Node.js，请先安装 Node.js 16+"; exit 1; }
command -v npm   >/dev/null 2>&1 || { err "未找到 npm，请先安装 npm";    exit 1; }
command -v docker >/dev/null 2>&1 || { err "未找到 Docker，请先安装 Docker"; exit 1; }

JAVA_VER=$(java -version 2>&1 | head -1 | cut -d'"' -f2 | cut -d'.' -f1)
NODE_VER=$(node -v | cut -d'v' -f2 | cut -d'.' -f1)
log "Java: $(java -version 2>&1 | head -1)"
log "Maven: $(mvn -v 2>&1 | head -1 | awk '{print $3}')"
log "Node: $(node -v)"
log "npm: $(npm -v)"
log "Docker: $(docker -v)"

# ============================================================
# Step 2: 启动 Docker 基础设施 (MySQL, Redis, Nacos)
# ============================================================
echo ""
info "正在启动 Docker 基础设施 (MySQL + Redis + Nacos)..."

cd "$PROJECT_DIR"

# 检查 Docker 是否运行
if ! docker info >/dev/null 2>&1; then
    err "Docker 未运行，请先启动 Docker Desktop"
    exit 1
fi

# 启动容器
docker-compose up -d 2>&1 | tee "$LOG_DIR/docker.log" || {
    err "Docker 容器启动失败，请查看 $LOG_DIR/docker.log"
    exit 1
}
log "Docker 容器已启动"

# 等待 MySQL 就绪
info "等待 MySQL 就绪..."
MAX_WAIT=60
WAITED=0
while [ $WAITED -lt $MAX_WAIT ]; do
    if docker exec novel-mysql mysqladmin ping -h127.0.0.1 -uroot -proot --silent 2>/dev/null; then
        log "MySQL 已就绪"
        break
    fi
    sleep 2
    WAITED=$((WAITED + 2))
done
if [ $WAITED -ge $MAX_WAIT ]; then
    warn "MySQL 启动超时，继续尝试..."
fi

# 等待 Nacos 就绪
info "等待 Nacos 就绪..."
WAITED=0
while [ $WAITED -lt $MAX_WAIT ]; do
    if curl -s http://127.0.0.1:8848/nacos/v1/console/health >/dev/null 2>&1; then
        log "Nacos 已就绪"
        break
    fi
    sleep 2
    WAITED=$((WAITED + 2))
done
if [ $WAITED -ge $MAX_WAIT ]; then
    warn "Nacos 启动超时，继续尝试..."
fi

# 等待 Redis
info "等待 Redis 就绪..."
sleep 3
log "Redis 已就绪 (假设)"

# ============================================================
# Step 3: 安装前端依赖
# ============================================================
echo ""
info "正在安装前端依赖..."
cd "$PROJECT_DIR/frontend"

if [ ! -d "node_modules" ]; then
    npm install 2>&1 | tee "$LOG_DIR/npm-install.log" || {
        err "npm install 失败，请查看 $LOG_DIR/npm-install.log"
        exit 1
    }
    log "前端依赖安装完成"
else
    log "前端依赖已存在，跳过安装"
fi

# ============================================================
# Step 4: Maven 构建后端
# ============================================================
echo ""
info "正在构建后端项目 (Maven)..."
cd "$PROJECT_DIR"

mvn clean package -DskipTests -q 2>&1 | tail -5 || {
    warn "Maven 构建有警告，继续尝试启动..."
}

# ============================================================
# Step 5: 启动后端微服务
# ============================================================
echo ""
info "正在启动后端微服务..."

SERVICES=(
    "novel-service-user:8081:$PROJECT_DIR/novel-service-user/target/novel-service-user-1.0.0.jar"
    "novel-service-novel:8082:$PROJECT_DIR/novel-service-novel/target/novel-service-novel-1.0.0.jar"
    "novel-service-reading:8083:$PROJECT_DIR/novel-service-reading/target/novel-service-reading-1.0.0.jar"
    "novel-gateway:8080:$PROJECT_DIR/novel-gateway/target/novel-gateway-1.0.0.jar"
)

PIDS=()

for svc in "${SERVICES[@]}"; do
    IFS=':' read -r NAME PORT JAR <<< "$svc"

    # 检查端口占用
    if lsof -i :$PORT >/dev/null 2>&1; then
        warn "端口 $PORT 已被占用，尝试终止旧进程..."
        lsof -ti :$PORT | xargs kill -9 2>/dev/null || true
        sleep 1
    fi

    # 检查 jar 是否存在
    if [ ! -f "$JAR" ]; then
        # 尝试用通配符找
        WILDCARD_JAR=$(ls $(dirname "$JAR")/*.jar 2>/dev/null | head -1)
        if [ -z "$WILDCARD_JAR" ]; then
            err "找不到 $NAME 的 jar 文件: $JAR"
            continue
        fi
        JAR="$WILDCARD_JAR"
    fi

    nohup java -jar "$JAR" > "$LOG_DIR/$NAME.log" 2>&1 &
    PID=$!
    PIDS+=($PID)
    echo $PID > "$LOG_DIR/$NAME.pid"
    log "$NAME 已启动 (PID: $PID, 端口: $PORT)"
    sleep 2
done

# 保存所有 PID
echo "${PIDS[@]}" > "$LOG_DIR/all.pids"

# 等待服务注册到 Nacos
info "等待服务注册到 Nacos..."
sleep 10

# 验证服务是否启动成功
echo ""
info "验证服务状态..."
ALL_OK=true
for svc in "${SERVICES[@]}"; do
    IFS=':' read -r NAME PORT JAR <<< "$svc"
    if curl -s http://127.0.0.1:$PORT/actuator/health >/dev/null 2>&1; then
        log "$NAME ($PORT) — 正常"
    else
        warn "$NAME ($PORT) — 未响应 (可能仍在启动中)"
        ALL_OK=false
    fi
done

# ============================================================
# Step 6: 启动前端
# ============================================================
echo ""
info "正在启动前端开发服务器..."
cd "$PROJECT_DIR/frontend"

nohup npm run dev > "$LOG_DIR/frontend.log" 2>&1 &
FRONTEND_PID=$!
echo $FRONTEND_PID > "$LOG_DIR/frontend.pid"
log "前端已启动 (PID: $FRONTEND_PID)"

# 等待前端就绪
sleep 4

# ============================================================
# Step 7: 汇总
# ============================================================
echo ""
echo "=============================================="
echo "  🎉 起点中文网 启动完成！"
echo "=============================================="
echo ""
echo "  前端页面:     http://localhost:3000"
echo "  API 网关:     http://localhost:8080"
echo "  Nacos 控制台: http://localhost:8848/nacos  (nacos/nacos)"
echo ""
echo "  微服务端口:"
echo "    Gateway:    8080"
echo "    用户服务:   8081"
echo "    小说服务:   8082"
echo "    阅读服务:   8083"
echo ""
echo "  测试账号: admin / 123456"
echo ""
echo "  日志目录: $LOG_DIR"
echo "  停止命令: bash stop.sh"
echo "=============================================="
echo ""

# 保持脚本运行，实时显示日志
info "按 Ctrl+C 停止所有服务"
echo ""

# tail 所有日志
tail -f "$LOG_DIR/novel-gateway.log" \
        "$LOG_DIR/novel-service-user.log" \
        "$LOG_DIR/novel-service-novel.log" \
        "$LOG_DIR/novel-service-reading.log" \
        "$LOG_DIR/frontend.log" 2>/dev/null
