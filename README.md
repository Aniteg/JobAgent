# JobAgent - 智能求职自动化助手

本项目只是作者旅游回来路上的一个小想法，为了方便自己而做，不是什么有技术含量的工具也不是AI大神。不喜勿喷，求放过！另外，绝对不要去逆向工程，否则会涉及法律问题。

## 项目简介

JobAgent 是一个基于 **自动化控制 + AI对话** 技术的智能求职辅助工具，用于自动化处理招聘平台上的岗位浏览、沟通和记录流程。

**技术定位**：这不是游戏辅助或按键精灵类的工具，而是一个结合了移动端UI自动化测试技术和AI大模型对话的正经技术项目。核心原理是使用 Appium 对 Android 应用进行 UI 自动化测试，模拟人工操作招聘APP，同时后端AI服务生成个性化的沟通话术。

## 效果展示

### 运行效果

![运行效果](run.png)

自动化脚本运行时的终端输出，展示岗位浏览和AI话术生成过程。

### 报告效果

![报告效果](result.png)

生成的岗位匹配报告，包含岗位详情、匹配度分析和沟通建议。

## 技术架构

```
┌─────────────────────────────────────────────────────────────┐
│                      JobAgent                               │
├─────────────────────────────────────────────────────────────┤
│                                                             │
│  ┌─────────────┐    ┌─────────────┐    ┌─────────────┐    │
│  │ BossAuto.py │───▶│ AiAgentChat │───▶│  DeepSeek   │    │
│  │  (Appium)   │    │   (Java)    │    │    API      │    │
│  └─────────────┘    └─────────────┘    └─────────────┘    │
│         │                  │                               │
│         │                  ▼                               │
│         │           ┌─────────────┐                       │
│         │           │ knowledgeBase│                      │
│         │           │   (JSON)    │                       │
│         │           └─────────────┘                       │
│         │                  │                               │
│         ▼                  ▼                               │
│  ┌─────────────┐    ┌─────────────┐    ┌─────────────┐    │
│  │ Boss直聘APP │    │ AiJobReport │    │   MySQL     │    │
│  │  (Android) │    │   (Java)    │    │  (aijob)    │    │
│  └─────────────┘    └─────────────┘    └─────────────┘    │
│                             │                               │
│                             ▼                               │
│                      ┌─────────────┐                       │
│                      │ report.html │                       │
│                      │   (Vue 3)   │                       │
│                      └─────────────┘                       │
│                                                             │
└─────────────────────────────────────────────────────────────┘
```

### 组件说明

| 组件 | 技术栈 | 功能 |
|------|--------|------|
| BossAuto.py | Python + Appium | Android APP自动化控制 |
| AiAgentChat | Spring Boot + MyBatis | AI对话服务，调用DeepSeek生成话术 |
| AiJobReport | Spring Boot + MyBatis | 岗位数据存储和报告生成 |
| knowledgeBase.json | JSON | 个人简历知识库，用于AI生成个性化话术 |
| report.html | Vue 3 + Axios | 报告查询前端页面，输入rpid查看匹配报告 |
| MySQL | 数据库 | 存储岗位信息和匹配报告 |

### 配置文件

| 文件 | 说明 |
|------|------|
| BossAuto.env.example | Python脚本环境变量配置模板 |
| application.yml.example | Spring Boot配置模板 |
| aijob.sql | MySQL数据库初始化脚本 |

### 数据库

| 文件 | 说明 |
|------|------|
| aijob.sql | MySQL数据库初始化脚本，包含 ai_resume_job 和 ai_resume_report 两张表 |

## 平台要求

- **仅支持 Android 平台**（iOS暂不支持）
- **测试设备**：小米 17 Pro（Android 16）
- Appium 基于 UIAutomator2 工作，需要Android 5.0+

## 环境准备

### 1. 安装Python依赖

```bash
pip install appium python-client requests
```

### 2. 安装Appium

**方式一：Node.js方式（推荐）**
```bash
npm install -g appium
# 验证安装
appium --version
```

**方式二：下载桌面客户端**
- 下载地址：https://github.com/appium/appium-desktop/releases

### 3. 安装ADB（Android Debug Bridge）

ADB是Android SDK的工具，如果没有安装：

**Windows（使用Chocolatey）：**
```bash
choco install adb
```

**Windows（手动安装）：**
1. 下载 Android SDK Platform Tools：https://developer.android.com/studio/releases/platform-tools
2. 解压后将目录添加到系统 PATH 环境变量

**验证ADB安装：**
```bash
adb version
# 输出：Android Debug Bridge version x.x.x
```

### 4. 获取设备

**连接真机或模拟器：**

```bash
# 查看已连接设备
adb devices

# 输出示例：
# List of devices attached
# emulator-5554     device          # 模拟器
# 8a9c3d4b         device          # 真机

# 真机需要开启USB调试：
# 设置 -> 开发者选项 -> USB调试
```

### 5. 启动Appium服务

