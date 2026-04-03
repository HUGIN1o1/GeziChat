# 基础镜像
FROM eclipse-temurin:8-jdk-alpine
  
# 指定工作目录
WORKDIR /app
  
# 将 jar 包添加到工作目
ADD target/AuthenService-0.0.1-SNAPSHOT.jar .
  
# 暴露端口, Auth端口8089
EXPOSE 8089
  
# 启动命令
ENTRYPOINT ["java","-jar","/app/AuthenService-0.0.1-SNAPSHOT.jar","--spring.profiles.active=prod"]