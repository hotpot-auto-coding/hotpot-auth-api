# SonarQube扫描说明

## 前提条件

1. 确保SonarQube服务器已启动并运行在 `http://localhost:9000`
2. 默认用户名：`admin`，密码：`admin`
3. 确保Maven已安装并配置正确

## 快速开始

### Windows系统
直接双击运行 `run-sonar.bat` 文件

### Linux/Mac系统
```bash
chmod +x run-sonar.sh
./run-sonar.sh
```

### 手动执行Maven命令
```bash
mvn clean verify sonar:sonar ^
  -Dsonar.host.url=http://localhost:9000 ^
  -Dsonar.login=admin ^
  -Dsonar.password=admin ^
  -Dsonar.projectKey=hotpot-auth-api ^
  -Dsonar.projectName=Hotpot_Auth_API ^
  -Dsonar.sources=src/main/java ^
  -Dsonar.tests=src/test/java ^
  -Dsonar.java.binaries=target/classes ^
  -Dsonar.junit.reportPaths=target/surefire-reports
```

## 配置说明

### pom.xml配置
已在pom.xml中添加了以下配置：
- **JaCoCo插件**：用于生成代码覆盖率报告
- **SonarQube插件**：用于代码质量扫描
- **SonarQube属性**：配置了Java版本和覆盖率报告路径

### sonar-project.properties配置
已创建配置文件，包含以下设置：
- 项目密钥：`hotpot-auth-api`
- 项目名称：`Hotpot Auth API`
- 源代码路径：`src/main/java`
- 测试代码路径：`src/test/java`
- 编译后的类文件：`target/classes`
- JaCoCo覆盖率报告：`target/site/jacoco/jacoco.xml`

## 扫描结果

扫描完成后，访问 `http://localhost:9000` 查看以下信息：
- 代码质量评分
- 代码覆盖率
- 代码复杂度
- 代码重复率
- 潜在的bug和代码异味
- 安全漏洞

## 常见问题

### 1. SonarQube服务器连接失败
- 确保SonarQube服务器已启动
- 检查防火墙设置
- 确认URL和端口配置正确

### 2. 认证失败
- 检查用户名和密码是否正确
- 确认用户权限是否足够

### 3. 扫描失败
- 确保代码编译成功
- 检查测试是否全部通过
- 查看日志文件获取详细错误信息

## 持续集成

可以将SonarQube扫描集成到CI/CD流程中：

### GitHub Actions示例
```yaml
- name: SonarQube Scan
  run: mvn sonar:sonar -Dsonar.host.url=${{ secrets.SONAR_HOST_URL }} -Dsonar.login=${{ secrets.SONAR_TOKEN }}
```

### Jenkins Pipeline示例
```groovy
stage('SonarQube Analysis') {
    steps {
        withSonarQubeEnv('MySonarQube') {
            sh 'mvn clean verify sonar:sonar'
        }
    }
}
```

## 质量门禁

可以在SonarQube中设置质量门禁，确保代码质量达到标准：
- 代码覆盖率 > 80%
- 代码重复率 < 3%
- 代码异味 < 50
- 无阻断性问题
- 无严重安全漏洞
