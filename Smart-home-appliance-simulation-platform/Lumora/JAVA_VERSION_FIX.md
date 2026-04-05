# Java 版本兼容性修复指南

## 问题
```
Your build is currently configured to use incompatible Java 21.0.8 and Gradle 8.2.
Cannot sync the project.
```

## 原因
- Gradle 8.2 最高支持 Java 19
- 你的系统安装了 Java 21
- 需要让 Gradle 使用 Java 17 运行

## 解决方案

### 方案 1：在 Android Studio 中切换 Gradle JDK（推荐）

1. 打开 **File → Settings** (Windows/Linux) 或 **Android Studio → Preferences** (Mac)
2. 导航到 **Build, Execution, Deployment → Build Tools → Gradle**
3. 在 **Gradle JDK** 下拉菜单中选择：
   - **jbr-17** (JetBrains Runtime 17) - 推荐
   - 或任何 **JDK 17** 版本
4. 点击 **Apply** 和 **OK**
5. 点击 **File → Sync Project with Gradle Files**

### 方案 2：下载并安装 JDK 17

如果 Android Studio 中没有 JDK 17：

1. 下载 JDK 17：
   - Oracle JDK: https://www.oracle.com/java/technologies/javase/jdk17-archive-downloads.html
   - OpenJDK: https://adoptium.net/temurin/releases/?version=17
   - Microsoft OpenJDK: https://learn.microsoft.com/en-us/java/openjdk/download#openjdk-17

2. 安装后，在 Android Studio 的 Gradle JDK 设置中添加：
   - 点击 **Gradle JDK** 下拉菜单
   - 选择 **Add JDK...**
   - 浏览到 JDK 17 安装目录
   - 选择该 JDK

### 方案 3：使用命令行指定 JAVA_HOME（临时）

在项目根目录创建或修改 `gradle.properties`：

```properties
# 指定 Java 17 路径（根据你的实际安装路径修改）
# Windows 示例：
org.gradle.java.home=C:\\Program Files\\Java\\jdk-17

# macOS/Linux 示例：
# org.gradle.java.home=/Library/Java/JavaVirtualMachines/jdk-17.jdk/Contents/Home
```

### 方案 4：升级 Gradle（如果你改变主意）

如果你愿意升级 Gradle 到 8.5+，可以支持 Java 21：

修改 `gradle/wrapper/gradle-wrapper.properties`：
```properties
distributionUrl=https\://services.gradle.org/distributions/gradle-8.5-bin.zip
```

然后运行：
```bash
./gradlew wrapper --gradle-version 8.5
```

## 验证

修复后，运行以下命令验证：

```bash
cd Lumora
./gradlew --version
```

应该显示：
```
Java:       17.x.x
JVM:        ...
Gradle:     8.2
```

## 当前项目配置

项目已配置为使用 Java 17：
- `compileOptions.sourceCompatibility = JavaVersion.VERSION_17`
- `compileOptions.targetCompatibility = JavaVersion.VERSION_17`
- `kotlinOptions.jvmTarget = "17"`

只需要让 Gradle 构建工具本身也使用 Java 17 即可。

## 推荐方案

**使用 Android Studio 内置的 JBR-17**，这是最简单且最可靠的方法，无需额外下载。
