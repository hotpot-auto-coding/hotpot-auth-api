# VSCode SonarLint 配置说明

## 前提条件

1. 安装 [VSCode](https://code.visualstudio.com/)
2. 安装 [Java Extension Pack](https://marketplace.visualstudio.com/items?itemName=vscjava.vscode-java-pack)
3. 安装 [SonarLint](https://marketplace.visualstudio.com/items?itemName=SonarSource.sonarlint-vscode) 插件

## 安装步骤

### 1. 安装VSCode插件

在VSCode中打开扩展面板（`Ctrl+Shift+X`），搜索并安装以下插件：

- **SonarLint** - 代码质量检查
- **Extension Pack for Java** - Java开发支持
- **Maven for Java** - Maven项目管理
- **Lombok Annotations Support for VS Code** - Lombok支持
- **Spring Boot Extension Pack** - Spring Boot支持

### 2. 配置SonarLint

#### 连接模式（推荐）

1. 打开VSCode设置（`Ctrl+,`）
2. 搜索 `SonarLint`
3. 配置以下选项：
   - `SonarLint: Connected Mode: Project Key` = `hotpot-auth-api`
   - `SonarLint: Connected Mode: Server Url` = `http://localhost:9000`
   - `SonarLint: Connected Mode: Organization` = （留空）

4. 点击SonarLint状态栏图标，选择"Connect to SonarQube"
5. 输入用户名：`admin`，密码：`admin`

#### 独立模式

如果不连接SonarQube服务器，SonarLint会使用内置规则进行代码检查。

## 配置文件说明

### .vscode/settings.json

已创建的配置包含：

```json
{
  "sonarlint.connectedMode.projectKey": "hotpot-auth-api",
  "sonarlint.connectedMode.projectName": "Hotpot Auth API",
  "sonarlint.connectedMode.serverUrl": "http://localhost:9000",
  "sonarlint.java.sourceVersion": "17",
  "sonarlint.java.targetVersion": "17",
  "sonarlint.exclusions": [
    "**/entity/**",
    "**/mapper/**",
    "**/dto/**",
    "**/vo/**"
  ]
}
```

**配置说明：**
- `projectKey`: 项目唯一标识符
- `projectName`: 项目显示名称
- `serverUrl`: SonarQube服务器地址
- `java.sourceVersion`: Java源代码版本
- `java.targetVersion`: Java目标版本
- `exclusions`: 排除检查的目录

### .vscode/extensions.json

已创建的扩展推荐列表，包含：
- SonarLint
- Java Extension Pack
- Maven for Java
- Lombok Annotations Support
- Spring Boot Extension Pack

## 使用方法

### 实时代码检查

1. 打开Java文件
2. SonarLint会自动分析代码
3. 问题会显示在编辑器中：
   - 红色波浪线：错误
   - 黄色波浪线：警告
   - 蓝色波浪线：代码异味

### 查看所有问题

1. 点击左侧活动栏的SonarLint图标
2. 查看所有检测到的问题
3. 可以按严重程度、规则等过滤

### 修复问题

1. 点击问题查看详细说明
2. 查看规则描述和修复建议
3. 应用自动修复（如果可用）
4. 或手动修复代码

### 忽略问题

1. 右键点击问题
2. 选择"Disable Rule"或"Issue on This Line"
3. 选择忽略范围（当前行、当前文件、整个项目）

## 规则配置

### 自定义规则级别

在 `.vscode/settings.json` 中配置：

```json
{
  "sonarlint.rules": {
    "java:S1192": {
      "level": "off"
    },
    "java:S1172": {
      "level": "warning"
    },
    "java:S106": {
      "level": "info"
    }
  }
}
```

**规则级别：**
- `off`: 关闭规则
- `info`: 信息级别
- `minor`: 次要问题
- `major`: 主要问题
- `critical`: 严重问题
- `blocker`: 阻断性问题

### 常用规则

| 规则ID | 描述 | 默认级别 |
|---------|------|---------|
| java:S1192 | 字符串字面量重复 | minor |
| java:S1172 | 未使用的方法参数 | minor |
| java:S106 | 使用System.out | minor |
| java:S1118 | 工具类应该有私有构造函数 | major |
| java:S2259 | 空指针解引用 | critical |
| java:S2699 | 测试方法没有断言 | major |

## 最佳实践

### 1. 定期同步规则

连接到SonarQube服务器后，定期同步规则配置：
- 点击SonarLint状态栏
- 选择"Update Server Binding"

### 2. 使用代码质量门禁

在SonarQube中设置质量门禁，SonarLint会显示是否达标：
- 代码覆盖率 > 80%
- 代码重复率 < 3%
- 无阻断性问题

### 3. 团队协作

- 团队成员使用相同的SonarQube服务器
- 共享项目配置文件（.vscode/settings.json）
- 定期审查代码质量问题

### 4. 持续改进

- 关注主要和严重问题
- 逐步修复代码异味
- 提高测试覆盖率

## 故障排除

### 1. 无法连接到SonarQube

**问题：** 显示"Connection failed"

**解决方案：**
- 确认SonarQube服务器运行在 `http://localhost:9000`
- 检查防火墙设置
- 验证用户名和密码

### 2. 没有显示问题

**问题：** SonarLint没有检测到问题

**解决方案：**
- 确认Java文件已打开
- 检查是否在排除目录中
- 查看SonarLint输出日志

### 3. 性能问题

**问题：** SonarLint导致VSCode变慢

**解决方案：**
- 减少分析范围（使用exclusions）
- 关闭实时分析，改为手动触发
- 增加VSCode内存限制

### 4. 规则不生效

**问题：** 自定义规则配置没有生效

**解决方案：**
- 检查规则ID是否正确
- 重启VSCode
- 清除SonarLint缓存

## 快捷键

| 快捷键 | 功能 |
|---------|------|
| `Ctrl+Shift+P` | 打开命令面板 |
| `Ctrl+Shift+M` | 显示所有问题 |
| `F8` | 跳转到下一个问题 |
| `Shift+F8` | 跳转到上一个问题 |

## 相关资源

- [SonarLint官方文档](https://docs.sonarsource.com/sonarlint/)
- [SonarQube官方文档](https://docs.sonarqube.org/)
- [VSCode Java扩展文档](https://code.visualstudio.com/docs/java/java-tutorial)
- [Spring Boot最佳实践](https://spring.io/guides/gs/spring-boot/)
