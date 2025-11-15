# AIP Package Manager

一个基于约束求解的包依赖版本分析工具，使用Choco-solver进行依赖版本解析。

[![Tests](https://img.shields.io/badge/tests-41%20passed-success)](./TESTING.md)
[![Build](https://img.shields.io/badge/build-passing-success)](./pom.xml)
[![Java](https://img.shields.io/badge/java-11+-blue)](./pom.xml)

## 功能特性

- ✅ 支持精确版本约束（如 `1.0.0`）
- ✅ 支持版本范围约束（如 `[1.0,2.0)`）
- ✅ 自动处理传递依赖
- ✅ 检测并解决版本冲突
- ✅ 输出详细的依赖树和解析说明
- ✅ 支持文本和JSON两种输出格式
- ✅ 完整的单元测试和集成测试（41个测试，100%通过）

## 构建项目

```bash
mvn clean package
```

这将生成两个JAR文件：
- `target/aip-package-manager-1.0.0.jar` - 普通JAR
- `target/aip-package-manager-1.0.0-jar-with-dependencies.jar` - 包含所有依赖的可执行JAR

## 使用方法

### 命令行参数

```bash
java -jar target/aip-package-manager-1.0.0-jar-with-dependencies.jar [OPTIONS]
```

选项：
- `-f, --file <FILE>` - 输入配置文件路径（默认：dependency-config.json）
- `-o, --output <FORMAT>` - 输出格式：text 或 json（默认：text）
- `-v, --verbose` - 启用详细输出
- `-h, --help` - 显示帮助信息

### 示例

```bash
# 使用默认配置文件
java -jar target/aip-package-manager-1.0.0-jar-with-dependencies.jar

# 指定配置文件和输出格式
java -jar target/aip-package-manager-1.0.0-jar-with-dependencies.jar -f my-deps.json -o json

# 启用详细输出
java -jar target/aip-package-manager-1.0.0-jar-with-dependencies.jar -v
```

## 配置文件格式

配置文件使用JSON格式，包含两部分：

### 1. packages - 定义可用的包和版本

```json
{
  "packages": [
    {
      "groupId": "com.google.guava",
      "artifactId": "guava",
      "availableVersions": ["30.0", "30.1", "31.0", "31.1", "32.0"]
    }
  ]
}
```

### 2. dependencies - 定义依赖关系和约束

```json
{
  "dependencies": [
    {
      "groupId": "com.google.guava",
      "artifactId": "guava",
      "versionConstraint": "[30.0,32.0)",
      "optional": false,
      "dependencies": []
    }
  ]
}
```

### 版本约束语法

- **精确版本**：`"1.0.0"` - 必须使用1.0.0版本
- **版本范围**：
  - `"[1.0,2.0)"` - 1.0 ≤ version < 2.0（包含1.0，不包含2.0）
  - `"[1.0,2.0]"` - 1.0 ≤ version ≤ 2.0（都包含）
  - `"(1.0,2.0)"` - 1.0 < version < 2.0（都不包含）
  - `"[1.0,)"` - version ≥ 1.0
  - `"(,2.0)"` - version < 2.0

## 输出说明

### 文本格式输出包含三部分：

1. **RESOLVED VERSIONS** - 每个包的最终选择版本
2. **DEPENDENCY TREE** - 完整的依赖关系树
3. **RESOLUTION EXPLANATIONS** - 版本约束和冲突解决说明

### JSON格式输出：

```json
{
  "success": true,
  "resolvedVersions": {
    "com.google.guava:guava": "31.1",
    "org.slf4j:slf4j-api": "1.7.36"
  }
}
```

## 示例配置文件

项目根目录下的 `dependency-config.json` 提供了一个完整的示例，包括：
- 多个包及其可用版本
- 传递依赖关系
- 版本约束冲突的场景

## 工作原理

1. **解析配置** - 读取JSON配置文件，构建包和依赖模型
2. **约束建模** - 将版本约束转换为Choco-solver的整数约束
3. **求解** - 使用Choco-solver CSP求解器找到满足所有约束的解
4. **冲突检测** - 识别并说明版本冲突的解决过程
5. **输出结果** - 格式化并展示最终的版本选择和依赖树

## 技术栈

- Java 11+
- Choco-solver 4.10.14 - 约束满足问题求解器
- Gson 2.10.1 - JSON解析
- Apache Commons CLI 1.6.0 - 命令行参数解析

## 项目结构

```
src/main/java/com/aip/packagemanager/
├── model/              # 数据模型（Version, Package, Dependency等）
├── parser/             # JSON配置文件解析器
├── solver/             # Choco-solver约束求解器
├── resolver/           # 依赖解析和冲突处理
├── output/             # 结果格式化和输出
└── Main.java           # 主程序入口
```

## 测试

项目包含完整的测试套件，详见 [测试文档](./TESTING.md) 和 [测试总结](./TEST_SUMMARY.md)。

### 运行测试

```bash
# 运行所有测试
mvn test

# 运行特定测试类
mvn test -Dtest=VersionTest

# 查看测试报告
cat TEST_SUMMARY.md
```

### 测试统计
- **测试文件**: 7个
- **测试用例**: 41个
- **通过率**: 100%
- **执行时间**: ~120ms

## 许可证

本项目仅供学习和研究使用。
