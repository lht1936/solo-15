# GitHub Client

基于Java技术栈的GitHub桌面客户端，支持Git仓库管理、分支操作、提交和推送功能。

## 功能特性

### 1. GitHub认证
- 使用GitHub Personal Access Token进行身份验证
- 安全的token验证机制
- 显示当前登录用户信息

### 2. 多项目管理
- 添加本地Git仓库
- 项目列表保存和加载
- 在多个项目间快速切换

### 3. 分支管理
- 查看所有本地分支
- 显示当前所在分支
- 快速切换分支

### 4. 提交和推送
- 查看已修改的文件列表
- 输入提交信息并提交
- 推送到远程仓库
- 从远程仓库拉取更新

### 5. 提交历史
- 查看最近的提交记录

## 技术栈

- **Java 17** - 编程语言
- **JavaFX** - GUI框架
- **JGit** - Git操作库
- **OkHttp** - HTTP客户端
- **Gson** - JSON处理
- **Maven** - 构建工具

## 快速开始

### 前置要求
- JDK 17 或更高版本
- Maven 3.6+

### 编译项目
```bash
mvn clean compile
```

### 运行应用

#### 方式1: 使用启动脚本 (推荐)
```bash
chmod +x run.sh
./run.sh
```
然后选择运行模式（GUI或命令行）

#### 方式2: GUI模式
```bash
mvn javafx:run -Dprism.order=sw
```

#### 方式3: 命令行模式 (推荐用于无GUI环境)
```bash
mvn -Pcli exec:java
```

### macOS启动问题解决

#### 常见问题与解决方法

**问题1: 启动后看不到窗口（最常见）**

**解决方案:** 使用纯代码版本（已设为默认）：
```bash
./run.sh
# 选择选项1 (推荐)
```

或者直接运行：
```bash
mvn compile javafx:run
```

**问题2: 退出码134（JVM崩溃）**

尝试以下方式之一：
```bash
# 方式1: 使用软件渲染（推荐）
mvn javafx:run -Dprism.order=sw

# 方式2: 使用纯代码版本
mvn javafx:run -Djavafx.mainClass=com.githubclient.GitHubClientCode

# 方式3: 使用exec插件
mvn exec:java -Dexec.mainClass="com.githubclient.GitHubClientCode" -Dprism.order=sw -Djava.awt.headless=false
```

**问题3: JavaFX初始化失败**

检查Java版本并使用模块路径：
```bash
# 确保使用Java 17+
java -version

# 使用纯代码版本（最稳定）
mvn compile javafx:run -Djavafx.mainClass=com.githubclient.GitHubClientCode
```

**问题4: IDE沙箱环境限制**

注意：IDE沙箱环境可能不支持JavaFX图形界面。建议：
1. 在本地终端中运行命令
2. 使用命令行版本（无需JavaFX）

#### 可用的GUI版本

1. **纯代码版本 (GitHubClientCode)** - **推荐**
   - 不使用FXML，直接用Java代码构建UI
   - 兼容性最好，启动最稳定

2. **FXML版本 (GitHubClientApp)**
   - 使用FXML布局文件
   - 如果纯代码版本有问题可以尝试

#### 使用命令行版本（无需JavaFX）

如果GUI一直无法启动，可以使用纯命令行版本：
```bash
mvn -Pcli exec:java
```

#### 启用调试日志

如果问题仍然存在，启用调试日志来查看详细错误：
```bash
mvn javafx:run -Djavafx.verbose=true -Dprism.verbose=true
```

### 打包JAR
```bash
mvn package
```

## 使用说明

### 1. 获取GitHub Personal Access Token
1. 登录 GitHub
2. 进入 Settings → Developer settings → Personal access tokens
3. 生成新token，勾选 `repo` 权限
4. 复制生成的token

### 2. 登录
- 在应用顶部的输入框中输入GitHub Personal Access Token
- 点击"Login"按钮进行认证
- 认证成功后会显示用户名

### 3. 添加项目
- 点击"Add Project"按钮
- 选择本地的Git仓库目录
- 项目会自动添加到项目列表中

### 4. 分支操作
- 从左侧分支列表选择分支
- 点击"Checkout Branch"切换分支
- 当前分支会高亮显示

### 5. 提交和推送
- 在"Changed Files"查看修改的文件
- 在"Commit Message"输入框填写提交信息
- 点击"Commit"按钮提交更改
- 点击"Push"按钮推送到远程仓库
- 点击"Pull"按钮从远程拉取更新

## 项目结构

```
solo-15/
├── src/main/
│   ├── java/com/githubclient/
│   │   ├── GitHubClientApp.java      # 主应用入口 (JavaFX)
│   │   ├── Launcher.java            # 启动器
│   │   ├── cli/
│   │   │   └── CliMain.java         # CLI入口 (无需JavaFX)
│   │   ├── controller/
│   │   │   └── MainController.java  # 主界面控制器
│   │   ├── model/
│   │   │   ├── GitProject.java     # Git项目模型
│   │   │   └── GitUser.java        # Git用户模型
│   │   └── service/
│   │       ├── GitService.java        # Git操作服务
│   │       ├── GitHubAuthService.java # GitHub认证服务
│   │       └── ProjectManager.java  # 项目管理服务
│   └── resources/
│       ├── fxml/
│       │   └── main.fxml              # 界面布局
│       └── styles/
│           └── style.css                # 样式文件
├── run.sh                             # 启动脚本
├── pom.xml                            # Maven配置
└── README.md
```

## 数据存储

项目配置信息存储在用户主目录下的 `~/.githubclient/projects.json` 文件中。

## 注意事项

1. 首次使用前需要先通过GitHub认证
2. 确保本地Git仓库已经配置了远程仓库
3. Personal Access Token需要具有足够的仓库操作权限
4. CLI版本无需JavaFX，可以在任何环境运行

## License

MIT License
