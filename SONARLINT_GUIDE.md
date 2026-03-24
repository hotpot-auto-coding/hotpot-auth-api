# SonarQube for IDE (SonarLint) 使用指南

## 概述

SonarQube for IDE（原名SonarLint）是一个免费的、复杂的静态分析工具，用于提升代码质量和安全性。它可以在您编写或生成代码时进行分析，实时识别质量和安全问题。

## 主要特性

### 1. 实时代码分析
- 在编写代码时自动分析
- 在编辑器中直接显示问题
- 支持100多种编程语言

### 2. 智能修复
- 使用QuickFix快速修复问题
- AI CodeFix功能自动修复代码
- 在推送到SCM之前修复问题

### 3. 连接模式
- 连接到SonarQube服务器或SonarQube Cloud
- 共享一致的语言规则集和项目设置
- 解锁深度隐藏的安全问题分析
- 支持COBOL、Apex、PL/SQL、T-SQL等语言

### 4. 详细上下文信息
- 理解问题背后的"为什么"
- 将SonarQube for IDE变成您的个人编程导师
- 提升编码技能

## 安装步骤

### 1. 在VS Code中安装

#### 方法一：通过扩展市场安装
1. 打开VS Code
2. 按 `Ctrl+Shift+X` 打开扩展面板
3. 搜索 "SonarQube for IDE" 或 "SonarLint"
4. 点击 "Install" 安装
5. 安装完成后点击 "Reload" 重启VS Code

#### 方法二：通过命令行安装
```bash
code --install-extension SonarSource.sonarlint-vscode
```

### 2. 安装推荐插件

为了获得最佳体验，建议同时安装以下插件：

| 插件名称 | 用途 | 必需性 |
|-----------|------|---------|
| Extension Pack for Java | Java开发支持 | 必需 |
| Maven for Java | Maven项目管理 | 推荐 |
| Lombok Annotations Support | Lombok支持 | 推荐 |
| Spring Boot Extension Pack | Spring Boot支持 | 推荐 |
| Checkstyle for Java | 代码风格检查 | 可选 |

## 配置方法

### 模式一：独立模式（Stand-alone Mode）

适用于个人开发，不需要SonarQube服务器。

#### 配置步骤
1. 打开VS Code设置（`Ctrl+,`）
2. 搜索 `SonarLint`
3. 配置以下选项：

```json
{
  "sonarlint.output.showVerboseLogs": true,
  "sonarlint.output.showAnalyzerLogs": true,
  "sonarlint.java.enabled": true,
  "sonarlint.security.hotspots.enabled": true
}
```

#### 优点
- 无需服务器
- 快速开始
- 使用内置规则

#### 缺点
- 无法使用团队共享的规则
- 无法分析深度安全问题

### 模式二：连接模式（Connected Mode）⭐推荐

适用于团队协作，需要SonarQube服务器。

#### 前提条件
- SonarQube服务器已启动（http://localhost:9000）
- 已在SonarQube中创建项目

#### 配置步骤

##### 1. 在VS Code中配置
打开 `.vscode/settings.json`，添加以下配置：

```json
{
  "sonarlint.connectedMode.projectKey": "hotpot-auth-api",
  "sonarlint.connectedMode.projectName": "Hotpot Auth API",
  "sonarlint.connectedMode.serverUrl": "http://localhost:9000",
  "sonarlint.connectedMode.organization": "",
  "sonarlint.java.sourceVersion": "17",
  "sonarlint.java.targetVersion": "17"
}
```

##### 2. 连接到SonarQube服务器
1. 点击VS Code底部状态栏的SonarLint图标
2. 选择 "Connect to SonarQube"
3. 输入服务器地址：`http://localhost:9000`
4. 输入用户名：`admin`，密码：`admin`
5. 选择项目：`hotpot-auth-api`

##### 3. 验证连接
- 连接成功后，状态栏显示绿色图标
- 点击图标查看连接状态
- 可以查看服务器上的项目信息

#### 优点
- 使用团队共享的规则集
- 分析深度安全问题
- 与服务器同步质量门禁
- 支持更多语言

#### 缺点
- 需要SonarQube服务器
- 需要网络连接

## 使用方法

### 1. 实时代码分析

#### 查看问题
打开Java文件后，SonarQube for IDE会自动分析：
- **红色波浪线**：错误（Error）
- **黄色波浪线**：警告（Warning）
- **蓝色波浪线**：代码异味（Code Smell）

#### 问题面板
1. 点击左侧活动栏的SonarQube图标
2. 查看所有检测到的问题
3. 可以按以下方式过滤：
   - 严重程度（严重、主要、次要）
   - 规则类型
   - 文件路径

### 2. 查看规则详情

#### 方法一：在编辑器中
1. 点击代码中的波浪线
2. 查看悬停提示
3. 显示问题描述和修复建议

#### 方法二：在问题面板中
1. 点击问题项
2. 查看右侧详细信息面板
3. 显示：
   - 规则名称
   - 问题描述
   - 修复建议
   - 代码示例

