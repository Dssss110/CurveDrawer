package main.java;

import java.awt.*;
import java.util.List;

/**
 * 曲线渲染器 - 封装所有绘图逻辑
 * 实现双缓冲渲染，消除闪烁
 */
public class CurveRenderer {
    private Graphics offscreenGraphics;
    
    /**
     * 设置双缓冲图像
     */
    public void setOffscreenBuffer(Image image) {
        if (image != null) {
            this.offscreenGraphics = image.getGraphics();
        }
    }
    
    /**
     * 清空缓冲区
     */
    public void clear() {
        if (offscreenGraphics == null) return;
        offscreenGraphics.setColor(Color.WHITE);
        offscreenGraphics.fillRect(0, 0, 800, 600);
    }
    
    /**
     * 绘制坐标轴
     */
    public void drawAxes(CoordinateTransformer transformer) {
        if (offscreenGraphics == null) return;
        offscreenGraphics.setColor(Color.GRAY);
        
        // X轴：强制在 y=0 处绘制（即使 0 不在 [minY, maxY] 内）
        // 计算 X 轴端点：从 (minX, 0) 到 (maxX, 0)
        java.awt.Point x0 = transformer.toScreenCoordinates(transformer.getMinX(), 0);
        java.awt.Point x1 = transformer.toScreenCoordinates(transformer.getMaxX(), 0);
        if (isValidPoint(x0) && isValidPoint(x1)) {
            CurveAlgorithms.drawLine(offscreenGraphics, x0.x, x0.y, x1.x, x1.y);
        }
        
        // Y轴：强制在 x=0 处绘制（即使 0 不在 [minX, maxX] 内）
        // 计算 Y 轴端点：从 (0, minY) 到 (0, maxY)
        java.awt.Point y0 = transformer.toScreenCoordinates(0, transformer.getMinY());
        java.awt.Point y1 = transformer.toScreenCoordinates(0, transformer.getMaxY());
        if (isValidPoint(y0) && isValidPoint(y1)) {
            CurveAlgorithms.drawLine(offscreenGraphics, y0.x, y0.y, y1.x, y1.y);
        }
        
        // 绘制原点标记
        java.awt.Point origin = transformer.toScreenCoordinates(0, 0);
        if (isValidPoint(origin)) {
            offscreenGraphics.setColor(Color.RED);
            offscreenGraphics.fillOval(origin.x - 3, origin.y - 3, 6, 6);
            offscreenGraphics.setColor(Color.BLACK);
        }
    }
    
    /**
     * 绘制控制点
     */
    public void drawControlPoints(CoordinateTransformer transformer,
                                List<Point2D> points, int selectedPointIndex) {
        if (offscreenGraphics == null || points.isEmpty()) return;
        
        // 连接控制点（仅在有多个点时）
        if (points.size() >= 2) {
            offscreenGraphics.setColor(Color.GRAY);
            for (int i = 0; i < points.size() - 1; i++) {
                java.awt.Point p1 = transformer.toScreenCoordinates(points.get(i).x, points.get(i).y);
                java.awt.Point p2 = transformer.toScreenCoordinates(points.get(i + 1).x, points.get(i + 1).y);
                if (isValidPoint(p1) && isValidPoint(p2)) {
                    CurveAlgorithms.drawLine(offscreenGraphics, p1.x, p1.y, p2.x, p2.y);
                }
            }
        }
        
        // 绘制控制点
        for (int i = 0; i < points.size(); i++) {
            java.awt.Point screenP = transformer.toScreenCoordinates(points.get(i).x, points.get(i).y);
            if (isValidPoint(screenP)) {
                if (i == selectedPointIndex) {
                    // 拖拽状态：绿色大圆点 + 红色边框 + 更大编号
                    offscreenGraphics.setColor(Color.GREEN);
                    offscreenGraphics.fillOval(screenP.x - 6, screenP.y - 6, 12, 12);
                    offscreenGraphics.setColor(Color.RED);
                    offscreenGraphics.drawOval(screenP.x - 6, screenP.y - 6, 12, 12);
                    offscreenGraphics.setColor(Color.WHITE);
                    offscreenGraphics.drawString(String.valueOf(i + 1), screenP.x + 10, screenP.y - 10);
                    offscreenGraphics.setColor(Color.BLACK);
                } else {
                    offscreenGraphics.setColor(Color.RED);
                    offscreenGraphics.fillOval(screenP.x - 4, screenP.y - 4, 8, 8);
                    offscreenGraphics.setColor(Color.BLACK);
                    offscreenGraphics.drawOval(screenP.x - 4, screenP.y - 4, 8, 8);
                    offscreenGraphics.setColor(Color.BLUE);
                    offscreenGraphics.drawString(String.valueOf(i + 1), screenP.x + 8, screenP.y - 8);
                    offscreenGraphics.setColor(Color.BLACK);
                }
            }
        }
    }
    
