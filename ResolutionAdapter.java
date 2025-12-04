import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.util.Properties;
import java.util.List;
import java.util.ArrayList;

/**
 * 分辨率适配工具类
 * 负责检测屏幕分辨率并自动适配窗口大小
 * 提供手动分辨率设置功能
 */
public class ResolutionAdapter {
    // 默认目标分辨率
    private static final int DEFAULT_TARGET_WIDTH = 1640;
    private static final int DEFAULT_TARGET_HEIGHT = 1000;
    
    // 最小支持分辨率
    private static final int MIN_SUPPORTED_WIDTH = 1080;
    private static final int MIN_SUPPORTED_HEIGHT = 800;
    
    // 配置文件路径
    private static final String CONFIG_FILE = "config.properties";
    
    // 单例实例
    private static ResolutionAdapter instance;
    
    // 屏幕信息
    private Dimension screenSize;
    private double scaleFactor;
    private boolean isLowResolution;
    
    // 用户自定义分辨率
    private int customWidth;
    private int customHeight;
    private boolean useCustomResolution;
    
    private ResolutionAdapter() {
        loadConfig();
        detectScreenResolution();
    }
    
    public static ResolutionAdapter getInstance() {
        if (instance == null) {
            instance = new ResolutionAdapter();
        }
        return instance;
    }
    
    /**
     * 检测屏幕分辨率
     */
    private void detectScreenResolution() {
        screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        
        // 检查是否低于最小支持分辨率
        isLowResolution = (screenSize.width < MIN_SUPPORTED_WIDTH || screenSize.height < MIN_SUPPORTED_HEIGHT);
        
        // 计算缩放因子
        if (isLowResolution) {
            double widthScale = (double) screenSize.width / DEFAULT_TARGET_WIDTH;
            double heightScale = (double) screenSize.height / DEFAULT_TARGET_HEIGHT;
            scaleFactor = Math.min(widthScale, heightScale) * 0.9; // 留10%的边距
        } else {
            scaleFactor = 1.0;
        }
    }
    
    /**
     * 加载配置文件
     */
    private void loadConfig() {
        Properties properties = new Properties();
        try (FileInputStream fis = new FileInputStream(CONFIG_FILE)) {
            properties.load(fis);
            useCustomResolution = Boolean.parseBoolean(properties.getProperty("useCustomResolution", "false"));
            customWidth = Integer.parseInt(properties.getProperty("customWidth", String.valueOf(DEFAULT_TARGET_WIDTH)));
            customHeight = Integer.parseInt(properties.getProperty("customHeight", String.valueOf(DEFAULT_TARGET_HEIGHT)));
        } catch (IOException | NumberFormatException e) {
            // 如果配置文件不存在或格式错误，使用默认值
            useCustomResolution = false;
            customWidth = DEFAULT_TARGET_WIDTH;
            customHeight = DEFAULT_TARGET_HEIGHT;
        }
    }
    
