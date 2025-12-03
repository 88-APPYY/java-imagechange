import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import javax.swing.filechooser.FileNameExtensionFilter;

public class ImageProcessor extends JFrame {
    // 窗口尺寸
    private static final int WINDOW_WIDTH = 1640;
    private static final int WINDOW_HEIGHT = 1000;

    // 组件声明
    private JTabbedPane mainTabbedPane;
    private JPanel leftPreviewPanel;
    private JPanel rightControlPanel;
    private JLabel imagePreviewLabel;
    private BufferedImage currentImage;

    // 自动描线绘图功能组件
    private JSlider speedSlider;
    private JRadioButton blackStrokeRadioButton;
    private JButton autoDrawPreviewButton;
    private JButton autoDrawGenerateButton;

    // 二次元魔幻变天功能组件
    private JTabbedPane colorCalculationTabbedPane;
    private JTabbedPane colorReplacementTabbedPane;
    private JColorChooser targetColorChooser;
    private JColorChooser replacementColorChooser;
    private JButton colorChangePreviewButton;
    private JButton colorChangeGenerateButton;

    // 辅助功能组件
    private JTextField fillFrameRateField;
    private JComboBox<String> pixelationLevelComboBox;
    private JCheckBox removeGraySpotsCheckBox;
    private JCheckBox removeWatermarkCheckBox;
    private JCheckBox blackWhiteModeCheckBox;
    private JCheckBox addQRCodeCheckBox;
    private JComboBox<String> colorLimitComboBox;
    private JComboBox<String> similarColorFilterComboBox;

    public ImageProcessor() {
        initComponents();
        setupLayout();
        addEventListeners();
        this.setVisible(true);
    }

    private void initComponents() {
        // 主窗口设置
        this.setTitle("图像处理软件 - 核心功能");
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.setSize(WINDOW_WIDTH, WINDOW_HEIGHT);
        this.setLocationRelativeTo(null);

        // 左侧预览区
        leftPreviewPanel = new JPanel(new BorderLayout());
        imagePreviewLabel = new JLabel("点击'读取图片'加载图像", SwingConstants.CENTER);
        imagePreviewLabel.setPreferredSize(new Dimension(800, 900));
        leftPreviewPanel.add(imagePreviewLabel, BorderLayout.CENTER);

        // 右侧控制区
        rightControlPanel = new JPanel(new BorderLayout());

        // 主标签页
        mainTabbedPane = new JTabbedPane();

        // 自动描线绘图标签页
        JPanel autoDrawPanel = createAutoDrawPanel();
        mainTabbedPane.addTab("自动描线绘图", autoDrawPanel);

        // 二次元魔幻变天标签页
        JPanel colorChangePanel = createColorChangePanel();
        mainTabbedPane.addTab("二次元魔幻变天", colorChangePanel);

        // 辅助功能标签页
        JPanel auxiliaryPanel = createAuxiliaryPanel();
        mainTabbedPane.addTab("辅助功能", auxiliaryPanel);

        rightControlPanel.add(mainTabbedPane, BorderLayout.CENTER);

        // 底部按钮栏
        JPanel bottomButtonPanel = new JPanel();
        JButton loadImageButton = new JButton("读取图片");
        JButton previewButton = new JButton("预览");
        JButton generateButton = new JButton("生成");
        JButton saveButton = new JButton("保存图片");

        bottomButtonPanel.add(loadImageButton);
        bottomButtonPanel.add(previewButton);
        bottomButtonPanel.add(generateButton);
        bottomButtonPanel.add(saveButton);

        rightControlPanel.add(bottomButtonPanel, BorderLayout.SOUTH);
    }

    private void setupLayout() {
        this.setLayout(new BorderLayout());
        this.add(leftPreviewPanel, BorderLayout.WEST);
        this.add(rightControlPanel, BorderLayout.EAST);
    }

    private JPanel createAutoDrawPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // 处理速度调节
        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(new JLabel("处理速度:"), gbc);

        gbc.gridx = 1;
        speedSlider = new JSlider(1, 100, 50);
        speedSlider.setToolTipText("调节自动描线的处理速度");
        panel.add(speedSlider, gbc);

