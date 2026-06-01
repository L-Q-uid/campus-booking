# CampusBook 校园场地预约平台

CampusBook 是一个适合放入后端开发实习简历的校园场地预约项目。用户可以筛选自习室、研讨室、机房和活动场地，提交预约，查询个人记录并取消预约。

![Java](https://img.shields.io/badge/Java-17-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.0.6-6DB33F)
![MySQL](https://img.shields.io/badge/MySQL-8.4-4479A1)
![Redis](https://img.shields.io/badge/Redis-7.4-DC382D)

## 技术栈

- 后端：Java 17、Spring Boot、Spring MVC、Spring Data JPA
- 数据库：MySQL，开发演示模式使用 H2
- 缓存与并发控制：Redis 缓存、Redis 分布式锁
- 前端：HTML、CSS、JavaScript
- 工程化：Maven Wrapper、Docker Compose、GitHub Actions

## 核心功能

- 按名称、位置、设施和场地类型筛选
- 提交预约并校验参数
- 检测同一场地的时间段冲突
- 限制每位同学最多保留 3 个有效预约
- 按学号查询个人预约记录
- 取消已有预约
- 提供统一异常响应和健康检查接口

## 快速启动

### 本地演示模式

无需安装 MySQL 和 Redis。默认使用 H2 内存数据库、本地缓存和进程内锁：

```powershell
powershell -ExecutionPolicy Bypass -File .\scripts\run.ps1
```

浏览器打开：<http://localhost:8080>

### 完整生产模式

已安装 Docker Desktop 时，可以一次启动应用、MySQL 和 Redis：

```bash
docker compose up --build
```

浏览器打开：<http://localhost:8080>

## 测试

```powershell
powershell -ExecutionPolicy Bypass -File .\scripts\test.ps1
```

测试覆盖创建预约、取消预约、时间冲突检测和单用户预约数量限制。

## 关键设计

### 时间冲突检测

两个预约区间存在重叠的条件是：

```text
newStart < existingEnd AND newEnd > existingStart
```

系统在数据库查询层完成冲突判断，避免先取出全部记录再逐条比对。

### 并发控制

- 默认演示模式使用 `ReentrantLock`，方便没有额外服务时直接启动。
- `prod` 模式使用 Redis `SETNX` 和过期时间实现分布式锁。
- 锁粒度为“场地 + 日期”，不同场地的预约请求可以并行处理。

### 双模式配置

- 默认配置：H2 + 本地缓存 + 本地锁，便于快速演示。
- `prod` 配置：MySQL + Redis 缓存 + Redis 分布式锁，便于部署和扩展。

## API

详细说明见 [docs/api.md](docs/api.md)。

| 方法 | 地址 | 用途 |
| --- | --- | --- |
| `GET` | `/api/venues?keyword=&type=` | 搜索场地 |
| `GET` | `/api/bookings?studentId=20260001` | 查询个人预约 |
| `POST` | `/api/bookings` | 新增预约 |
| `DELETE` | `/api/bookings/{id}` | 取消预约 |
| `GET` | `/actuator/health` | 服务健康检查 |

## 项目结构

```text
src/main/java/com/resume/campusbooking/
├─ config/        初始化数据
├─ domain/        JPA 实体
├─ dto/           请求与响应模型
├─ exception/     统一异常处理
├─ repository/    数据访问
├─ service/       业务逻辑、缓存和锁
└─ web/           REST API
```

## 简历描述参考

**CampusBook 校园场地预约平台**：基于 Spring Boot、MySQL 和 Redis 独立实现校园场地预约系统，支持场地筛选、预约提交、记录查询和取消预约；使用数据库条件查询检测时间区间冲突，通过 Redis 分布式锁控制同一场地并发预约，并使用 Redis 缓存场地列表；使用 Docker Compose 编排应用、MySQL 与 Redis，通过 GitHub Actions 自动执行测试。