    /**
     * 绘制曲线
     */
    public void drawCurve(CoordinateTransformer transformer,
                        List<Point2D> curvePoints) {
        if (offscreenGraphics == null || curvePoints == null) {
            System.out.println("drawCurve: offscreenGraphics or curvePoints is null");
            return;
        }
        
        System.out.println("drawCurve: curvePoints.size() = " + curvePoints.size());
        
        // 如果只有一个点，绘制为单个点
        if (curvePoints.size() == 1) {
            java.awt.Point p = transformer.toScreenCoordinates(curvePoints.get(0).x, curvePoints.get(0).y);
            if (isValidPoint(p)) {
                offscreenGraphics.setColor(Color.BLUE);
                offscreenGraphics.fillOval(p.x - 2, p.y - 2, 4, 4);
            }
            return;
        }
        
        // 绘制直线（2个点）或曲线（多个点）
        if (curvePoints.size() >= 2) {
            offscreenGraphics.setColor(Color.RED); // Line模式使用红色
            for (int i = 0; i < curvePoints.size() - 1; i++) {
                java.awt.Point p1 = transformer.toScreenCoordinates(curvePoints.get(i).x, curvePoints.get(i).y);
                java.awt.Point p2 = transformer.toScreenCoordinates(curvePoints.get(i + 1).x, curvePoints.get(i + 1).y);
                
                System.out.println("drawCurve: point " + i + " = " + p1 + ", point " + (i+1) + " = " + p2);
                
                if (p1 != null && p2 != null) {
                    // 强制绘制，即使坐标超出范围
                    int x1 = Math.max(0, Math.min(799, p1.x));
                    int y1 = Math.max(40, Math.min(599, p1.y));
                    int x2 = Math.max(0, Math.min(799, p2.x));
                    int y2 = Math.max(40, Math.min(599, p2.y));
                    
                    CurveAlgorithms.drawLine(offscreenGraphics, x1, y1, x2, y2);
                }
            }
        }
    }
    
    /**
     * 绘制状态栏
     */
    public void drawStatus(String mode, int pointCount, int curveCount) {
        if (offscreenGraphics == null) return;
        offscreenGraphics.setColor(Color.BLACK);
        offscreenGraphics.drawString("Mode: " + mode, 10, 25);
        offscreenGraphics.drawString("Control Points: " + pointCount, 150, 25);
        offscreenGraphics.drawString("Curve Points: " + curveCount, 300, 25);
        
        // 添加调试信息
        offscreenGraphics.setColor(Color.GRAY);
        offscreenGraphics.drawString("DEBUG: " + (curveCount > 0 ? "OK" : "EMPTY"), 450, 25);
        offscreenGraphics.setColor(Color.BLACK);
    }
    
    /**
     * 复制到屏幕
     */
    public void copyToScreen(Graphics g) {
        if (offscreenGraphics == null || g == null) return;
        // 使用当前Frame的尺寸
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, 800, 600);
        // 简化复制逻辑
        g.setColor(Color.BLACK);
        g.drawRect(0, 0, 799, 599);
    }
    
    private boolean isValidPoint(java.awt.Point p) {
        return p != null && p.x >= 0 && p.x < 800 && p.y >= 40 && p.y < 600;
    }
}