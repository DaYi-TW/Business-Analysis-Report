# Business Analysis Report - Spring Boot Application

這是一個使用 Spring Boot 3.2.0 建立的商業分析報告系統。

## 技術棧

- **Java**: 25
- **Spring Boot**: 3.2.0
- **Database**: H2 (開發環境)
- **Build Tool**: Maven
- **Browser Automation**: Playwright 1.53.0
- **其他依賴**: 
  - Spring Web
  - Spring Data JPA
  - Lombok
  - Spring DevTools

## 專案結構

```
Business Analysis Report/
├── src/
│   ├── java/
│   │   └── com/example/businessanalysis/
│   │       ├── BusinessAnalysisApplication.java (主程式)
│   │       └── controller/
│   │           └── HelloController.java (範例控制器)
│   └── main/
│       └── resources/
│           └── application.properties (配置文件)
└── pom.xml (Maven 配置)
```

## 快速開始

### 1. 編譯專案
```bash
mvn clean install
```

### 2. 運行應用程式
```bash
mvn spring-boot:run
```

### 3. 訪問應用程式

應用程式將在 `http://localhost:8080` 啟動

#### API 端點:
- **Hello API**: http://localhost:8009/api/hello
- **Health Check**: http://localhost:8009/api/health
- **Screenshot API (全頁)**: http://localhost:8009/api/screenshot?url=https://www.google.com
- **Screenshot API (元素)**: http://localhost:8009/api/screenshot?url=https://www.google.com&cssClass=content
- **H2 Console**: http://localhost:8009/h2-console

### H2 資料庫連線資訊
- **JDBC URL**: jdbc:h2:mem:testdb
- **Username**: sa
- **Password**: (留空)

## 開發說明

- 使用 Spring DevTools 支援熱重載
- JPA 自動建立資料表 (ddl-auto=update)
- SQL 語句會在控制台顯示 (show-sql=true)
- 日誌級別已配置為 DEBUG

## 下一步

你可以開始:
1. 建立 Entity 類別來定義資料模型
2. 建立 Repository 介面來處理資料存取
3. 建立 Service 層來實現業務邏輯
4. 建立更多 Controller 來處理 HTTP 請求

## Docker 部署

### 使用 Docker Compose 啟動（推薦）

```bash
# 建立並啟動容器
docker-compose up -d

# 查看日誌
docker-compose logs -f

# 停止容器
docker-compose down
```

### 手動 Docker 命令

```bash
# 建立映像
docker build -t business-analysis-report .

# 運行容器
docker run -d -p 8009:8009 --name business-analysis-report business-analysis-report

# 查看日誌
docker logs -f business-analysis-report

# 停止並移除容器
docker stop business-analysis-report
docker rm business-analysis-report
```

### 測試截圖功能

```bash
# 全頁截圖
curl "http://localhost:8009/api/screenshot?url=https://www.google.com"

# 特定元素截圖
curl "http://localhost:8009/api/screenshot?url=https://www.google.com&cssClass=content"
```

截圖檔案會保存在 `screenshots/` 目錄中。

---
建立日期: 2025-11-26
