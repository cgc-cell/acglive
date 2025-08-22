# 基础镜像
FROM openjdk:8-jdk

# 指定工作目录
WORKDIR /app

# 将 jar 包添加到工作目录
ADD target/acglive-gateway-1.0.jar .

# 暴露端口
EXPOSE 8101

# 启动命令
ENTRYPOINT ["java", "-Xms256m", "-Xmx512m", "-jar", "/app/acglive-gateway-1.0.jar"]
