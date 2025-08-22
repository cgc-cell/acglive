# 基础镜像
FROM openjdk:8-jdk

# 指定工作目录
WORKDIR /app

# 下载并安装静态 ffmpeg
RUN curl -L https://johnvansickle.com/ffmpeg/releases/ffmpeg-release-amd64-static.tar.xz -o ffmpeg.tar.xz && \
    tar xvf ffmpeg.tar.xz --strip-components=1 -C /usr/local/bin && \
    rm -f ffmpeg.tar.xz

# 将 jar 包添加到工作目录
COPY target/acglive-resource-1.0.jar .

# 暴露端口
EXPOSE 8104

# 启动命令
ENTRYPOINT ["java", "-Xms256m", "-Xmx512m", "-jar", "/app/acglive-resource-1.0.jar"]
