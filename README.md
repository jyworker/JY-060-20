# TankB - 多人在线坦克对战游戏

TankB 是一款多人在线坦克对战游戏（Tank Wars 风格），支持实时 PvP 对战匹配、虚拟商店、ELO 评级系统和后台管理功能。

## 功能特性

- **用户认证**: 注册、登录、JWT 鉴权、验证码
- **实时 PvP 对战**: WebSocket 实时通信，基于 ELO 评分的匹配系统
- **游戏引擎**: 随机地图生成、坦克移动、技能攻击、三种难度模式、随机道具刷新
- **虚拟商店**: 坦克皮肤购买与装备、技能购买
- **评级与记录**: 游戏历史、Rating 变化、难度记录、排行榜
- **后台管理**: 用户管理、皮肤管理、技能管理、游戏参数管理、网站信息配置、更新公告管理

## 技术栈

### 后端
- Java 8, Spring Boot 2.7.5
- Spring Security + JWT
- Spring WebSocket
- MyBatis-Plus 3.5.2
- MySQL 8.0, Redis
- Aliyun OSS (图片存储)

### 前端
- Vue 3, Vue Router 4, Vuex 4
- Bootstrap 5, Axios, jQuery

## 项目结构

```
TankB/
├── backendcloud/                # 后端多模块 Maven 项目
│   ├── backend/                 # 主后端服务 (端口 4000)
│   └── matchingsystem/          # 匹配系统服务 (端口 4001)
├── myweb/                       # Vue.js 前端
└── LICENSE                      # Apache 2.0
```

## 环境要求

- JDK 8
- Maven
- Node.js / npm
- MySQL
- Redis

## 构建与运行

### 后端

1. 在 `backendcloud/backend/src/main/resources/application.properties` 中配置数据库：

```properties
spring.datasource.username=root
spring.datasource.password=123456
spring.datasource.url=jdbc:mysql://localhost:3306/tank?serverTimezone=Asia/Shanghai&useUnicode=true&characterEncoding=utf-8
spring.redis.host=127.0.0.1
spring.redis.port=6379
```

2. 构建项目：

```bash
cd backendcloud
mvn clean package
```

3. 启动匹配系统（端口 4001）：

```bash
java -jar matchingsystem/target/matchingsystem-0.0.1-SNAPSHOT.jar
```

4. 启动主后端（端口 4000）：

```bash
java -jar backend/target/backend-0.0.1-SNAPSHOT.jar
```

### 前端

```bash
cd myweb
npm install
npm run serve       # 开发模式
npm run build       # 生产构建
```

## 配置说明

| 配置项 | 说明 |
| --- | --- |
| MySQL 数据库 | 创建名为 `tank` 的数据库 |
| Redis | 本地运行于 localhost:6379 |
| Aliyun OSS | 配置图片上传凭证（`Oss.java`） |
| 服务通信 | 后端(4000) 与匹配系统(4001) 通过 REST 通信 |

## 数据库表

`user`, `skin`, `skill`, `record`, `game_parameter`, `user_skin`, `user_skill`, `user_using_skill`, `code`, `web_message`, `recent_update`
