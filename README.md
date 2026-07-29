# MindFlow-JavaSwing

MindFlow-JavaSwing 是一个基于 Java Swing 开发的桌面思维导图应用，提供树形节点编辑、自动布局、主题切换、撤销重做、文件保存和多格式导出等功能。

## 功能特性

- 创建、编辑、删除思维导图节点
- 添加子节点和同级节点
- 节点折叠与展开
- 鼠标拖拽移动节点和画布
- 多节点选择
- 自动布局和画布缩放
- 深色主题和浅色主题
- 节点颜色、文字颜色和样式设置
- 撤销与重做
- JSON、XML 文件保存和加载
- PNG、SVG、PDF、Markdown 导出

## 技术栈

- Java Swing
- Java 25
- Maven
- FlatLaf
- Jackson
- dom4j
- Apache PDFBox
- Apache Batik

## 环境要求

- JDK 25 或更高版本
- Maven 3.9 或更高版本
- 支持图形界面的操作系统

检查 Java 版本：

```bash
java -version
```

检查 Maven 版本：

```bash
mvn -version
```

项目使用 Java 25 编译，`pom.xml` 中已配置：

```xml
<maven.compiler.release>25</maven.compiler.release>
```

## 构建项目

在项目根目录执行：

```bash
mvn clean package
```

构建完成后，Maven Shade Plugin 会在 `target` 目录生成可运行的 JAR 文件。

## 运行项目

先完成构建，再运行生成的 JAR 文件：

```bash
java -jar target/mindflow-1.0.0.jar
```

Windows 用户可以在项目根目录打开 PowerShell 或命令提示符，执行同样的 Maven 命令：

```bat
mvn clean package
```

## 常用快捷键

| 快捷键 | 功能 |
| --- | --- |
| `Tab` | 添加子节点 |
| `Enter` | 添加同级节点 |
| `Delete` / `Backspace` | 删除节点 |
| `F2` | 重命名节点 |
| `Space` | 折叠或展开节点 |
| `Ctrl + Z` | 撤销 |
| `Ctrl + Y` | 重做 |
| `Ctrl + +` | 放大画布 |
| `Ctrl + -` | 缩小画布 |
| `Ctrl + 0` | 适应窗口 |
| `Ctrl + 滚轮` | 缩放画布 |
| 双击节点 | 编辑节点文本 |
| 拖拽节点 | 移动节点 |

## 项目结构

```text
src/main/java/org/mindflow/
├── command/       撤销与重做命令
├── controller/    控制器
├── model/         思维导图数据模型
├── service/       文件和导出服务
└── view/          Swing 界面和画布渲染
```

## AI 声明

本项目的代码由 AI Claude Code 完成。项目使用者应根据实际需求自行验证代码的正确性、安全性和适用性。

## License

当前项目未声明特定开源许可证。未经项目作者许可，请勿将其用于需要明确授权的商业或再分发场景。