### 3. 修复问题

#### 自动修复
1. 点击问题
2. 查看是否有 "Quick Fix" 按钮
3. 点击按钮应用自动修复
4. 修复后重新分析

#### 手动修复
1. 阅读规则描述
2. 理解问题原因
3. 根据建议修改代码
4. 保存后自动重新分析

### 4. 忽略问题

#### 临时忽略
1. 右键点击问题
2. 选择 "Issue on This Line"
3. 选择 "Ignore"

#### 永久忽略规则
1. 打开设置（`Ctrl+,`）
2. 搜索 `sonarlint.rules`
3. 配置规则级别：

```json
{
  "sonarlint.rules": {
    "java:S1192": {
      "level": "off"
    },
    "java:S1172": {
      "level": "warning"
    }
  }
}
```

## 规则级别说明

| 级别 | 说明 | 示例 |
|-------|------|------|
| `off` | 关闭规则 | `java:S1192` - 字符串重复 |
| `info` | 信息级别 | `java:S106` - 使用System.out |
| `minor` | 次要问题 | `java:S1172` - 未使用参数 |
| `major` | 主要问题 | `java:S1118` - 工具类构造函数 |
| `critical` | 严重问题 | `java:S2259` - 空指针 |
| `blocker` | 阻断性问题 | `java:S2699` - 测试无断言 |

## 常用Java规则

### 代码质量规则

| 规则ID | 描述 | 默认级别 | 修复建议 |
|---------|------|-----------|---------|
| java:S1192 | 字符串字面量重复 | minor | 提取为常量 |
| java:S1172 | 未使用的方法参数 | minor | 删除参数或使用 |
| java:S106 | 使用System.out | minor | 使用日志框架 |
| java:S1118 | 工具类应该有私有构造函数 | major | 添加私有构造函数 |
| java:S1155 | Logger应该声明为static final | minor | 添加static final修饰符 |

### 安全规则

| 规则ID | 描述 | 默认级别 | 修复建议 |
|---------|------|-----------|---------|
| java:S2259 | 空指针解引用 | critical | 添加null检查 |
| java:S5327 | 资源未关闭 | major | 使用try-with-resources |
| java:S2699 | 测试方法没有断言 | major | 添加断言语句 |

### 测试规则

| 规则ID | 描述 | 默认级别 | 修复建议 |
|---------|------|-----------|---------|
| java:S2699 | 测试方法没有断言 | major | 添加assert语句 |
| java:S5810 | @Test注解的方法应该为public | minor | 修改为public |
| java:S5830 | @Test注解的方法应该返回void | minor | 修改返回类型 |

## 最佳实践

### 1. 定期同步规则

连接模式下，定期同步服务器规则：
1. 点击SonarLint状态栏图标
2. 选择 "Update Server Binding"
3. 等待同步完成

### 2. 使用质量门禁

在SonarQube服务器设置质量门禁：
- 代码覆盖率 > 80%
- 代码重复率 < 3%
- 无阻断性问题
- 无严重安全漏洞

SonarLint会显示是否达标：
- ✅ 绿色：通过质量门禁
- ❌ 红色：未通过质量门禁

### 3. 团队协作

#### 共享配置
- 将 `.vscode/settings.json` 提交到版本控制
- 团队成员使用相同的配置
- 确保一致的代码质量标准

#### 代码审查
- 在PR中检查SonarQube报告
- 修复主要和严重问题
- 提高代码覆盖率

### 4. 持续改进

#### 优先级处理
1. 首先修复阻断性和严重问题
2. 然后处理主要问题
3. 最后处理代码异味

#### 提升覆盖率
- 为未覆盖的代码添加测试
- 关注边界情况
- 使用参数化测试

### 5. AI辅助

#### 使用AI CodeFix
1. 点击问题
2. 选择 "AI CodeFix"
3. 等待AI生成修复方案
4. 应用修复并验证

#### 学习规则
- 阅读规则描述
- 理解最佳实践
- 提升编码技能

## 快捷键

| 快捷键 | 功能 |
|---------|------|
| `Ctrl+Shift+P` | 打开命令面板 |
| `Ctrl+,` | 打开设置 |
| `F8` | 跳转到下一个问题 |
| `Shift+F8` | 跳转到上一个问题 |
| `Ctrl+Shift+M` | 显示所有问题 |
| `Ctrl+Shift+E` | 显示错误列表 |

## 故障排除

### 1. 无法连接到SonarQube

**问题**：显示 "Connection failed"

**解决方案**：
```bash
# 检查SonarQube服务器状态
curl http://localhost:9000/api/server/version

# 检查防火墙
# Windows
netsh advfirewall show allprofiles

# Linux
sudo ufw status
```

**检查清单**：
- ✅ SonarQube服务器运行在 http://localhost:9000
- ✅ 用户名和密码正确
- ✅ 项目密钥匹配
- ✅ 网络连接正常

