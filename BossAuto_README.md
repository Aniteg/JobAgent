# Boss直聘自动化助手使用说明

## 功能概述

自动化处理Boss直聘岗位搜索、沟通和记录。

## 环境要求

- Python 3.8+
- **仅支持 Android 平台**（iOS暂不支持）
- **测试设备**：小米 17 Pro（Android 16）
- Android设备或模拟器（开启USB调试）
- Appium Server 2.x
- Java 8+

## 依赖安装

```bash
pip install appium python-client requests
```

## 环境变量配置

复制 `BossAuto.env.example` 为 `.env` 或直接在终端设置：

```bash
# Linux/Mac
export DEVICE_NAME="your-device-name"
export TARGET_CITY="南京"
export MAX_JOBS="10"
export APPIUM_SERVER="http://localhost:4723"
export BASE_URL="http://localhost:8080"

# Windows PowerShell
$env:DEVICE_NAME="your-device-name"
$env:TARGET_CITY="南京"
$env:MAX_JOBS="10"
```

## 获取设备名称

```bash
adb devices
# 输出示例：List of devices attached
# emulator-5554     device
```

设备名称为 `emulator-5554`

## 启动Appium

```bash
appium --address 127.0.0.1 --port 4723
```

## 运行脚本

```bash
python BossAuto.py
```

## 配置参数说明

| 变量名 | 说明 | 默认值 |
|--------|------|--------|
| MAX_JOBS | 最大处理岗位数 | 10 |
| TARGET_CITY | 目标城市 | 南京 |
| DEVICE_NAME | 设备名称 | your-device-name |
| APPIUM_SERVER | Appium服务地址 | http://localhost:4723 |
| BASE_URL | 后端服务地址 | http://localhost:8080 |

## 注意事项

1. 首次运行需要手动登录Boss直聘APP
2. 确保设备屏幕已解锁且APP在前台
3. 建议合理设置MAX_JOBS避免频繁操作被检测
4. 涉及招聘平台自动化操作，请遵守平台服务条款
