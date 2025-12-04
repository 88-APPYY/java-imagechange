import java.awt.*;
import java.io.*;
import java.util.Properties;
import javax.swing.*;

public class ResolutionAdapter {
    private static final String CONFIG_FILE = "resolution.properties";
    private static final int DEFAULT_WIDTH = 1640;
    private static final int DEFAULT_HEIGHT = 1000;
    private static final int MIN_WIDTH = 1080;
    private static final int MIN_HEIGHT = 800;
    
    private static Properties config = new Properties();
    
    static {
        loadConfig();
    }
    
    private static void loadConfig() {
        try (FileInputStream fis = new FileInputStream(CONFIG_FILE)) {
            config.load(fis);
        } catch (IOException e) {
            // 如果配置文件不存在，使用默认值
            config.setProperty("width", String.valueOf(DEFAULT_WIDTH));
            config.setProperty("height", String.valueOf(DEFAULT_HEIGHT));
            saveConfig();
        }
    }
    
    private static void saveConfig() {
        try (FileOutputStream fos = new FileOutputStream(CONFIG_FILE)) {
            config.store(fos, "Resolution Settings");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    
    public static Dimension getOptimalResolution() {
        // 获取用户保存的分辨率设置
        int savedWidth = Integer.parseInt(config.getProperty("width"));
        int savedHeight = Integer.parseInt(config.getProperty("height"));
        
        // 如果用户已经设置了分辨率，直接使用
        if (savedWidth != DEFAULT_WIDTH || savedHeight != DEFAULT_HEIGHT) {
            return new Dimension(savedWidth, savedHeight);
        }
        
        // 否则，根据屏幕分辨率自动调整
        Toolkit toolkit = Toolkit.getDefaultToolkit();
        Dimension screenSize = toolkit.getScreenSize();
        int screenWidth = screenSize.width;
        int screenHeight = screenSize.height;
        
        // 如果屏幕分辨率低于最小值，按比例缩放
        if (screenWidth < MIN_WIDTH || screenHeight < MIN_HEIGHT) {
            double widthRatio = (double) screenWidth / MIN_WIDTH;
            double heightRatio = (double) screenHeight / MIN_HEIGHT;
            double scale = Math.min(widthRatio, heightRatio);
            
            int newWidth = (int) (DEFAULT_WIDTH * scale);
            int newHeight = (int) (DEFAULT_HEIGHT * scale);
            
            return new Dimension(newWidth, newHeight);
        }
        
        // 否则，使用默认分辨率
        return new Dimension(DEFAULT_WIDTH, DEFAULT_HEIGHT);
    }
    
    public static void setResolution(int width, int height) {
        config.setProperty("width", String.valueOf(width));
        config.setProperty("height", String.valueOf(height));
        saveConfig();
    }
    
    public static void applyResolution(Frame frame, int width, int height) {
        frame.setSize(width, height);
        frame.setLocationRelativeTo(null); // 居中显示
        frame.setResizable(true);
        
        // 如果窗口大小超过屏幕分辨率，启用滚动条
        Toolkit toolkit = Toolkit.getDefaultToolkit();
        Dimension screenSize = toolkit.getScreenSize();
        if (width > screenSize.width || height > screenSize.height) {
            if (frame instanceof JFrame) {
                JFrame jFrame = (JFrame) frame;
                
                // 获取窗口的内容面板
                Container contentPane = jFrame.getContentPane();
                
                // 创建一个带滚动条的面板
                JScrollPane scrollPane = new JScrollPane(contentPane);
                scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
                scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
                
                // 设置窗口的内容面板为滚动面板
                jFrame.setContentPane(scrollPane);
            }
        }
    }
    
    public static void applyComponentScaling(Component component, double scale) {
        if (component instanceof Container) {
            Container container = (Container) component;
            for (Component child : container.getComponents()) {
                applyComponentScaling(child, scale);
            }
        }
        
        // 缩放组件的大小和位置
        Rectangle bounds = component.getBounds();
        component.setBounds(
            (int) (bounds.x * scale),
            (int) (bounds.y * scale),
            (int) (bounds.width * scale),
            (int) (bounds.height * scale)
        );
        
        // 缩放字体
        if (component instanceof JComponent) {
            JComponent jComponent = (JComponent) component;
            Font font = jComponent.getFont();
            if (font != null) {
                jComponent.setFont(new Font(
                    font.getName(),
                    font.getStyle(),
                    (int) (font.getSize() * scale)
                ));
            }
        }
    }
}