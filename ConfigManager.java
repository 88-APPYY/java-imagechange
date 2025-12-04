import java.io.*;
import java.util.Properties;

/**
 * 配置管理类，用于处理用户配置的保存和加载
 */
public class ConfigManager {
    private static final String CONFIG_FILE = "config.properties";
    private static final String KEY_WINDOW_WIDTH = "window.width";
    private static final String KEY_WINDOW_HEIGHT = "window.height";
    
    private Properties properties;
    private static ConfigManager instance;
    
    private ConfigManager() {
        properties = new Properties();
        loadConfig();
    }
    
    /**
     * 获取单例实例
     */
    public static ConfigManager getInstance() {
        if (instance == null) {
            instance = new ConfigManager();
        }
        return instance;
    }
    
    /**
     * 加载配置文件
     */
    private void loadConfig() {
        try (FileInputStream fis = new FileInputStream(CONFIG_FILE)) {
            properties.load(fis);
            System.out.println("配置文件加载成功");
        } catch (IOException e) {
            // 如果配置文件不存在，使用默认值
            System.out.println("配置文件不存在，将使用默认值");
            setDefaultValues();
        }
    }
    
    /**
     * 设置默认配置值
     */
    private void setDefaultValues() {
        setWindowWidth(1640);
        setWindowHeight(1000);
        saveConfig();
    }
    
    /**
     * 保存配置到文件
     */
    public void saveConfig() {
        try (FileOutputStream fos = new FileOutputStream(CONFIG_FILE)) {
            properties.store(fos, "Application Configuration");
            System.out.println("配置文件保存成功");
        } catch (IOException e) {
            System.err.println("保存配置文件失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取窗口宽度配置
     */
    public int getWindowWidth() {
        String value = properties.getProperty(KEY_WINDOW_WIDTH);
        return value != null ? Integer.parseInt(value) : 1640;
    }
    
    /**
     * 设置窗口宽度配置
     */
    public void setWindowWidth(int width) {
        properties.setProperty(KEY_WINDOW_WIDTH, String.valueOf(width));
    }
    
    /**
     * 获取窗口高度配置
     */
    public int getWindowHeight() {
        String value = properties.getProperty(KEY_WINDOW_HEIGHT);
        return value != null ? Integer.parseInt(value) : 1000;
    }
    
    /**
     * 设置窗口高度配置
     */
    public void setWindowHeight(int height) {
        properties.setProperty(KEY_WINDOW_HEIGHT, String.valueOf(height));
    }
    
    /**
     * 重置配置为默认值
     */
    public void resetToDefaults() {
        setDefaultValues();
    }
}
