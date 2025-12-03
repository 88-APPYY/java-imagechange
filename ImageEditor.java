import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

public class ImageEditor extends JFrame {
    private JTabbedPane mainTabbedPane;
    private JPanel coreFunctionPanel;
    private JTabbedPane upperSubTabbedPane;
    private JTabbedPane lowerSubTabbedPane;
    private JPanel imagePreviewPanel;
    private JPanel functionPanel;
    private JLabel imageLabel;
    private JSlider processingSpeedSlider;
    private JComboBox<String> blackStrokeModeComboBox;
    private JSlider colorReplacementSlider;
    private JSlider frameRateSlider;
    private JSlider pixelizationSlider;
    private JCheckBox removeGraySpotsCheckBox;
    private JCheckBox removeWatermarkCheckBox;
    private JCheckBox blackWhiteModeCheckBox;
    private JCheckBox addQRCodeCheckBox;
    private JSlider colorLimitSlider;
    private JSlider similarColorFilterSlider;
    private JTextField targetR1TextField;
    private JTextField targetG1TextField;
    private JTextField targetB1TextField;
    private JTextField targetR2TextField;
    private JTextField targetG2TextField;
    private JTextField targetB2TextField;
    private JTextField replacementRTextField;
    private JTextField replacementGTextField;
    private JTextField replacementBTextField;
    private JComboBox<String> colorReplacementMethodComboBox;
    private JComboBox<String> replacementModeComboBox;
    private BufferedImage currentImage;
    private List<BufferedImage> processedImages;

