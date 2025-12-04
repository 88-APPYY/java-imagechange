import java.awt.*;
import javax.swing.*;

/**
 * 分辨率适配器类，用于处理Java应用程序的分辨率自适应问题
 */
public class ResolutionAdapter {
    // 目标分辨率阈值
    private static final int TARGET_WIDTH = 1080;
    private static final int TARGET_HEIGHT = 800;
    
    // 单例实例
    private static ResolutionAdapter instance;
    
    // 屏幕分辨率信息
    private Dimension screenSize;
    private double scaleRatio;
    private boolean needScale;
    
    private ResolutionAdapter() {
        // 获取屏幕分辨率
        screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        
        // 计算缩放比例：当屏幕分辨率低于目标分辨率时，按比例缩小
        // 当屏幕分辨率高于或等于目标分辨率时，不进行缩放
        double widthRatio = (double) screenSize.width / TARGET_WIDTH;
        double heightRatio = (double) screenSize.height / TARGET_HEIGHT;
        
        // 取较小的比例作为缩放比例，但不超过1.0
        scaleRatio = Math.min(Math.min(widthRatio, heightRatio), 1.0);
        
        // 判断是否需要缩放：只有当屏幕分辨率低于目标分辨率时才需要缩放
        needScale = (widthRatio < 1.0 || heightRatio < 1.0);
        
        System.out.println("屏幕分辨率: " + screenSize.width + "x" + screenSize.height);
        System.out.println("缩放比例: " + scaleRatio);
        System.out.println("是否需要缩放: " + needScale);
    }
    
    /**
     * 获取单例实例
     */
    public static ResolutionAdapter getInstance() {
        if (instance == null) {
            instance = new ResolutionAdapter();
        }
        return instance;
    }
    
    /**
     * 检测是否需要分辨率自适应
     */
    public boolean needAdapt() {
        return needScale;
    }
    
    /**
     * 获取缩放比例
     */
    public double getScaleRatio() {
        return scaleRatio;
    }
    
    /**
     * 获取自适应后的尺寸
     */
    public int getScaledSize(int originalSize) {
        return (int) (originalSize * scaleRatio);
    }
    
    /**
     * 获取自适应后的位置
     */
    public int getScaledPosition(int originalPosition) {
        return (int) (originalPosition * scaleRatio);
    }
    
    /**
     * 自适应JFrame窗口
     */
    public void adaptFrame(JFrame frame, int originalWidth, int originalHeight) {
        if (needScale) {
            int newWidth = getScaledSize(originalWidth);
            int newHeight = getScaledSize(originalHeight);
            
            frame.setSize(newWidth, newHeight);
            
            // 启用窗口滚动条，避免与null布局冲突
            JScrollPane scrollPane = new JScrollPane(frame.getContentPane(),
                                                        JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                                                        JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
            scrollPane.setPreferredSize(new Dimension(newWidth, newHeight));
            
            // 移除原有内容并添加滚动条
            frame.getContentPane().removeAll();
            frame.getContentPane().setLayout(new BorderLayout());
            frame.getContentPane().add(scrollPane, BorderLayout.CENTER);
            
            frame.revalidate();
            frame.repaint();
        }
    }
    
    /**
     * 自适应组件位置和大小
     */
    public void adaptComponent(Component component, int x, int y, int width, int height) {
        if (needScale) {
            int newX = getScaledPosition(x);
            int newY = getScaledPosition(y);
            int newWidth = getScaledSize(width);
            int newHeight = getScaledSize(height);
            
            component.setBounds(newX, newY, newWidth, newHeight);
        } else {
            component.setBounds(x, y, width, height);
        }
    }
    
    /**
     * 自适应字体大小
     */
    public Font getScaledFont(Font originalFont) {
        if (needScale) {
            int newSize = getScaledSize(originalFont.getSize());
            return new Font(originalFont.getName(), originalFont.getStyle(), newSize);
        } else {
            return originalFont;
        }
    }
}