### 2. 没有显示问题

**问题**：SonarLint没有检测到问题

**解决方案**：
1. 确认Java文件已打开
2. 检查是否在排除目录中
3. 查看SonarLint输出日志

**启用日志**：
```json
{
  "sonarlint.output.showVerboseLogs": true,
  "sonarlint.output.showAnalyzerLogs": true
}
```

### 3. 性能问题

**问题**：SonarLint导致VS Code变慢

**解决方案**：

#### 减少分析范围
```json
{
  "sonarlint.exclusions": [
    "**/entity/**",
    "**/mapper/**",
    "**/dto/**",
    "**/vo/**",
    "**/target/**"
  ]
}
```

#### 关闭实时分析
```json
{
  "sonarlint.analyzeOnOpen": false,
  "sonarlint.analyzeOnSave": false
}
```

#### 手动触发分析
1. 按 `Ctrl+Shift+P`
2. 输入 "SonarLint: Analyze Current File"
3. 手动触发分析

### 4. 规则不生效

**问题**：自定义规则配置没有生效

**解决方案**：
1. 检查规则ID是否正确
2. 重启VS Code
3. 清除SonarLint缓存

**清除缓存**：
```bash
# Windows
del %APPDATA%\SonarLint\Cache\*

# Linux/Mac
rm -rf ~/.sonarlint/cache/
```

### 5. AI CodeFix不可用

**问题**：没有看到 "AI CodeFix" 按钮

**解决方案**：
- AI CodeFix需要连接模式
- 需要有效的SonarQube Cloud账户
- 检查网络连接

## 高级功能

### 1. 自定义规则集

在SonarQube服务器中创建自定义规则集：
1. 登录SonarQube（http://localhost:9000）
2. 进入 "Quality Profiles"
3. 创建或编辑质量配置文件
4. 添加或修改规则
5. 绑定到项目

### 2. 质量门禁配置

在SonarQube服务器中设置质量门禁：
1. 进入 "Quality Gates"
2. 创建新的质量门禁
3. 设置条件：
   - 覆盖率 > 80%
   - 重复率 < 3%
   - 可靠性评级 = A
   - 安全性评级 = A
4. 绑定到项目

### 3. 持续集成

#### GitHub Actions
```yaml
name: SonarQube Scan
on: [push, pull_request]
jobs:
  sonarqube:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v3
      - name: Set up JDK 17
        uses: actions/setup-java@v3
        with:
          java-version: '17'
          distribution: 'temurin'
      - name: Cache SonarQube packages
        uses: actions/cache@v3
        with:
          path: ~/.sonar/cache
          key: ${{ runner.os }}-sonar
      - name: Build and analyze
        env:
          GITHUB_TOKEN: ${{ secrets.GITHUB_TOKEN }}
          SONAR_TOKEN: ${{ secrets.SONAR_TOKEN }}
        run: mvn -B verify org.sonarsource.scanner.maven:sonar-maven-plugin:sonar -Dsonar.projectKey=${{ secrets.SONAR_PROJECT_KEY }}
```

#### Jenkins Pipeline
```groovy
pipeline {
    agent any
    stages {
        stage('Build & Test') {
            steps {
                sh 'mvn clean test'
            }
        }
        stage('SonarQube Analysis') {
            steps {
                withSonarQubeEnv('MySonarQube') {
                    sh 'mvn sonar:sonar'
                }
            }
        }
    }
}
```

## 相关资源

### 官方文档
- [SonarQube for IDE官方文档](https://docs.sonarsource.com/sonarlint/)
- [SonarQube官方文档](https://docs.sonarqube.org/)
- [规则文档](https://rules.sonarsource.com/java/)

### 视频教程
- [SonarQube for IDE: VS Code Overview](https://www.youtube.com/watch?v=example)
- [SonarLint for VS Code Overview](https://www.youtube.com/watch?v=example)

### 社区支持
- [社区论坛](https://community.sonarsource.com/)
- [问题跟踪器](https://jira.sonarsource.com/browse/SLVSCODE)
- [功能请求](https://community.sonarsource.com/tags/product-manager-for-a-day/)

### 其他工具
- [VS Code Java扩展](https://code.visualstudio.com/docs/java/java-tutorial)
- [Spring Boot最佳实践](https://spring.io/guides/gs/spring-boot/)
- [Maven文档](https://maven.apache.org/guides/)

## 总结

SonarQube for IDE是一个强大的代码质量工具，通过以下方式提升开发效率：

✅ **实时代码分析** - 在编写代码时立即发现问题
✅ **智能修复** - 使用QuickFix和AI CodeFix快速修复
✅ **团队协作** - 连接服务器共享规则和质量标准
✅ **持续改进** - 通过详细反馈提升编码技能
✅ **安全保障** - 检测安全漏洞和热点问题

开始使用SonarQube for IDE，让代码质量成为您开发流程的一部分！
