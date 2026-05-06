package main.java;

import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;

/**
 * 主程序入口 - 负责UI布局和事件处理
 * 体现"关注点分离"设计原则
 */
public class CurveDrawer extends Frame implements ActionListener, MouseListener, MouseMotionListener {
    
    // 配置参数
    private static final double MIN_X = -10.0, MAX_X = 10.0;
    private static final double MIN_Y = -10.0, MAX_Y = 10.0;
    
    // 业务对象
    private final CoordinateTransformer transformer;
    private final CurveRenderer renderer;
    private final List<Point2D> controlPoints;
    private final List<Point2D> curvePoints;
    
    // 双缓冲相关
    private Image offscreenImage;
    
    // 状态管理
    private enum DrawMode { POINTS, BEZIER, SPLINE, LINE, DRAG_POINT }
    private DrawMode currentMode = DrawMode.POINTS;
    private DrawMode lastCurveMode = DrawMode.BEZIER; // 记录最后的曲线模式
    private Point mouseStart = null;
    private Point mouseCurrent = null;
    private int selectedPointIndex = -1;
    
    public CurveDrawer() {
        super("计算几何大作业 - 交互式曲线绘制工具");
        setSize(800, 600);
        setLocation(100, 50);
        setLayout(new BorderLayout());
        
        // 初始化业务对象
        this.transformer = new CoordinateTransformer(MIN_X, MAX_X, MIN_Y, MAX_Y);
        this.renderer = new CurveRenderer();
        this.controlPoints = new ArrayList<>();
        this.curvePoints = new ArrayList<>();
        
        // UI组件
        Panel controlPanel = new Panel(new FlowLayout());
        Button pointsBtn = new Button("Points");
        pointsBtn.addActionListener(e -> currentMode = DrawMode.POINTS);
        
        Button bezierBtn = new Button("Bezier");
        bezierBtn.addActionListener(e -> {
            currentMode = DrawMode.BEZIER;
            lastCurveMode = DrawMode.BEZIER;
        });
        
        Button splineBtn = new Button("Spline");
        splineBtn.addActionListener(e -> {
            currentMode = DrawMode.SPLINE;
            lastCurveMode = DrawMode.SPLINE;
        });
        
        Button lineBtn = new Button("Line");
        lineBtn.addActionListener(e -> currentMode = DrawMode.LINE);
        
        Button dragBtn = new Button("Drag Point");
        dragBtn.addActionListener(e -> currentMode = DrawMode.DRAG_POINT);
        
        Button clearBtn = new Button("Clear");
        clearBtn.addActionListener(e -> {
            controlPoints.clear();
            curvePoints.clear();
            repaint();
        });
        
        controlPanel.add(pointsBtn);
        controlPanel.add(bezierBtn);
        controlPanel.add(splineBtn);
        controlPanel.add(lineBtn);
        controlPanel.add(dragBtn);
        controlPanel.add(clearBtn);
        
        add(controlPanel, "North");
        
        // 事件监听
        addMouseListener(this);
        addMouseMotionListener(this);
        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                switch (e.getKeyCode()) {
                    case KeyEvent.VK_P: currentMode = DrawMode.POINTS; break;
                    case KeyEvent.VK_B: currentMode = DrawMode.BEZIER; break;
                    case KeyEvent.VK_S: currentMode = DrawMode.SPLINE; break;
                    case KeyEvent.VK_L: currentMode = DrawMode.LINE; break;
                    case KeyEvent.VK_D: currentMode = DrawMode.DRAG_POINT; break;
                    case KeyEvent.VK_C: controlPoints.clear(); curvePoints.clear(); repaint(); break;
                    case KeyEvent.VK_ESCAPE: selectedPointIndex = -1; repaint(); break;
                }
            }
        });
        setFocusable(true);
        
        // 窗口关闭
        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) { System.exit(0); }
        });
        
        setVisible(true);
    }
    
    @Override
    public void paint(Graphics g) {
        // 创建双缓冲图像
        if (offscreenImage == null) {
            offscreenImage = createImage(800, 600);
            renderer.setOffscreenBuffer(offscreenImage);
        }
        
        // 清空缓冲区
        renderer.clear();
        
        // 绘制所有内容
        renderer.drawAxes(transformer);
        renderer.drawControlPoints(transformer, controlPoints, selectedPointIndex);
        renderer.drawCurve(transformer, curvePoints);
        renderer.drawStatus(currentMode.name(), controlPoints.size(), curvePoints.size());
        
        // 复制到屏幕
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, 800, 600);
        g.drawImage(offscreenImage, 0, 0, this);
    }
    
    @Override
    public void update(Graphics g) { paint(g); }
    
    // 鼠标事件处理（保持简洁）
    @Override
    public void mousePressed(MouseEvent e) {
        // 移除 y < 40 的限制，让整个绘图区域都可交互
        // 控制面板高度为 40，但鼠标事件应该在整个窗口工作
        Point2D mathPoint = transformer.toMathCoordinates(e.getX(), e.getY());
        
        switch (currentMode) {
            case POINTS:
                // Points模式：只添加控制点，不生成任何曲线
                controlPoints.add(mathPoint);
                // 确保curvePoints为空
                curvePoints.clear();
                break;
            case LINE:
                // Line 模式调试：显示当前状态
                System.out.println("LINE mode: mouseStart=" + mouseStart + ", mathPoint=" + mathPoint);
                
                if (mouseStart == null) {
                    // 第一次点击：记录起点
                    System.out.println("LINE: First click at " + e.getX() + "," + e.getY());
                    mouseStart = new Point(e.getX(), e.getY());
                    // 添加第一个控制点（用于显示）
                    controlPoints.clear();
                    controlPoints.add(mathPoint);
                    // 初始化 curvePoints 为空列表
                    curvePoints.clear();
                    repaint(); // 第一次点击也要重绘
                } else {
                    // 第二次点击：记录终点，生成直线
                    System.out.println("LINE: Second click at " + e.getX() + "," + e.getY());
                    Point2D p1 = transformer.toMathCoordinates(mouseStart.x, mouseStart.y);
                    controlPoints.clear();
                    controlPoints.add(p1);
                    controlPoints.add(mathPoint);
                    
                    // 直线就是两点
                    curvePoints.clear();
                    curvePoints.add(p1);
                    curvePoints.add(mathPoint);
                    
                    mouseStart = null;
                }
                break;
            case BEZIER:
                controlPoints.add(mathPoint);
                if (controlPoints.size() >= 2) {
                    curvePoints.clear();
                    curvePoints.addAll(CurveAlgorithms.calculateBezierCurve(controlPoints, 50));
                }
                break;
            case SPLINE:
                controlPoints.add(mathPoint);
                if (controlPoints.size() >= 2) {
                    curvePoints.clear();
                    curvePoints.addAll(CurveAlgorithms.calculateSplineCurve(controlPoints, 100));
                }
                break;
            case DRAG_POINT:
                selectedPointIndex = findClosestPoint(e.getX(), e.getY());
                // DRAG_POINT 模式：只选择点，不更新曲线
                break;
        }
        repaint();
    }
    
    @Override
    public void mouseDragged(MouseEvent e) {
        mouseCurrent = new Point(e.getX(), e.getY());
        
        // 终极修复：在 DRAG_POINT 模式下，只更新控制点，不重新计算曲线
        if (selectedPointIndex != -1 && selectedPointIndex < controlPoints.size()) {
            Point2D mathPoint = transformer.toMathCoordinates(e.getX(), e.getY());
            controlPoints.set(selectedPointIndex, mathPoint);
            
            // 只在非 DRAG_POINT 模式下调用 updateCurve()
            if (currentMode != DrawMode.DRAG_POINT) {
                updateCurve();
            }
            
            repaint(); // 强制重绘
        }
    }
    
    @Override
    public void mouseReleased(MouseEvent e) {
        // 只重置 mouseCurrent，不要重置 mouseStart（Line模式需要保持）
        mouseCurrent = null;
        // 终极修复：总是重置选中状态，避免状态残留
        selectedPointIndex = -1;
        repaint();
    }
    
    // 其他空实现
    @Override public void mouseClicked(MouseEvent e) {}
    @Override public void mouseEntered(MouseEvent e) {}
    @Override public void mouseExited(MouseEvent e) {}
    @Override public void mouseMoved(MouseEvent e) {}
    @Override public void actionPerformed(ActionEvent e) {}
    
    private int findClosestPoint(int x, int y) {
        int index = -1;
        double minDistance = Double.MAX_VALUE;
        // 增加查找半径到20像素，提高拖拽灵敏度
        final double SEARCH_RADIUS = 20.0;
        
        for (int i = 0; i < controlPoints.size(); i++) {
            java.awt.Point screenP = transformer.toScreenCoordinates(controlPoints.get(i).x, controlPoints.get(i).y);
            if (screenP == null) continue;
            
            double distance = Math.sqrt(Math.pow(screenP.x - x, 2) + Math.pow(screenP.y - y, 2));
            if (distance < minDistance && distance < SEARCH_RADIUS) {
                minDistance = distance;
                index = i;
            }
        }
        return index;
    }
    
    private void updateCurve() {
        // 拖拽时总是重新计算当前模式的曲线
        curvePoints.clear();
        
        // 确定要使用的曲线模式
        DrawMode curveMode = currentMode;
        if (currentMode == DrawMode.DRAG_POINT) {
            // 在拖拽模式下，使用最后选择的曲线模式
            curveMode = lastCurveMode;
        }
        
        switch (curveMode) {
            case BEZIER:
                if (controlPoints.size() == 1) {
                    // 单点：显示为单个点
                    curvePoints.add(controlPoints.get(0));
                } else if (controlPoints.size() >= 2) {
                    curvePoints.addAll(CurveAlgorithms.calculateBezierCurve(controlPoints, 50));
                }
                break;
            case SPLINE:
                if (controlPoints.size() == 1) {
                    // 单点：显示为单个点
                    curvePoints.add(controlPoints.get(0));
                } else if (controlPoints.size() >= 2) {
                    curvePoints.addAll(CurveAlgorithms.calculateSplineCurve(controlPoints, 100));
                }
                break;
            case LINE:
                if (controlPoints.size() >= 1) {
                    // 直线模式：至少显示一个点
                    curvePoints.add(controlPoints.get(0));
                    if (controlPoints.size() >= 2) {
                        curvePoints.add(controlPoints.get(controlPoints.size() - 1));
                    }
                }
                break;
            case POINTS:
                // 点模式：只显示控制点，不生成曲线
                curvePoints.clear();
                break;
            case DRAG_POINT:
                // DRAG_POINT 模式：完全不修改 curvePoints
                // 保持之前模式的曲线状态
                break;
        }
    }
    
    public static void main(String[] args) {
        java.awt.EventQueue.invokeLater(() -> new CurveDrawer());
    }
}