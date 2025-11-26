# 使用官方 Playwright-Java Docker image 作為 base image
FROM mcr.microsoft.com/playwright/java:v1.48.0-jammy

# 設定工作目錄
WORKDIR /app

# 安裝 Maven 和 Java 21 (Spring Boot 4.0 最新穩定支援版本)
RUN apt-get update && \
    apt-get install -y maven openjdk-21-jdk && \
    apt-get clean && \
    rm -rf /var/lib/apt/lists/*

# 設定 Java 21 環境變數
ENV JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64
ENV PATH="${JAVA_HOME}/bin:${PATH}"

# 複製 Maven 配置文件
COPY pom.xml .

# 下載依賴（利用 Docker layer caching）
RUN mvn dependency:go-offline -B

# 複製應用程式源碼
COPY src ./src

# 編譯應用程式
RUN mvn clean package -DskipTests

# 使用 Maven 執行 Playwright CLI 安裝 Chromium（在 build 階段）
RUN mvn exec:java -Dexec.mainClass="com.microsoft.playwright.CLI" \
    -Dexec.args="install chromium" -Dexec.cleanupDaemonThreads=false || true

# 建立截圖存儲目錄
RUN mkdir -p /app/screenshots

# 暴露應用程式端口
EXPOSE 8009

# 設定環境變數
ENV SPRING_PROFILES_ACTIVE=docker
ENV PLAYWRIGHT_SKIP_BROWSER_DOWNLOAD=1

# 啟動應用程式
CMD ["java", "-jar", "target/business-analysis-report-1.0.0.jar"]
