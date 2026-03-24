#!/bin/bash

# SonarQube扫描脚本

echo "开始SonarQube代码质量扫描..."

# 设置SonarQube服务器地址
export SONAR_HOST_URL=http://localhost:9000

# 设置SonarQube认证信息
export SONAR_LOGIN=admin
export SONAR_PASSWORD=admin

# 执行Maven构建和SonarQube扫描
mvn clean verify sonar:sonar \
    -Dsonar.host.url=$SONAR_HOST_URL \
    -Dsonar.login=$SONAR_LOGIN \
    -Dsonar.password=$SONAR_PASSWORD \
    -Dsonar.projectKey=hotpot-auth-api \
    -Dsonar.projectName=Hotpot_Auth_API \
    -Dsonar.sources=src/main/java \
    -Dsonar.tests=src/test/java \
    -Dsonar.java.binaries=target/classes \
    -Dsonar.junit.reportPaths=target/surefire-reports

echo "SonarQube扫描完成！"
echo "请访问 http://localhost:9000 查看扫描结果"