        // 最后处理黑色描边模式
        gbc.gridx = 0;
        gbc.gridy = 1;
        panel.add(new JLabel("黑色描边模式:"), gbc);

        gbc.gridx = 1;
        blackStrokeRadioButton = new JRadioButton("启用最后处理黑色描边", true);
        blackStrokeRadioButton.setToolTipText("在处理完成后添加黑色描边");
        panel.add(blackStrokeRadioButton, gbc);

        // 预览和生成按钮
        gbc.gridx = 0;
        gbc.gridy = 2;
        autoDrawPreviewButton = new JButton("预览描线效果");
        autoDrawPreviewButton.setToolTipText("预览自动描线处理后的效果");
        panel.add(autoDrawPreviewButton, gbc);

        gbc.gridx = 1;
        autoDrawGenerateButton = new JButton("生成描线图像");
        autoDrawGenerateButton.setToolTipText("生成并保存自动描线处理后的图像");
        panel.add(autoDrawGenerateButton, gbc);

        return panel;
    }

    private JPanel createColorChangePanel() {
        JPanel panel = new JPanel(new BorderLayout());

        // 上部分：颜色替换计算方式
        colorCalculationTabbedPane = new JTabbedPane();

        JPanel calculationMethod1Panel = new JPanel();
        calculationMethod1Panel.add(new JLabel("计算方式1：基于颜色相似度"));
        colorCalculationTabbedPane.addTab("计算方式1", calculationMethod1Panel);

        JPanel calculationMethod2Panel = new JPanel();
        calculationMethod2Panel.add(new JLabel("计算方式2：基于区域选择"));
        colorCalculationTabbedPane.addTab("计算方式2", calculationMethod2Panel);

        // 下部分：颜色替换模式
        colorReplacementTabbedPane = new JTabbedPane();

        JPanel replacementMode1Panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0;
        gbc.gridy = 0;
        replacementMode1Panel.add(new JLabel("目标颜色:"), gbc);

        gbc.gridx = 1;
        targetColorChooser = new JColorChooser(Color.BLUE);
        targetColorChooser.setToolTipText("选择要替换的目标颜色");
        replacementMode1Panel.add(targetColorChooser, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        replacementMode1Panel.add(new JLabel("替换颜色:"), gbc);

        gbc.gridx = 1;
        replacementColorChooser = new JColorChooser(Color.RED);
        replacementColorChooser.setToolTipText("选择替换后的颜色");
        replacementMode1Panel.add(replacementColorChooser, gbc);

        colorReplacementTabbedPane.addTab("颜色替换", replacementMode1Panel);

        JPanel replacementMode2Panel = new JPanel();
        replacementMode2Panel.add(new JLabel("模式2：贴图替换"));
        colorReplacementTabbedPane.addTab("贴图替换", replacementMode2Panel);

        // 预览和生成按钮
        JPanel buttonPanel = new JPanel();
        colorChangePreviewButton = new JButton("预览颜色变化");
        colorChangePreviewButton.setToolTipText("预览颜色替换后的效果");
        colorChangeGenerateButton = new JButton("生成变色图像");
        colorChangeGenerateButton.setToolTipText("生成并保存颜色替换后的图像");

        buttonPanel.add(colorChangePreviewButton);
        buttonPanel.add(colorChangeGenerateButton);

        // 组装面板
        panel.add(colorCalculationTabbedPane, BorderLayout.NORTH);
        panel.add(colorReplacementTabbedPane, BorderLayout.CENTER);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createAuxiliaryPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // 补帧率设置
        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(new JLabel("补帧率:"), gbc);

        gbc.gridx = 1;
        fillFrameRateField = new JTextField("1.0");
        fillFrameRateField.setToolTipText("设置补帧率（预期帧数/原本帧数）");
        panel.add(fillFrameRateField, gbc);

        // 像素化调节
        gbc.gridx = 0;
        gbc.gridy = 1;
        panel.add(new JLabel("像素化等级:"), gbc);

        gbc.gridx = 1;
        String[] pixelationLevels = {"无像素化", "低像素化（2x2）", "中像素化（4x4）", "高像素化（8x8）"};
        pixelationLevelComboBox = new JComboBox<>(pixelationLevels);
        pixelationLevelComboBox.setToolTipText("选择像素化等级");
        panel.add(pixelationLevelComboBox, gbc);

        // 移除灰色斑
        gbc.gridx = 0;
        gbc.gridy = 2;
        removeGraySpotsCheckBox = new JCheckBox("移除灰色斑");
        removeGraySpotsCheckBox.setToolTipText("移除图像中的灰色斑点");
        panel.add(removeGraySpotsCheckBox, gbc);

        // 移除水印
        gbc.gridx = 1;
        removeWatermarkCheckBox = new JCheckBox("移除水印");
        removeWatermarkCheckBox.setToolTipText("尝试移除图像中的水印");
        panel.add(removeWatermarkCheckBox, gbc);

        // 黑白模式转换
        gbc.gridx = 0;
        gbc.gridy = 3;
        blackWhiteModeCheckBox = new JCheckBox("黑白模式转换");
        blackWhiteModeCheckBox.setToolTipText("将图像转换为黑白模式");
        panel.add(blackWhiteModeCheckBox, gbc);

        // 加入二维码
        gbc.gridx = 1;
        addQRCodeCheckBox = new JCheckBox("加入二维码");
        addQRCodeCheckBox.setToolTipText("在图像中加入二维码");
        panel.add(addQRCodeCheckBox, gbc);

        // 颜色数量限制
        gbc.gridx = 0;
        gbc.gridy = 4;
        panel.add(new JLabel("颜色数量限制:"), gbc);

        gbc.gridx = 1;
        String[] colorLimits = {"无限制", "限制到一半颜色", "限制到1/3颜色", "限制到1/5颜色"};
        colorLimitComboBox = new JComboBox<>(colorLimits);
        colorLimitComboBox.setToolTipText("选择颜色数量限制级别");
        panel.add(colorLimitComboBox, gbc);

        // 相似色过滤
        gbc.gridx = 0;
        gbc.gridy = 5;
        panel.add(new JLabel("相似色过滤:"), gbc);

        gbc.gridx = 1;
        String[] similarColorFilters = {"无过滤", "剔除相似大于100的颜色", "剔除相似大于50的颜色", "剔除相似大于30的颜色"};
        similarColorFilterComboBox = new JComboBox<>(similarColorFilters);
        similarColorFilterComboBox.setToolTipText("选择相似色过滤级别");
        panel.add(similarColorFilterComboBox, gbc);

        return panel;
    }

    private void addEventListeners() {
        // 底部按钮栏中的按钮
        JPanel bottomButtonPanel = (JPanel) rightControlPanel.getComponent(1);
        JButton loadImageButton = (JButton) bottomButtonPanel.getComponent(0);
        JButton previewButton = (JButton) bottomButtonPanel.getComponent(1);
        JButton generateButton = (JButton) bottomButtonPanel.getComponent(2);
        JButton saveButton = (JButton) bottomButtonPanel.getComponent(3);

        loadImageButton.addActionListener(e -> loadImage());
        previewButton.addActionListener(e -> previewCurrentFunction());
        generateButton.addActionListener(e -> generateCurrentFunction());
        saveButton.addActionListener(e -> saveImage());

        // 自动描线绘图功能按钮
        autoDrawPreviewButton.addActionListener(e -> previewAutoDraw());
        autoDrawGenerateButton.addActionListener(e -> generateAutoDraw());

        // 二次元魔幻变天功能按钮
        colorChangePreviewButton.addActionListener(e -> previewColorChange());
        colorChangeGenerateButton.addActionListener(e -> generateColorChange());
    }

    private void previewCurrentFunction() {
        int selectedTab = mainTabbedPane.getSelectedIndex();
        switch (selectedTab) {
            case 0:
                previewAutoDraw();
                break;
            case 1:
                previewColorChange();
                break;
            case 2:
                JOptionPane.showMessageDialog(this, "辅助功能预览将在后续实现", "功能提示", JOptionPane.INFORMATION_MESSAGE);
                break;
            default:
                JOptionPane.showMessageDialog(this, "未知功能标签页", "错误", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void generateCurrentFunction() {
        int selectedTab = mainTabbedPane.getSelectedIndex();
        switch (selectedTab) {
            case 0:
                generateAutoDraw();
                break;
            case 1:
                generateColorChange();
                break;
            case 2:
                JOptionPane.showMessageDialog(this, "辅助功能生成将在后续实现", "功能提示", JOptionPane.INFORMATION_MESSAGE);
                break;
            default:
                JOptionPane.showMessageDialog(this, "未知功能标签页", "错误", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void saveImage() {
        if (currentImage == null) {
            JOptionPane.showMessageDialog(this, "没有可保存的图像", "提示", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setFileFilter(new FileNameExtensionFilter("PNG图片", "png"));
        int result = fileChooser.showSaveDialog(this);

        if (result == JFileChooser.APPROVE_OPTION) {
            File selectedFile = fileChooser.getSelectedFile();
            if (!selectedFile.getName().toLowerCase().endsWith(".png")) {
                selectedFile = new File(selectedFile.getParent(), selectedFile.getName() + ".png");
            }

            try {
                ImageIO.write(currentImage, "png", selectedFile);
                JOptionPane.showMessageDialog(this, "图像保存成功", "提示", JOptionPane.INFORMATION_MESSAGE);
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "保存图片失败：" + ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void loadImage() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setFileFilter(new FileNameExtensionFilter("图片文件", "jpg", "jpeg", "png", "bmp"));
        int result = fileChooser.showOpenDialog(this);

        if (result == JFileChooser.APPROVE_OPTION) {
            File selectedFile = fileChooser.getSelectedFile();
            try {
                currentImage = ImageIO.read(selectedFile);
                ImageIcon imageIcon = new ImageIcon(currentImage.getScaledInstance(800, 900, Image.SCALE_SMOOTH));
                imagePreviewLabel.setIcon(imageIcon);
                imagePreviewLabel.setText("");
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "读取图片失败：" + ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void previewAutoDraw() {
        if (currentImage == null) {
            JOptionPane.showMessageDialog(this, "请先读取一张图片", "提示", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        // 实现简单的边缘检测作为自动描线预览
        BufferedImage resultImage = applyEdgeDetection(currentImage);
        ImageIcon imageIcon = new ImageIcon(resultImage.getScaledInstance(800, 900, Image.SCALE_SMOOTH));
        imagePreviewLabel.setIcon(imageIcon);
        imagePreviewLabel.setText("");
        currentImage = resultImage; // 更新当前图像以便保存
    }

    private void generateAutoDraw() {
        if (currentImage == null) {
            JOptionPane.showMessageDialog(this, "请先读取一张图片", "提示", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        // 实现自动描线功能（边缘检测 + 黑色描边）
        BufferedImage edgeImage = applyEdgeDetection(currentImage);
        if (blackStrokeRadioButton.isSelected()) {
            edgeImage = applyBlackStroke(edgeImage);
        }

        ImageIcon imageIcon = new ImageIcon(edgeImage.getScaledInstance(800, 900, Image.SCALE_SMOOTH));
        imagePreviewLabel.setIcon(imageIcon);
        imagePreviewLabel.setText("");
        currentImage = edgeImage; // 更新当前图像以便保存
        JOptionPane.showMessageDialog(this, "自动描线生成完成", "功能提示", JOptionPane.INFORMATION_MESSAGE);
    }

    private void previewColorChange() {
        if (currentImage == null) {
            JOptionPane.showMessageDialog(this, "请先读取一张图片", "提示", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        // 实现颜色替换预览功能
        Color targetColor = targetColorChooser.getColor();
        Color replacementColor = replacementColorChooser.getColor();
        BufferedImage resultImage = replaceColor(currentImage, targetColor, replacementColor);

        ImageIcon imageIcon = new ImageIcon(resultImage.getScaledInstance(800, 900, Image.SCALE_SMOOTH));
        imagePreviewLabel.setIcon(imageIcon);
        imagePreviewLabel.setText("");
        currentImage = resultImage; // 更新当前图像以便保存
    }

    private void generateColorChange() {
        if (currentImage == null) {
            JOptionPane.showMessageDialog(this, "请先读取一张图片", "提示", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        // 实现颜色替换生成功能
        Color targetColor = targetColorChooser.getColor();
        Color replacementColor = replacementColorChooser.getColor();
        BufferedImage resultImage = replaceColor(currentImage, targetColor, replacementColor);

        ImageIcon imageIcon = new ImageIcon(resultImage.getScaledInstance(800, 900, Image.SCALE_SMOOTH));
        imagePreviewLabel.setIcon(imageIcon);
        imagePreviewLabel.setText("");
        currentImage = resultImage; // 更新当前图像以便保存
        JOptionPane.showMessageDialog(this, "颜色替换生成完成", "功能提示", JOptionPane.INFORMATION_MESSAGE);
    }

    // 辅助方法：边缘检测算法（Sobel算子）
    private BufferedImage applyEdgeDetection(BufferedImage input) {
        int width = input.getWidth();
        int height = input.getHeight();
        BufferedImage output = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);

        // Sobel算子
        int[][] sobelX = {{-1, 0, 1}, {-2, 0, 2}, {-1, 0, 1}};
        int[][] sobelY = {{-1, -2, -1}, {0, 0, 0}, {1, 2, 1}};

        for (int y = 1; y < height - 1; y++) {
            for (int x = 1; x < width - 1; x++) {
                int sumX = 0;
                int sumY = 0;

                for (int ky = -1; ky <= 1; ky++) {
                    for (int kx = -1; kx <= 1; kx++) {
                        int pixel = input.getRGB(x + kx, y + ky);
                        int gray = (int) (0.299 * ((pixel >> 16) & 0xFF) + 0.587 * ((pixel >> 8) & 0xFF) + 0.114 * (pixel & 0xFF));
                        sumX += gray * sobelX[ky + 1][kx + 1];
                        sumY += gray * sobelY[ky + 1][kx + 1];
                    }
                }

                int edge = (int) Math.sqrt(sumX * sumX + sumY * sumY);
                edge = Math.min(255, Math.max(0, edge));
                int rgb = (edge << 16) | (edge << 8) | edge;
                output.setRGB(x, y, rgb);
            }
        }

        return output;
    }

    // 辅助方法：应用黑色描边
    private BufferedImage applyBlackStroke(BufferedImage input) {
        int width = input.getWidth();
        int height = input.getHeight();
        BufferedImage output = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int pixel = input.getRGB(x, y);
                int gray = (int) (0.299 * ((pixel >> 16) & 0xFF) + 0.587 * ((pixel >> 8) & 0xFF) + 0.114 * (pixel & 0xFF));

                if (gray < 128) {
                    // 边缘部分，加深为黑色
                    int black = (0 << 16) | (0 << 8) | 0;
                    output.setRGB(x, y, black);
                } else {
                    // 非边缘部分，设为白色
                    int white = (255 << 16) | (255 << 8) | 255;
                    output.setRGB(x, y, white);
                }
            }
        }

        return output;
    }

    // 辅助方法：颜色替换
    private BufferedImage replaceColor(BufferedImage input, Color targetColor, Color replacementColor) {
        int width = input.getWidth();
        int height = input.getHeight();
        BufferedImage output = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);

        int targetR = targetColor.getRed();
        int targetG = targetColor.getGreen();
        int targetB = targetColor.getBlue();

        int replaceR = replacementColor.getRed();
        int replaceG = replacementColor.getGreen();
        int replaceB = replacementColor.getBlue();

        // 颜色匹配阈值
        int threshold = 50;

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int pixel = input.getRGB(x, y);
                int r = (pixel >> 16) & 0xFF;
                int g = (pixel >> 8) & 0xFF;
                int b = pixel & 0xFF;

                // 计算颜色距离
                double distance = Math.sqrt(Math.pow(r - targetR, 2) + Math.pow(g - targetG, 2) + Math.pow(b - targetB, 2));

                if (distance < threshold) {
                    // 匹配目标颜色，替换为新颜色
                    int newPixel = (replaceR << 16) | (replaceG << 8) | replaceB;
                    output.setRGB(x, y, newPixel);
                } else {
                    // 不匹配，保持原颜色
                    output.setRGB(x, y, pixel);
                }
            }
        }

        return output;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ImageProcessor());
    }
}