```bash
# 基本启动
appium --address 127.0.0.1 --port 4723

# 带日志输出
appium --address 127.0.0.1 --port 4723 --log-level info

# 如果遇到端口占用
netstat -ano | findstr 4723  # 查看占用端口的进程
taskkill /PID <进程ID> /F     # 结束进程
```

## 启动服务

### 1. 启动后端服务（AiAgentChat + AiJobReport）

两个服务可以部署在同一台机器上：

```bash
# 终端1：启动AI对话服务 (端口8080)
cd AiAgentChat
./mvnw spring-boot:run
# 或打包后运行
# ./mvnw clean package
# java -jar target/AiAgentChat-0.0.1-SNAPSHOT.jar

# 终端2：启动报告服务 (端口8086)
cd AiJobReport
./mvnw spring-boot:run
# 或
# ./mvnw clean package
# java -jar target/AiJobReport-0.0.1-SNAPSHOT.jar
```

### 2. 配置环境变量

```bash
# 设置设备名称（必填）
export DEVICE_NAME="emulator-5554"  # Linux/Mac
# 或
$env:DEVICE_NAME="emulator-5554"    # Windows PowerShell

# 可选配置
export TARGET_CITY="南京"
export MAX_JOBS="10"
export BASE_URL="http://localhost:8080"
export APPIUM_SERVER="http://localhost:4723"
```

### 3. 运行自动化脚本

```bash
python BossAuto.py
```

## 常用ADB命令

```bash
# 设备管理
adb devices                              # 列出连接设备
adb connect <ip:port>                    # 连接网络设备
adb disconnect <ip:port>                 # 断开网络设备
adb kill-server                          # 重启ADB服务
adb start-server                         # 启动ADB服务

# 应用管理
adb shell pm list packages               # 列出已安装包
adb shell pm list packages | grep boss  # 查找Boss直聘
adb shell am start -n <package>/<activity>  # 启动应用

# 文件操作
adb push <local> <remote>                # 推送文件到设备
adb pull <remote> <local>                # 从设备拉取文件

# 日志
adb logcat                               # 查看日志
adb logcat | grep <关键词>               # 过滤日志
adb shell screencap /sdcard/screen.png   # 截图
adb pull /sdcard/screen.png              # 拉取截图

# Shell
adb shell                                # 进入设备shell
adb shell input text "你好"             # 输入文本
adb shell input tap 500 500              # 点击坐标
adb shell input swipe 1000 500 100 500   # 滑动
```

## API接口

| 接口 | 方法 | 说明 |
|------|------|------|
| http://localhost:8080/api/chat/ask | POST | AI问答 |
| http://localhost:8080/job/do | POST | 提交岗位数据 |
| http://localhost:8080/job/report | GET | 生成报告 |

## 配置说明

### 环境变量

| 变量 | 说明 | 默认值 |
|------|------|--------|
| DEVICE_NAME | 设备名称，通过adb devices获取 | 必填 |
| TARGET_CITY | 目标城市 | 南京 |
| MAX_JOBS | 最大处理岗位数 | 10 |
| APPIUM_SERVER | Appium服务地址 | http://localhost:4723 |
| BASE_URL | 后端服务地址 | http://localhost:8080 |

### 配置文件

后端Spring Boot应用配置文件位于各模块的 `src/main/resources/application.yml`

## 注意事项

1. **首次登录**：首次运行需要手动登录Boss直聘APP并保持登录状态
2. **设备状态**：确保设备屏幕常亮且未锁屏
3. **频率控制**：建议合理设置MAX_JOBS，避免过于频繁的操作被平台检测
4. **合规使用**：请遵守招聘平台的服务条款，勿用于违规用途

## 常见问题

**Q: Appium启动失败，显示端口被占用**
```bash
# Windows查找占用端口的进程
netstat -ano | findstr 4723
# 结束进程
taskkill /PID <PID> /F
```

**Q: 设备未识别**
```bash
# 重启ADB服务
adb kill-server
adb start-server
# 重新连接设备
adb devices
```

**Q: 脚本无法点击按钮**
```bash
# 检查元素ID是否正确
adb shell uiautomator dump  # 导出当前界面UI结构
adb pull /sdcard/window_dump.xml  # 拉取到本地查看
```

**Q: AI服务调用失败**
```bash
# 检查后端服务是否启动
curl http://localhost:8080/actuator/health
# 检查DeepSeek API Key是否配置正确
```

## 技术说明

本项目使用的是成熟的移动端UI自动化测试技术（Appium），这与游戏外挂的按键录制有本质区别：

- **Appium**：基于Google官方的UIAutomator框架，是正规的移动端测试工具
- **应用场景**：Appium广泛应用于移动应用测试、UI自动化测试等领域
- **技术合规性**：仅对UI层进行操作，不涉及应用内部数据篡改或破解

## License

本项目采用 **MIT License** 开源协议，完全免费开源。

- ✅ 允许任何人免费使用、复制、修改、合并、发布、分发
- ✅ 允许商业用途
- ✅ 允许闭源使用
- ⚠️ 仅需保留版权声明和许可声明

详见 [LICENSE](LICENSE) 文件。
