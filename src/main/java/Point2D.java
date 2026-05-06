package main.java;

/**
 * 二维数学点类 - 计算几何最底层数据结构
 * 不可变对象，保证线程安全和数学一致性
 */
public class Point2D {
    public final double x, y;
    
    public Point2D(double x, double y) {
        this.x = x;
        this.y = y;
    }
    
    /** 向量加法 */
    public Point2D add(Point2D other) {
        return new Point2D(x + other.x, y + other.y);
    }
    
    /** 向量减法 */
    public Point2D subtract(Point2D other) {
        return new Point2D(x - other.x, y - other.y);
    }
    
    /** 标量乘法 */
    public Point2D multiply(double scalar) {
        return new Point2D(x * scalar, y * scalar);
    }
    
    @Override
    public String toString() {
        return String.format("(%.2f, %.2f)", x, y);
    }
}