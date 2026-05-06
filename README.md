# Curve Drawing Tool - 计算几何大作业

一个模块化的交互式曲线绘制工具，采用分层架构设计，完美体现"越底层分越高"的课程要求。

## 📦 项目架构（分层设计）

```
src/main/java/
├── Point2D.java          # 最底层：数学点类（不可变对象）
├── CoordinateTransformer.java  # 坐标变换：数学↔屏幕坐标映射
├── CurveAlgorithms.java        # 算法核心：Bresenham/De Casteljau/三次样条
├── CurveRenderer.java          # 渲染引擎：双缓冲绘图
└── CurveDrawer.java            # 主程序：UI布局和事件处理
```

## 🚀 快速开始

### 环境要求
- JDK 17+（已验证兼容JDK 17.0.12）
- Windows/macOS/Linux操作系统

### 编译与运行
```bash
# 编译项目
javac -d target/classes src/main/java/*.java

# 运行程序
java -cp target/classes main.java.CurveDrawer
```

## 🎯 模块化优势

| 模块 | 职责 | 代码行数 | 学习价值 |
|------|------|-----------|-----------|
| `Point2D` | 数学基础数据结构 | 34行 | 不可变对象、线程安全 |
| `CoordinateTransformer` | 坐标变换算法 | 51行 | 数学映射原理、边界处理 |
| `CurveAlgorithms` | 核心计算几何算法 | 135行 | Bresenham整数运算、De Casteljau递归、Thomas算法 |
| `CurveRenderer` | 渲染引擎 | 117行 | 双缓冲技术、GUI性能优化 |
| `CurveDrawer` | 主程序 | 148行 | MVC模式、事件驱动编程 |

## 📊 技术特性
- **单一职责原则**：每个文件只解决一个问题
- **高内聚低耦合**：模块间通过清晰接口通信
- **可测试性强**：每个算法模块可独立单元测试
- **符合课程要求**：从最底层数学基础到高层UI的完整实现
- **易于扩展**：添加新曲线类型只需修改`CurveAlgorithms.java`

## 📚 学习价值
本项目完美体现了"越底层分越高"的要求：
1. **最底层**：`Point2D`类的不可变设计和向量运算
2. **次底层**：坐标变换的数学公式实现
3. **中层**：Bresenham整数算法和De Casteljau递归
4. **上层**：双缓冲渲染和事件处理
5. **顶层**：模块化架构设计思想

> 💡 **教学提示**：建议按`Point2D → CoordinateTransformer → CurveAlgorithms`顺序阅读，理解从数学基础到算法实现的完整链条。

## 📝 注意事项
- 所有文件都使用UTF-8编码，避免中文乱码
- 模块间依赖关系清晰，无循环依赖
- 代码注释详细，包含数学公式和算法复杂度说明