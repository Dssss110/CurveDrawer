package main.java;

import java.util.ArrayList;
import java.util.List;

/**
 * 曲线算法集合 - 计算几何核心算法实现
 * 包含Bresenham、De Casteljau、三次样条等底层算法
 */
public class CurveAlgorithms {
    
    /**
     * Bresenham直线算法 - 像素级最优路径
     * 时间复杂度: O(n), 空间复杂度: O(1)
     */
    public static void drawLine(java.awt.Graphics g, int x0, int y0, int x1, int y1) {
        int dx = Math.abs(x1 - x0);
        int dy = Math.abs(y1 - y0);
        int sx = (x0 < x1) ? 1 : -1;
        int sy = (y0 < y1) ? 1 : -1;
        int err = dx - dy;
        
        while (true) {
            g.drawLine(x0, y0, x0, y0); // 绘制单个像素
            
            if (x0 == x1 && y0 == y1) break;
            
            int e2 = 2 * err;
            if (e2 > -dy) {
                err -= dy;
                x0 += sx;
            }
            if (e2 < dx) {
                err += dx;
                y0 += sy;
            }
        }
    }
    
    /**
     * De Casteljau算法 - 贝塞尔曲线递归计算
     * 数学原理: 逐层线性插值 B(t) = Σ C(n,i)*(1-t)^(n-i)*t^i*P_i
     */
    public static Point2D deCasteljau(List<Point2D> points, double t) {
        if (points.size() == 1) return points.get(0);
        
        List<Point2D> newPoints = new ArrayList<>();
        for (int i = 0; i < points.size() - 1; i++) {
            double x = points.get(i).x + t * (points.get(i + 1).x - points.get(i).x);
            double y = points.get(i).y + t * (points.get(i + 1).y - points.get(i).y);
            newPoints.add(new Point2D(x, y));
        }
        return deCasteljau(newPoints, t);
    }
    
    /**
     * 计算贝塞尔曲线点集
     */
    public static List<Point2D> calculateBezierCurve(List<Point2D> points, int numPoints) {
        List<Point2D> result = new ArrayList<>();
        for (int i = 0; i <= numPoints; i++) {
            double t = (double) i / numPoints;
            result.add(deCasteljau(points, t));
        }
        return result;
    }
    
    /**
     * 三次自然样条插值 - 解三对角矩阵
     * 数学原理: S''(x₀)=S''(xₙ)=0, 使用Thomas算法
     */
    public static List<Point2D> calculateSplineCurve(List<Point2D> points, int numPoints) {
        if (points.size() < 2) return new ArrayList<>();
        
        // 提取坐标（确保x坐标严格递增）
        double[] x = new double[points.size()];
        double[] y = new double[points.size()];
        for (int i = 0; i < points.size(); i++) {
            x[i] = points.get(i).x;
            y[i] = points.get(i).y;
        }
        
        // 检查x坐标是否严格递增，否则排序
        for (int i = 0; i < x.length - 1; i++) {
            if (x[i] >= x[i+1]) {
                // 对控制点按x坐标排序
                List<Point2D> sortedPoints = new ArrayList<>(points);
                sortedPoints.sort((p1, p2) -> Double.compare(p1.x, p2.x));
                return calculateSplineCurve(sortedPoints, numPoints);
            }
        }
        
        int n = points.size();
        double[] h = new double[n-1];
        for (int i = 0; i < n-1; i++) {
            h[i] = x[i+1] - x[i];
        }
        
        // 构建三对角矩阵 A·c = d (c是二阶导数)
        // 自然样条边界条件: c[0] = c[n-1] = 0
        double[] a = new double[n], b = new double[n], c = new double[n], d = new double[n];
        
        // 边界条件
        a[0] = c[0] = a[n-1] = c[n-1] = 0;
        b[0] = b[n-1] = 1.0;
        d[0] = d[n-1] = 0.0;
        
        // 内部节点方程
        for (int i = 1; i < n-1; i++) {
            a[i] = h[i-1];
            b[i] = 2.0 * (h[i-1] + h[i]);
            c[i] = h[i];
            d[i] = 3.0 * ((y[i+1]-y[i])/h[i] - (y[i]-y[i-1])/h[i-1]);
        }
        
        // Thomas算法求解
        double[] cPrime = new double[n], dPrime = new double[n];
        
        // 前向消元
        cPrime[0] = c[0] / b[0];
        dPrime[0] = d[0] / b[0];
        
        for (int i = 1; i < n; i++) {
            double denominator = b[i] - a[i] * cPrime[i-1];
            if (Math.abs(denominator) < 1e-10) {
                // 数值不稳定，返回直线近似
                return calculateBezierCurve(points, numPoints);
            }
            cPrime[i] = c[i] / denominator;
            dPrime[i] = (d[i] - a[i] * dPrime[i-1]) / denominator;
        }
        
        // 回代求解
        double[] cCoeff = new double[n];
        cCoeff[n-1] = dPrime[n-1];
        for (int i = n-2; i >= 0; i--) {
            cCoeff[i] = dPrime[i] - cPrime[i] * cCoeff[i+1];
        }
        
        // 生成曲线点
        List<Point2D> result = new ArrayList<>();
        for (int i = 0; i < n-1; i++) {
            int segmentPoints = Math.max(5, numPoints / (n-1));
            for (int j = 0; j <= segmentPoints; j++) {
                double t = (double) j / segmentPoints;
                double xVal = x[i] + t * h[i];
                double dx = xVal - x[i];
                
                // 三次样条插值公式: S_i(x) = a_i + b_i*(x-x_i) + c_i*(x-x_i)^2 + d_i*(x-x_i)^3
                double a_i = y[i];
                double b_i = (y[i+1]-y[i])/h[i] - h[i]*(cCoeff[i+1]+2*cCoeff[i])/3.0;
                double c_i = cCoeff[i];
                double d_i = (cCoeff[i+1]-cCoeff[i])/(3.0*h[i]);
                
                double yVal = a_i + b_i*dx + c_i*dx*dx + d_i*dx*dx*dx;
                result.add(new Point2D(xVal, yVal));
            }
        }
        return result;
    }
}