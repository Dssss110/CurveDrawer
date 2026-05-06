package main.java;

import java.awt.Point;

/**
 * 坐标变换器 - 数学坐标系与屏幕坐标系的桥梁
 * 实现计算几何中最基础的坐标映射算法
 */
public class CoordinateTransformer {
    private static final int WIDTH = 800;
    private static final int HEIGHT = 600;
    private static final int CONTROL_PANEL_HEIGHT = 40;
    
    private final double minX, maxX, minY, maxY;
    
    public CoordinateTransformer(double minX, double maxX, double minY, double maxY) {
        this.minX = minX;
        this.maxX = maxX;
        this.minY = minY;
        this.maxY = maxY;
    }
    
    /**
     * 数学坐标 → 屏幕坐标（核心变换公式）
     * screen_x = (x-minX)/(maxX-minX) * (WIDTH-1)
     * screen_y = HEIGHT-CONTROL_PANEL_HEIGHT - (y-minY)/(maxY-minY) * (HEIGHT-CONTROL_PANEL_HEIGHT-1)
     */
    public Point toScreenCoordinates(double x, double y) {
        // 对普通绘图点进行钳位，但坐标轴需特殊处理（不钳位）
        int screenX = (int) ((x - minX) / (maxX - minX) * (WIDTH - 1));
        int screenY = HEIGHT - CONTROL_PANEL_HEIGHT - 
                     (int) ((y - minY) / (maxY - minY) * (HEIGHT - CONTROL_PANEL_HEIGHT - 1));
        
        // 钳位到屏幕范围内（避免越界）
        screenX = Math.max(0, Math.min(WIDTH - 1, screenX));
        screenY = Math.max(CONTROL_PANEL_HEIGHT, Math.min(HEIGHT - 1, screenY));
        
        return new Point(screenX, screenY);
    }
    
    /**
     * 屏幕坐标 → 数学坐标（逆变换）
     */
    public Point2D toMathCoordinates(int x, int y) {
        x = Math.max(0, Math.min(WIDTH - 1, x));
        y = Math.max(CONTROL_PANEL_HEIGHT, Math.min(HEIGHT - 1, y));
        
        double mathX = minX + (double) x / (WIDTH - 1) * (maxX - minX);
        double mathY = minY + (double) (HEIGHT - CONTROL_PANEL_HEIGHT - y) / 
                      (HEIGHT - CONTROL_PANEL_HEIGHT - 1) * (maxY - minY);
        return new Point2D(mathX, mathY);
    }
    
    // Getter 方法 - 提供对私有字段的安全访问
    public double getMinX() { return minX; }
    public double getMaxX() { return maxX; }
    public double getMinY() { return minY; }
    public double getMaxY() { return maxY; }
}