    /**
     * 保存配置到文件
     */
    private void saveConfig() {
        try {
            // 创建配置文件目录（如果不存在）
            File configDir = new File("config");
            if (!configDir.exists() && !configDir.mkdir()) {
                System.err.println("无法创建配置目录: " + configDir.getAbsolutePath());
                return;
            }
            
            File configFile = new File(configDir, "resolution.properties");
            Properties props = new Properties();
            props.setProperty("useCustomResolution", String.valueOf(useCustomResolution));
            props.setProperty("customWidth", String.valueOf(customWidth));
            props.setProperty("customHeight", String.valueOf(customHeight));
            
            try (OutputStream output = new FileOutputStream(configFile)) {
                props.store(output, "Resolution Configuration");
            }
        } catch (IOException e) {
            System.err.println("保存配置文件失败: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * 获取适配后的窗口宽度
     */
    public int getAdaptedWidth() {
        if (useCustomResolution) {
            return customWidth;
        }
        
        if (isLowResolution) {
            return (int) (DEFAULT_TARGET_WIDTH * scaleFactor);
        }
        
        return DEFAULT_TARGET_WIDTH;
    }
    
    /**
     * 获取适配后的窗口高度
     */
    public int getAdaptedHeight() {
        if (useCustomResolution) {
            return customHeight;
        }
        
        if (isLowResolution) {
            return (int) (DEFAULT_TARGET_HEIGHT * scaleFactor);
        }
        
        return DEFAULT_TARGET_HEIGHT;
    }
    
    /**
     * 获取缩放因子
     */
    public double getScaleFactor() {
        if (useCustomResolution) {
            double widthScale = (double) customWidth / DEFAULT_TARGET_WIDTH;
            double heightScale = (double) customHeight / DEFAULT_TARGET_HEIGHT;
            return Math.min(widthScale, heightScale);
        }
        
        return scaleFactor;
    }
    
    /**
     * 检查是否需要适配低分辨率
     */
    public boolean isLowResolution() {
        return isLowResolution;
    }
    
    /**
     * 设置自定义分辨率
     */
    public void setCustomResolution(int width, int height) {
        this.customWidth = width;
        this.customHeight = height;
        this.useCustomResolution = true;
        saveConfig();
    }
    
    /**
     * 重置为自动适配
     */
    public void resetToAuto() {
        this.useCustomResolution = false;
        saveConfig();
    }
    
    /**
     * 应用分辨率适配到窗口
     * @param frame 要适配的窗口
     */
    public void applyToFrame(JFrame frame) {
        if (frame == null) {
            return; // 空检查，避免空指针异常
        }
        
        try {
            int width = getAdaptedWidth();
            int height = getAdaptedHeight();
            
            // 设置窗口大小，确保不超过屏幕尺寸
            Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
            width = Math.min(width, screenSize.width - 100); // 减去100像素边距
            height = Math.min(height, screenSize.height - 100); // 减去100像素边距
            
            // 确保窗口大小不小于最小尺寸
            width = Math.max(800, width);
            height = Math.max(600, height);
            
            frame.setSize(width, height);
            frame.setLocationRelativeTo(null); // 居中显示
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            
            // 确保内容面板有合适的布局和大小
            Container contentPane = frame.getContentPane();
            if (contentPane.getLayout() == null) { // null布局
                // 为null布局添加滚动条支持
                JScrollPane scrollPane = new JScrollPane(contentPane);
                scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
                scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
                scrollPane.setBorder(null);
                frame.setContentPane(scrollPane);
            }
        } catch (Exception e) {
            e.printStackTrace();
            // 如果出现异常，使用默认大小
            frame.setSize(800, 600);
            frame.setLocationRelativeTo(null);
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        }
    }
    
    /**
     * 缩放组件的位置和大小
     * @param component 要缩放的组件
     * @param x 原始x坐标
     * @param y 原始y坐标
     * @param width 原始宽度
     * @param height 原始高度
     */
    public void scaleComponent(Component component, int x, int y, int width, int height) {
        if (component == null) {
            return; // 空检查，避免空指针异常
        }
        
        double scale = getScaleFactor();
        
        int scaledX = Math.max(0, (int) (x * scale)); // 确保x坐标不小于0
        int scaledY = Math.max(0, (int) (y * scale)); // 确保y坐标不小于0
        int scaledWidth = Math.max(30, (int) (width * scale)); // 设置最小宽度为30
        int scaledHeight = Math.max(20, (int) (height * scale)); // 设置最小高度为20
        
        component.setBounds(scaledX, scaledY, scaledWidth, scaledHeight);
        
        // 缩放字体
        Font originalFont = component.getFont();
        if (originalFont != null) {
            int originalSize = originalFont.getSize();
            int scaledSize = Math.max(8, (int) (originalSize * scale)); // 设置最小字体大小为8
            component.setFont(originalFont.deriveFont((float) scaledSize));
        }
    }
    
    /**
     * 显示分辨率设置对话框
     * @param parent 父窗口
     */
    public void showResolutionSettingsDialog(JFrame parent) {
        if (parent == null || !parent.isVisible()) {
            return; // 父窗口不存在或不可见时不显示对话框
        }
        
        JDialog dialog = new JDialog(parent, "分辨率设置", true);
        dialog.setSize(450, 250);
        dialog.setLocationRelativeTo(parent);
        dialog.setLayout(new GridLayout(5, 2, 10, 10));
        dialog.setResizable(false);
        
        try {
            // 当前屏幕分辨率信息
            Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
            JLabel screenInfoLabel = new JLabel("当前屏幕分辨率: " + screenSize.width + "×" + screenSize.height);
            dialog.add(screenInfoLabel);
            dialog.add(new JLabel()); // 占位符
            
            // 当前缩放因子信息
            JLabel scaleInfoLabel = new JLabel("当前缩放因子: " + String.format("%.2f", getScaleFactor()));
            dialog.add(scaleInfoLabel);
            dialog.add(new JLabel()); // 占位符
            
            // 目标宽度输入
            dialog.add(new JLabel("目标宽度:"));
            JTextField widthField = new JTextField(String.valueOf(customWidth));
            widthField.setHorizontalAlignment(JTextField.CENTER);
            dialog.add(widthField);
            
            // 目标高度输入
            dialog.add(new JLabel("目标高度:"));
            JTextField heightField = new JTextField(String.valueOf(customHeight));
            heightField.setHorizontalAlignment(JTextField.CENTER);
            dialog.add(heightField);
            
            // 使用自定义分辨率复选框
            dialog.add(new JLabel("使用自定义分辨率:"));
            JCheckBox useCustom = new JCheckBox();
            useCustom.setSelected(useCustomResolution);
            dialog.add(useCustom);
            
            // 禁用/启用输入框
            widthField.setEnabled(useCustomResolution);
            heightField.setEnabled(useCustomResolution);
            
            useCustom.addActionListener(e -> {
                boolean enabled = useCustom.isSelected();
                widthField.setEnabled(enabled);
                heightField.setEnabled(enabled);
            });
            
            // 确定按钮
            JButton okButton = new JButton("确定");
            okButton.addActionListener(e -> {
                try {
                    int newWidth = Integer.parseInt(widthField.getText().trim());
                    int newHeight = Integer.parseInt(heightField.getText().trim());
                    
                    // 验证分辨率是否有效
                    if (newWidth >= 800 && newHeight >= 600) {
                        // 检查是否超过屏幕分辨率
                        if (newWidth > screenSize.width || newHeight > screenSize.height) {
                            int option = JOptionPane.showConfirmDialog(
                                dialog,
                                "设置的分辨率超过了屏幕分辨率，可能会导致显示问题，是否继续？",
                                "警告",
                                JOptionPane.YES_NO_OPTION,
                                JOptionPane.WARNING_MESSAGE
                            );
                            
                            if (option != JOptionPane.YES_OPTION) {
                                return;
                            }
                        }
                        
                        useCustomResolution = useCustom.isSelected();
                        if (useCustomResolution) {
                            customWidth = newWidth;
                            customHeight = newHeight;
                        }
                        saveConfig();
                        
                        // 显示重启提示
                        int option = JOptionPane.showConfirmDialog(
                            dialog,
                            "分辨率设置已保存，是否立即重启应用以生效？",
                            "重启提示",
                            JOptionPane.YES_NO_OPTION,
                            JOptionPane.INFORMATION_MESSAGE
                        );
                        
                        if (option == JOptionPane.YES_OPTION) {
                            restartApplication(parent);
                        }
                        
                        dialog.dispose();
                    } else {
                        JOptionPane.showMessageDialog(
                            dialog,
                            "分辨率不能小于最小值 800×600",
                            "错误",
                            JOptionPane.ERROR_MESSAGE
                        );
                    }
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(
                        dialog,
                        "请输入有效的数字",
                        "错误",
                        JOptionPane.ERROR_MESSAGE
                    );
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(
                        dialog,
                        "保存设置失败: " + ex.getMessage(),
                        "错误",
                        JOptionPane.ERROR_MESSAGE
                    );
                }
            });
            dialog.add(okButton);
            
            // 取消按钮
            JButton cancelButton = new JButton("取消");
            cancelButton.addActionListener(e -> dialog.dispose());
            dialog.add(cancelButton);
            
            dialog.setVisible(true);
        } catch (Exception e) {
            System.err.println("显示分辨率设置对话框失败: " + e.getMessage());
            e.printStackTrace();
            JOptionPane.showMessageDialog(
                parent,
                "显示分辨率设置对话框失败",
                "错误",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }
    
    /**
     * 重启应用程序
     */
    private void restartApplication(JFrame parent) {
        try {
            String java = System.getProperty("java.home") + "/bin/java";
            String classPath = System.getProperty("java.class.path");
            String mainClass = System.getProperty("sun.java.command");
            
            // 处理可能包含参数的主类名
            if (mainClass != null && mainClass.contains(" ")) {
                mainClass = mainClass.split(" ")[0];
            }
            
            if (mainClass == null || mainClass.isEmpty()) {
                // 如果无法获取主类名，尝试从当前类推断
                mainClass = getClass().getPackage().getName() + ".ResolutionAdapter";
            }
            
            List<String> command = new ArrayList<>();
            command.add(java);
            command.add("-cp");
            command.add(classPath);
            command.add(mainClass);
            
            ProcessBuilder processBuilder = new ProcessBuilder(command);
            processBuilder.inheritIO(); // 继承标准输入输出
            processBuilder.start();
            
            // 延迟退出，确保新进程有足够时间启动
            Thread.sleep(500);
            System.exit(0);
        } catch (Exception e) {
            System.err.println("重启应用程序失败: " + e.getMessage());
            e.printStackTrace();
            JOptionPane.showMessageDialog(
                parent,
                "重启应用程序失败，请手动重启",
                "错误",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }
}