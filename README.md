# Orbit 掌机

面向 Android 横屏掌机的串流启动器。3.0.2 在 Logitech G Cloud（GR0006，Android 11）上测试。PXPlay、Moonlight、XBPlay 需单独安装。

## 操作

- L1 / R1 循环切换栏目。串流页用左右方向键切换平台，A 启动，Y 打开控制中心。
- 应用库首行按上方向键选中当前标签，左右切换栏目，向下或 A 返回内容。X 收藏，Start 整理应用，Select 打开文件夹。
- 游玩页显示本机启动记录，默认从应用启动估算到返回桌面的时长。可按 X 选择是否授权系统使用情况访问。
- 主题页可选本地壁纸、动效、音效与震动。监测页按 A 测试到本地 IPv4 网关的延迟。

## 在 Windows 上构建

构建脚本使用 PowerShell、JDK 17、Android SDK Platform 34 和 Build Tools 34.0.0。将工具目录放在仓库根目录，或用目录联接指向已安装的工具。确保以下文件可用。

```text
jdk17/bin/javac.exe
android-34/android.jar
android-14/aapt2.exe
android-14/lib/d8.jar
android-14/lib/apksigner.jar
```

在仓库根目录执行 `./build.ps1`，生成 `outputs/Orbit.apk`。安装前可先把应用当作普通启动器试用，确认可用后再设置为默认主屏幕。

首次构建会在仓库根目录生成本地测试密钥 `orbit.jks` 和密码文件 `pass.txt`。请妥善保管，勿提交。只有使用相同签名才能覆盖安装已有版本。仓库不含原设备的签名材料。

## 源码

入口为 `Deck.java`，清单为 `AndroidManifest.xml`。背景和图标已包含在仓库中。可选的美术生成脚本 `art.py` 需要 Python、Pillow 和 NumPy，在仓库根目录运行会重绘资源。
