# FoodOnline 一键部署指南

## 环境要求
- Docker
- Docker Compose

## 快速部署

1. 克隆项目到本地
2. 在项目根目录下创建 `.env` 文件（可选）
3. 运行以下命令：

```bash
docker compose up -d
```

## 彻底终止
```bash
docker-compose down
```

## 环境变量配置

项目支持通过 `.env` 文件自定义配置，创建 `.env` 文件并添加以下变量：

```env
# 后端服务地址（在Docker Compose环境中使用服务名）
VITE_BACKEND_URL=http://backend:8080

# 数据库密码
MYSQL_ROOT_PASSWORD=159357
SPRING_DATASOURCE_PASSWORD=159357

# Redis密码
REDIS_PASSWORD=159357
SPRING_REDIS_PASSWORD=159357
```

## 访问地址

### 本地访问
- 前端：http://localhost:5173
- 后端API：http://localhost:8080
- API文档：http://localhost:8080/doc.html

### 其他机器访问
在其他机器上，使用部署机器的局域网IP地址访问：
- 前端：http://[部署机器IP]:5173
- 后端API：http://[部署机器IP]:8080
- API文档：http://[部署机器IP]:8080/doc.html

例如：http://192.168.1.100:5173

## 注意事项

1. 所有服务都使用Docker内部网络通信，不依赖外部IP
2. 数据库和Redis数据会持久化到Docker卷中
3. 首次启动会自动初始化数据库结构和初始数据
4. 确保部署机器的防火墙允许5173和8080端口的入站连接
5. 所有前端API请求都使用相对路径，通过Vite代理转发到后端，无需修改代码即可在不同环境中部署