    public ImageEditor() {
        setTitle("图像编辑器 - 使用规范：请先读取图片，再进行处理");
        setSize(1640, 1000);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // 初始化变量
        processedImages = new ArrayList<>();

        // 检查屏幕分辨率
        checkScreenResolution();

        // 主面板
        JPanel mainPanel = new JPanel(new BorderLayout());
        add(mainPanel);

        // 左侧图像预览区
        imagePreviewPanel = new JPanel(new BorderLayout());
        imagePreviewPanel.setPreferredSize(new Dimension(800, 800));
        imagePreviewPanel.setBorder(BorderFactory.createTitledBorder("图像预览"));
        imageLabel = new JLabel();
        imageLabel.setHorizontalAlignment(JLabel.CENTER);
        imageLabel.setVerticalAlignment(JLabel.CENTER);
        imagePreviewPanel.add(new JScrollPane(imageLabel), BorderLayout.CENTER);

        // 右侧功能操作区
        functionPanel = new JPanel(new BorderLayout());
        functionPanel.setPreferredSize(new Dimension(800, 800));
        functionPanel.setBorder(BorderFactory.createTitledBorder("功能操作"));

        // 主标签页
        mainTabbedPane = new JTabbedPane();
        coreFunctionPanel = new JPanel(new BorderLayout());
        mainTabbedPane.addTab("核心功能", coreFunctionPanel);

        // 上部分子标签页（颜色替换计算方式）
        upperSubTabbedPane = new JTabbedPane();
        JPanel colorReplacementMethod1Panel = createColorReplacementMethodPanel("计算方式1");
        JPanel colorReplacementMethod2Panel = createColorReplacementMethodPanel("计算方式2");
        upperSubTabbedPane.addTab("颜色替换计算方式1", colorReplacementMethod1Panel);
        upperSubTabbedPane.addTab("颜色替换计算方式2", colorReplacementMethod2Panel);

        // 下部分子标签页（替换模式）
        lowerSubTabbedPane = new JTabbedPane();
        JPanel replacementMode1Panel = createReplacementModePanel("模式1");
        JPanel replacementMode2Panel = createReplacementModePanel("模式2");
        lowerSubTabbedPane.addTab("替换模式1", replacementMode1Panel);
        lowerSubTabbedPane.addTab("替换模式2", replacementMode2Panel);

        // 核心功能面板布局
        coreFunctionPanel.add(upperSubTabbedPane, BorderLayout.NORTH);
        coreFunctionPanel.add(lowerSubTabbedPane, BorderLayout.CENTER);

        // 功能操作区添加主标签页
        functionPanel.add(mainTabbedPane, BorderLayout.CENTER);

        // 底部按钮面板
        JPanel buttonPanel = new JPanel();
        JButton readImageButton = new JButton("读取图片");
        JButton processImageButton = new JButton("处理图片");
        JButton saveImageButton = new JButton("保存图片");
        buttonPanel.add(readImageButton);
        buttonPanel.add(processImageButton);
        buttonPanel.add(saveImageButton);
        functionPanel.add(buttonPanel, BorderLayout.SOUTH);

        // 主面板添加左右两部分
        mainPanel.add(imagePreviewPanel, BorderLayout.WEST);
        mainPanel.add(functionPanel, BorderLayout.EAST);

        // 按钮事件监听
        readImageButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                readImage();
            }
        });

        processImageButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                processImage();
            }
        });

        saveImageButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                saveImage();
            }
        });
    }

    private JPanel createColorReplacementMethodPanel(String methodName) {
        JPanel panel = new JPanel(new GridLayout(0, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // 目标颜色范围1
        panel.add(new JLabel("目标颜色范围1 - R:"));
        targetR1TextField = new JTextField("0");
        panel.add(targetR1TextField);
        panel.add(new JLabel("目标颜色范围1 - G:"));
        targetG1TextField = new JTextField("0");
        panel.add(targetG1TextField);
        panel.add(new JLabel("目标颜色范围1 - B:"));
        targetB1TextField = new JTextField("0");
        panel.add(targetB1TextField);

        // 目标颜色范围2
        panel.add(new JLabel("目标颜色范围2 - R:"));
        targetR2TextField = new JTextField("255");
        panel.add(targetR2TextField);
        panel.add(new JLabel("目标颜色范围2 - G:"));
        targetG2TextField = new JTextField("255");
        panel.add(targetG2TextField);
        panel.add(new JLabel("目标颜色范围2 - B:"));
        targetB2TextField = new JTextField("255");
        panel.add(targetB2TextField);

        // 替换颜色
        panel.add(new JLabel("替换颜色 - R:"));
        replacementRTextField = new JTextField("255");
        panel.add(replacementRTextField);
        panel.add(new JLabel("替换颜色 - G:"));
        replacementGTextField = new JTextField("0");
        panel.add(replacementGTextField);
        panel.add(new JLabel("替换颜色 - B:"));
        replacementBTextField = new JTextField("0");
        panel.add(replacementBTextField);

        // 颜色替换方法
        String[] methods = {"方法1: RGB直接替换", "方法2: HSV颜色空间替换"};
        colorReplacementMethodComboBox = new JComboBox<>(methods);
        colorReplacementMethodComboBox.setToolTipText("选择颜色替换计算方式");
        panel.add(new JLabel("颜色替换方法:"));
        panel.add(colorReplacementMethodComboBox);

        // 颜色替换强度
        colorReplacementSlider = new JSlider(0, 100, 50);
        colorReplacementSlider.setToolTipText("调节颜色替换强度");
        panel.add(new JLabel("颜色替换强度:"));
        panel.add(colorReplacementSlider);

        return panel;
    }

    private JPanel createReplacementModePanel(String modeName) {
        JPanel panel = new JPanel(new GridLayout(0, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // 处理速度调节滑块
        processingSpeedSlider = new JSlider(1, 10, 5);
        processingSpeedSlider.setToolTipText("调节处理速度，数值越大速度越快");
        panel.add(new JLabel("处理速度:"));
        panel.add(processingSpeedSlider);

        // 黑色描边模式选择
        String[] strokeModes = {"无描边", "细描边", "中描边", "粗描边"};
        blackStrokeModeComboBox = new JComboBox<>(strokeModes);
        blackStrokeModeComboBox.setToolTipText("选择黑色描边模式");
        panel.add(new JLabel("黑色描边模式:"));
        panel.add(blackStrokeModeComboBox);

        // 补帧率设置
        frameRateSlider = new JSlider(1, 60, 30);
        frameRateSlider.setToolTipText("设置补帧率，数值越大画面越流畅");
        panel.add(new JLabel("补帧率:"));
        panel.add(frameRateSlider);

        // 像素化调节
        pixelizationSlider = new JSlider(1, 10, 1);
        pixelizationSlider.setToolTipText("调节像素化等级，数值越大像素化越明显");
        panel.add(new JLabel("像素化等级:"));
        panel.add(pixelizationSlider);

        // 移除灰色斑
        removeGraySpotsCheckBox = new JCheckBox("移除灰色斑");
        removeGraySpotsCheckBox.setToolTipText("移除图片中的灰色斑点");
        panel.add(removeGraySpotsCheckBox);

        // 移除水印
        removeWatermarkCheckBox = new JCheckBox("移除水印");
        removeWatermarkCheckBox.setToolTipText("尝试移除图片中的水印");
        panel.add(removeWatermarkCheckBox);

        // 黑白模式转换
        blackWhiteModeCheckBox = new JCheckBox("黑白模式");
        blackWhiteModeCheckBox.setToolTipText("将图片转换为黑白模式");
        panel.add(blackWhiteModeCheckBox);

        // 加入二维码
        addQRCodeCheckBox = new JCheckBox("加入二维码");
        addQRCodeCheckBox.setToolTipText("在图片中加入二维码");
        panel.add(addQRCodeCheckBox);

        // 颜色数量限制
        colorLimitSlider = new JSlider(2, 256, 256);
        colorLimitSlider.setToolTipText("限制图片中的颜色数量");
        panel.add(new JLabel("颜色数量限制:"));
        panel.add(colorLimitSlider);

        // 相似色过滤
        similarColorFilterSlider = new JSlider(0, 100, 0);
        similarColorFilterSlider.setToolTipText("过滤相似颜色，数值越大过滤越严格");
        panel.add(new JLabel("相似色过滤:"));
        panel.add(similarColorFilterSlider);

        // 替换模式
        String[] modes = {"模式1: 完全替换", "模式2: 混合替换"};
        replacementModeComboBox = new JComboBox<>(modes);
        replacementModeComboBox.setToolTipText("选择颜色替换模式");
        panel.add(new JLabel("替换模式:"));
        panel.add(replacementModeComboBox);

        return panel;
    }

    private void readImage() {
        JFileChooser fileChooser = new JFileChooser();
        int result = fileChooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            File selectedFile = fileChooser.getSelectedFile();
            try {
                currentImage = ImageIO.read(selectedFile);
                ImageIcon icon = new ImageIcon(currentImage);
                imageLabel.setIcon(icon);
                imageLabel.setText("");
                processedImages.clear();
            } catch (IOException e) {
                JOptionPane.showMessageDialog(this, "读取图片失败: " + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void processImage() {
        if (currentImage == null) {
            JOptionPane.showMessageDialog(this, "请先读取图片", "提示", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        // 创建输出目录
        File outputDir = new File("output");
        if (!outputDir.exists()) {
            outputDir.mkdir();
        }

        // 处理图片
        int speed = processingSpeedSlider.getValue();
        String strokeMode = (String) blackStrokeModeComboBox.getSelectedItem();
        int frameRate = frameRateSlider.getValue();
        int pixelization = pixelizationSlider.getValue();
        boolean removeGraySpots = removeGraySpotsCheckBox.isSelected();
        boolean removeWatermark = removeWatermarkCheckBox.isSelected();
        boolean blackWhiteMode = blackWhiteModeCheckBox.isSelected();
        boolean addQRCode = addQRCodeCheckBox.isSelected();
        int colorLimit = colorLimitSlider.getValue();
        int similarColorFilter = similarColorFilterSlider.getValue();

        // 获取颜色替换参数
        int targetR1 = Integer.parseInt(targetR1TextField.getText());
        int targetG1 = Integer.parseInt(targetG1TextField.getText());
        int targetB1 = Integer.parseInt(targetB1TextField.getText());
        int targetR2 = Integer.parseInt(targetR2TextField.getText());
        int targetG2 = Integer.parseInt(targetG2TextField.getText());
        int targetB2 = Integer.parseInt(targetB2TextField.getText());
        int replacementR = Integer.parseInt(replacementRTextField.getText());
        int replacementG = Integer.parseInt(replacementGTextField.getText());
        int replacementB = Integer.parseInt(replacementBTextField.getText());
        String colorReplacementMethod = (String) colorReplacementMethodComboBox.getSelectedItem();
        String replacementMode = (String) replacementModeComboBox.getSelectedItem();
        int colorReplacementStrength = colorReplacementSlider.getValue();

        // 应用处理效果
        BufferedImage processedImage = applyImageProcessing(currentImage, speed, strokeMode, frameRate, pixelization, removeGraySpots, removeWatermark, blackWhiteMode, addQRCode, colorLimit, similarColorFilter, targetR1, targetG1, targetB1, targetR2, targetG2, targetB2, replacementR, replacementG, replacementB, colorReplacementMethod, replacementMode, colorReplacementStrength);
        processedImages.add(processedImage);

        // 显示处理后的图片
        ImageIcon icon = new ImageIcon(processedImage);
        imageLabel.setIcon(icon);
        imageLabel.setText("");

        JOptionPane.showMessageDialog(this, "图片处理完成", "提示", JOptionPane.INFORMATION_MESSAGE);
    }

    private BufferedImage applyImageProcessing(BufferedImage image, int speed, String strokeMode, int frameRate, int pixelization, boolean removeGraySpots, boolean removeWatermark, boolean blackWhiteMode, boolean addQRCode, int colorLimit, int similarColorFilter, int targetR1, int targetG1, int targetB1, int targetR2, int targetG2, int targetB2, int replacementR, int replacementG, int replacementB, String colorReplacementMethod, String replacementMode, int colorReplacementStrength) {
        // 创建处理后的图片副本
        BufferedImage processedImage = new BufferedImage(image.getWidth(), image.getHeight(), image.getType());
        Graphics2D g2d = processedImage.createGraphics();
        g2d.drawImage(image, 0, 0, null);
        g2d.dispose();

        // 应用黑白模式
        if (blackWhiteMode) {
            processedImage = convertToBlackWhite(processedImage);
        }

        // 应用像素化
        if (pixelization > 1) {
            processedImage = applyPixelization(processedImage, pixelization);
        }

        // 应用颜色数量限制
        if (colorLimit < 256) {
            processedImage = limitColorCount(processedImage, colorLimit);
        }

        // 应用相似色过滤
        if (similarColorFilter > 0) {
            processedImage = filterSimilarColors(processedImage, similarColorFilter);
        }

        // 应用黑色描边
        if (!strokeMode.equals("无描边")) {
            int strokeWidth = 1;
            if (strokeMode.equals("中描边")) strokeWidth = 2;
            if (strokeMode.equals("粗描边")) strokeWidth = 3;
            processedImage = applyBlackStroke(processedImage, strokeWidth);
        }

        // 应用二维码
        if (addQRCode) {
            processedImage = addQRCode(processedImage);
        }

        // 应用颜色替换
        processedImage = applyColorReplacement(processedImage, targetR1, targetG1, targetB1, targetR2, targetG2, targetB2, replacementR, replacementG, replacementB, colorReplacementMethod, replacementMode, colorReplacementStrength);

        return processedImage;
    }

    private BufferedImage applyColorReplacement(BufferedImage image, int targetR1, int targetG1, int targetB1, int targetR2, int targetG2, int targetB2, int replacementR, int replacementG, int replacementB, String method, String mode, int strength) {
        BufferedImage replacedImage = new BufferedImage(image.getWidth(), image.getHeight(), image.getType());
        
        for (int y = 0; y < image.getHeight(); y++) {
            for (int x = 0; x < image.getWidth(); x++) {
                Color currentColor = new Color(image.getRGB(x, y));
                int r = currentColor.getRed();
                int g = currentColor.getGreen();
                int b = currentColor.getBlue();
                
                // 检查是否在目标颜色范围内
                boolean inRange = (r >= targetR1 && r <= targetR2 &&
                                 g >= targetG1 && g <= targetG2 &&
                                 b >= targetB1 && b <= targetB2);
                
                if (inRange) {
                    // 应用颜色替换
                    if (method.equals("方法1: RGB直接替换")) {
                        // RGB直接替换
                        if (mode.equals("模式1: 完全替换")) {
                            r = replacementR;
                            g = replacementG;
                            b = replacementB;
                        } else {
                            // 混合替换
                            r = (r * (100 - strength) + replacementR * strength) / 100;
                            g = (g * (100 - strength) + replacementG * strength) / 100;
                            b = (b * (100 - strength) + replacementB * strength) / 100;
                        }
                    } else {
                        // HSV颜色空间替换
                        float[] hsv = Color.RGBtoHSB(r, g, b, null);
                        float[] replacementHsv = Color.RGBtoHSB(replacementR, replacementG, replacementB, null);
                        
                        if (mode.equals("模式1: 完全替换")) {
                            hsv[0] = replacementHsv[0]; // 替换色相
                            hsv[1] = replacementHsv[1]; // 替换饱和度
                            hsv[2] = replacementHsv[2]; // 替换明度
                        } else {
                            // 混合替换
                            hsv[0] = (hsv[0] * (100 - strength) + replacementHsv[0] * strength) / 100;
                            hsv[1] = (hsv[1] * (100 - strength) + replacementHsv[1] * strength) / 100;
                            hsv[2] = (hsv[2] * (100 - strength) + replacementHsv[2] * strength) / 100;
                        }
                        
                        int rgb = Color.HSBtoRGB(hsv[0], hsv[1], hsv[2]);
                        r = (rgb >> 16) & 0xFF;
                        g = (rgb >> 8) & 0xFF;
                        b = rgb & 0xFF;
                    }
                }
                
                replacedImage.setRGB(x, y, new Color(r, g, b).getRGB());
            }
        }
        
        return replacedImage;
    }

    private BufferedImage convertToBlackWhite(BufferedImage image) {
        BufferedImage bwImage = new BufferedImage(image.getWidth(), image.getHeight(), BufferedImage.TYPE_BYTE_BINARY);
        Graphics2D g2d = bwImage.createGraphics();
        g2d.drawImage(image, 0, 0, null);
        g2d.dispose();
        return bwImage;
    }

    private BufferedImage applyPixelization(BufferedImage image, int pixelSize) {
        BufferedImage pixelizedImage = new BufferedImage(image.getWidth(), image.getHeight(), image.getType());
        for (int y = 0; y < image.getHeight(); y += pixelSize) {
            for (int x = 0; x < image.getWidth(); x += pixelSize) {
                int rgb = image.getRGB(x, y);
                for (int dy = 0; dy < pixelSize && y + dy < image.getHeight(); dy++) {
                    for (int dx = 0; dx < pixelSize && x + dx < image.getWidth(); dx++) {
                        pixelizedImage.setRGB(x + dx, y + dy, rgb);
                    }
                }
            }
        }
        return pixelizedImage;
    }

    private BufferedImage limitColorCount(BufferedImage image, int colorCount) {
        // 简单的颜色量化实现
        BufferedImage quantizedImage = new BufferedImage(image.getWidth(), image.getHeight(), image.getType());
        int colorStep = 256 / colorCount;
        for (int y = 0; y < image.getHeight(); y++) {
            for (int x = 0; x < image.getWidth(); x++) {
                Color color = new Color(image.getRGB(x, y));
                int r = (color.getRed() / colorStep) * colorStep;
                int g = (color.getGreen() / colorStep) * colorStep;
                int b = (color.getBlue() / colorStep) * colorStep;
                quantizedImage.setRGB(x, y, new Color(r, g, b).getRGB());
            }
        }
        return quantizedImage;
    }

    private BufferedImage filterSimilarColors(BufferedImage image, int threshold) {
        // 简单的相似色过滤实现
        BufferedImage filteredImage = new BufferedImage(image.getWidth(), image.getHeight(), image.getType());
        for (int y = 0; y < image.getHeight(); y++) {
            for (int x = 0; x < image.getWidth(); x++) {
                Color color = new Color(image.getRGB(x, y));
                int r = color.getRed();
                int g = color.getGreen();
                int b = color.getBlue();
                
                // 将颜色量化到阈值范围内
                r = (r / threshold) * threshold;
                g = (g / threshold) * threshold;
                b = (b / threshold) * threshold;
                
                filteredImage.setRGB(x, y, new Color(r, g, b).getRGB());
            }
        }
        return filteredImage;
    }

    private BufferedImage applyBlackStroke(BufferedImage image, int strokeWidth) {
        // 简单的黑色描边实现
        BufferedImage strokedImage = new BufferedImage(image.getWidth(), image.getHeight(), image.getType());
        Graphics2D g2d = strokedImage.createGraphics();
        g2d.setColor(Color.BLACK);
        g2d.setStroke(new BasicStroke(strokeWidth));
        
        // 绘制边缘
        for (int y = 0; y < image.getHeight(); y++) {
            for (int x = 0; x < image.getWidth(); x++) {
                if (x == 0 || x == image.getWidth() - 1 || y == 0 || y == image.getHeight() - 1) {
                    g2d.drawLine(x, y, x, y);
                } else {
                    Color current = new Color(image.getRGB(x, y));
                    Color left = new Color(image.getRGB(x - 1, y));
                    Color right = new Color(image.getRGB(x + 1, y));
                    Color top = new Color(image.getRGB(x, y - 1));
                    Color bottom = new Color(image.getRGB(x, y + 1));
                    
                    // 如果周围颜色差异较大，则绘制描边
                    if (Math.abs(current.getRed() - left.getRed()) > 50 ||
                        Math.abs(current.getGreen() - left.getGreen()) > 50 ||
                        Math.abs(current.getBlue() - left.getBlue()) > 50 ||
                        Math.abs(current.getRed() - right.getRed()) > 50 ||
                        Math.abs(current.getGreen() - right.getGreen()) > 50 ||
                        Math.abs(current.getBlue() - right.getBlue()) > 50 ||
                        Math.abs(current.getRed() - top.getRed()) > 50 ||
                        Math.abs(current.getGreen() - top.getGreen()) > 50 ||
                        Math.abs(current.getBlue() - top.getBlue()) > 50 ||
                        Math.abs(current.getRed() - bottom.getRed()) > 50 ||
                        Math.abs(current.getGreen() - bottom.getGreen()) > 50 ||
                        Math.abs(current.getBlue() - bottom.getBlue()) > 50) {
                        g2d.drawLine(x, y, x, y);
                    } else {
                        strokedImage.setRGB(x, y, current.getRGB());
                    }
                }
            }
        }
        
        g2d.dispose();
        return strokedImage;
    }

    private BufferedImage addQRCode(BufferedImage image) {
        // 简单的二维码实现（占位符）
        BufferedImage qrImage = new BufferedImage(image.getWidth(), image.getHeight(), image.getType());
        Graphics2D g2d = qrImage.createGraphics();
        g2d.drawImage(image, 0, 0, null);
        
        // 在右下角绘制一个简单的二维码占位符
        int qrSize = 100;
        int x = image.getWidth() - qrSize - 10;
        int y = image.getHeight() - qrSize - 10;
        
        g2d.setColor(Color.WHITE);
        g2d.fillRect(x, y, qrSize, qrSize);
        g2d.setColor(Color.BLACK);
        g2d.drawRect(x, y, qrSize, qrSize);
        
        // 绘制二维码的三个定位图案
        drawQRPositionPattern(g2d, x + 5, y + 5);
        drawQRPositionPattern(g2d, x + qrSize - 25, y + 5);
        drawQRPositionPattern(g2d, x + 5, y + qrSize - 25);
        
        g2d.dispose();
        return qrImage;
    }

    private void drawQRPositionPattern(Graphics2D g2d, int x, int y) {
        // 绘制二维码定位图案
        g2d.setColor(Color.BLACK);
        g2d.fillRect(x, y, 20, 20);
        g2d.setColor(Color.WHITE);
        g2d.fillRect(x + 3, y + 3, 14, 14);
        g2d.setColor(Color.BLACK);
        g2d.fillRect(x + 6, y + 6, 8, 8);
    }

    private void saveImage() {
        if (currentImage == null) {
            JOptionPane.showMessageDialog(this, "没有可保存的图片", "提示", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        JFileChooser fileChooser = new JFileChooser();
        int result = fileChooser.showSaveDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            File selectedFile = fileChooser.getSelectedFile();
            try {
                BufferedImage imageToSave = processedImages.isEmpty() ? currentImage : processedImages.get(processedImages.size() - 1);
                ImageIO.write(imageToSave, "JPEG", selectedFile);
                JOptionPane.showMessageDialog(this, "图片保存成功", "提示", JOptionPane.INFORMATION_MESSAGE);
            } catch (IOException e) {
                JOptionPane.showMessageDialog(this, "保存图片失败: " + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void checkScreenResolution() {
        Toolkit toolkit = Toolkit.getDefaultToolkit();
        Dimension screenSize = toolkit.getScreenSize();
        int screenWidth = screenSize.width;
        int screenHeight = screenSize.height;

        if (screenWidth < 1640 || screenHeight < 1000) {
            JOptionPane.showMessageDialog(this, "您的屏幕分辨率可能较低，界面可能会出现溢出。建议使用1640×1000或更高的分辨率。", "分辨率提示", JOptionPane.WARNING_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                new ImageEditor().setVisible(true);
            }
        });
    }
}