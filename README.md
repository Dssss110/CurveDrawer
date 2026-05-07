# Curve Drawing Tool - 计算几何大作业

一个模块化的交互式曲线绘制工具，采用分层架构设计。
GitHub链接：https://github.com/Dssss110/CurveDrawer

## 📦 项目架构（分层设计）

```
src/main/java/
├── Point2D.java          # 最底层：数学点类
├── CoordinateTransformer.java  # 坐标变换：数学↔屏幕坐标映射
├── CurveAlgorithms.java        # 算法核心：Bresenham/De Casteljau/三次样条
├── CurveRenderer.java          # 渲染引擎：双缓冲绘图
└── CurveDrawer.java            # 主程序：UI布局和事件处理
```

## 🚀 快速开始

### 环境要求
- JDK 17+（已验证兼容JDK 17.0.12）
- Windows操作系统

### 编译与运行
```bash
# 编译项目
javac -d target/classes src/main/java/*.java

# 运行程序
java -cp target/classes main.java.CurveDrawer
```

## 🎯 模块化优势

| 模块 | 职责 |
|------|------|
| `Point2D` | 数学基础数据结构 |
| `CoordinateTransformer` | 坐标变换算法 |
| `CurveAlgorithms` | 核心计算几何算法 |
| `CurveRenderer` | 渲染引擎 |
| `CurveDrawer` | 主程序 |


