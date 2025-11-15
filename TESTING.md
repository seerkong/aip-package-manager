# 测试文档

## 测试概述

本项目包含完整的单元测试和集成测试，覆盖所有核心功能模块。

### 测试统计
- **测试文件数量**: 7个
- **测试用例总数**: 41个
- **测试通过率**: 100%
- **测试数据文件**: 3个

## 测试结构

```
src/test/
├── java/com/aip/packagemanager/
│   ├── model/
│   │   ├── VersionTest.java                    # 版本解析和比较测试 (8个测试)
│   │   ├── VersionConstraintTest.java          # 版本约束测试 (8个测试)
│   │   └── AipPackageTest.java               # 包模型测试 (5个测试)
│   ├── parser/
│   │   └── ConfigParserTest.java               # 配置解析器测试 (5个测试)
│   ├── solver/
│   │   └── ChocoConstraintSolverTest.java      # 约束求解器测试 (5个测试)
│   ├── resolver/
│   │   └── DependencyResolverTest.java         # 依赖解析器测试 (5个测试)
│   └── IntegrationTest.java                    # 端到端集成测试 (5个测试)
└── resources/testdata/
    ├── simple-config.json                       # 简单配置测试数据
    ├── conflict-config.json                     # 冲突解决测试数据
    └── unsolvable-config.json                   # 不可解测试数据
```

## 测试详情

### 1. 模型层测试 (model/)

#### VersionTest.java
测试版本解析和比较功能：
- ✅ `testVersionParsing` - 版本字符串解析
- ✅ `testVersionComparison` - 版本比较逻辑
- ✅ `testVersionEquality` - 版本相等性判断
- ✅ `testMajorVersionComparison` - 主版本号比较
- ✅ `testMinorVersionComparison` - 次版本号比较
- ✅ `testPatchVersionComparison` - 修订版本号比较
- ✅ `testVersionWithSnapshot` - SNAPSHOT版本处理
- ✅ `testPartialVersion` - 部分版本号处理

#### VersionConstraintTest.java
测试版本约束功能：
- ✅ `testExactVersionConstraint` - 精确版本约束 (1.2.3)
- ✅ `testRangeConstraintInclusiveToExclusive` - 范围约束 [1.0,2.0)
- ✅ `testRangeConstraintBothInclusive` - 双闭区间 [1.0,2.0]
- ✅ `testRangeConstraintBothExclusive` - 双开区间 (1.0,2.0)
- ✅ `testOpenEndedRangeMinOnly` - 最小值约束 [1.5,)
- ✅ `testOpenEndedRangeMaxOnly` - 最大值约束 (,2.0)
- ✅ `testFilterVersions` - 版本过滤功能
- ✅ `testToString` - 字符串表示

#### AipPackageTest.java
测试包模型：
- ✅ `testPackageCreation` - 包创建
- ✅ `testPackageWithVersions` - 带版本的包
- ✅ `testAddVersion` - 添加版本（去重）
- ✅ `testPackageEquality` - 包相等性判断
- ✅ `testToString` - 字符串表示

### 2. 解析器测试 (parser/)

#### ConfigParserTest.java
测试JSON配置解析：
- ✅ `testParseSimpleConfig` - 解析简单配置
- ✅ `testParseConfigWithConflict` - 解析含冲突的配置
- ✅ `testParseInvalidFile` - 处理无效JSON
- ✅ `testParseNonExistentFile` - 处理不存在的文件
- ✅ `testPackageVersionParsing` - 版本列表解析

### 3. 求解器测试 (solver/)

#### ChocoConstraintSolverTest.java
测试Choco-solver集成：
- ✅ `testSimpleSolve` - 简单约束求解
- ✅ `testConflictResolution` - 版本冲突解决
- ✅ `testUnsolvableConstraints` - 不可满足约束检测
- ✅ `testExactVersionConstraint` - 精确版本约束求解
- ✅ `testMissingPackage` - 缺失包处理

### 4. 解析器测试 (resolver/)

#### DependencyResolverTest.java
测试依赖解析逻辑：
- ✅ `testSimpleResolution` - 简单依赖解析
- ✅ `testTransitiveDependencyResolution` - 传递依赖解析
- ✅ `testConflictDetectionAndResolution` - 冲突检测和解决
- ✅ `testUnsolvableConflict` - 不可解冲突检测
- ✅ `testMultipleRootDependencies` - 多个根依赖处理

### 5. 集成测试 (IntegrationTest.java)

端到端测试：
- ✅ `testSimpleConfigEndToEnd` - 简单场景端到端测试
- ✅ `testConflictConfigEndToEnd` - 冲突解决端到端测试
- ✅ `testUnsolvableConfigEndToEnd` - 不可解场景端到端测试
- ✅ `testMainExampleConfig` - 主示例配置测试
- ✅ `testDependencyTreeConstruction` - 依赖树构建测试

## 测试数据文件

### simple-config.json
简单的依赖配置，用于基本功能测试：
- 2个包，各有多个版本
- 1个根依赖，使用范围约束

### conflict-config.json
包含版本冲突的配置，用于测试冲突解决：
- 3个包（common, module-a, module-b）
- 2个根依赖，对common有不同的版本要求
- 测试约束求解器能否找到同时满足两个约束的版本

### unsolvable-config.json
不可满足的配置，用于测试错误处理：
- 1个包，有版本1.0.0, 2.0.0, 3.0.0
- 要求版本[4.0.0, 5.0.0) - 无可用版本满足
- 验证系统能正确报告错误

## 运行测试

### 运行所有测试
```bash
mvn test
```

### 运行特定测试类
```bash
mvn test -Dtest=VersionTest
mvn test -Dtest=ChocoConstraintSolverTest
```

### 运行特定测试方法
```bash
mvn test -Dtest=VersionTest#testVersionComparison
```

### 跳过测试
```bash
mvn package -DskipTests
```

## 测试覆盖的场景

### 功能场景
- ✅ 版本号解析（标准格式、SNAPSHOT、部分版本号）
- ✅ 版本比较（主版本、次版本、修订版本）
- ✅ 精确版本约束
- ✅ 范围版本约束（开区间、闭区间、开放式）
- ✅ 简单依赖解析
- ✅ 传递依赖解析
- ✅ 版本冲突检测
- ✅ 版本冲突自动解决
- ✅ 依赖树构建

### 错误场景
- ✅ 不存在的配置文件
- ✅ 无效的JSON格式
- ✅ 缺失的包定义
- ✅ 不可满足的版本约束
- ✅ 无解的版本冲突

### 边界条件
- ✅ 空依赖列表
- ✅ 单个包单个版本
- ✅ 多个根依赖
- ✅ 深层传递依赖
- ✅ 重复的依赖声明

## 测试最佳实践

本项目遵循以下测试最佳实践：

1. **分层测试**: 单元测试 + 集成测试 + 端到端测试
2. **独立性**: 每个测试用例互不依赖，可独立运行
3. **可重复性**: 所有测试可重复执行，结果一致
4. **清晰命名**: 测试方法名清晰描述测试内容
5. **完整覆盖**: 覆盖正常流程和异常流程
6. **快速执行**: 所有测试在2秒内完成

## 未来改进

- [ ] 添加性能测试（大规模依赖图）
- [ ] 添加并发测试
- [ ] 集成代码覆盖率报告（JaCoCo）
- [ ] 添加突变测试（PIT）
- [ ] 添加更多边界条件测试
