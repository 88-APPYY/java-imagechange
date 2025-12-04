import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * 分辨率设置对话框，允许用户手动调整窗口分辨率
 */
public class ResolutionSettingDialog extends JDialog {
    private ConfigManager configManager;
    private JTextField widthField;
    private JTextField heightField;
    private JFrame parentFrame;
    
    public ResolutionSettingDialog(JFrame parent) {
        super(parent, "分辨率设置", true);
        this.parentFrame = parent;
        configManager = ConfigManager.getInstance();
        
        initComponents();
        pack();
        setLocationRelativeTo(parent);
    }
    
    private void initComponents() {
        setLayout(new BorderLayout(10, 10));
        setResizable(false);
        
        // 创建主面板
        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        
        // 窗口宽度标签和文本框
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.EAST;
        mainPanel.add(new JLabel("窗口宽度:"), gbc);
        
        widthField = new JTextField(10);
        widthField.setText(String.valueOf(configManager.getWindowWidth()));
        gbc.gridx = 1;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.WEST;
        mainPanel.add(widthField, gbc);
        
        // 窗口高度标签和文本框
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.anchor = GridBagConstraints.EAST;
        mainPanel.add(new JLabel("窗口高度:"), gbc);
        
        heightField = new JTextField(10);
        heightField.setText(String.valueOf(configManager.getWindowHeight()));
        gbc.gridx = 1;
        gbc.gridy = 1;
        gbc.anchor = GridBagConstraints.WEST;
        mainPanel.add(heightField, gbc);
        
        // 常用分辨率选项
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        JPanel presetPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        presetPanel.setBorder(BorderFactory.createTitledBorder("常用分辨率"));
        
        addPresetButton(presetPanel, "800x600");
        addPresetButton(presetPanel, "1024x768");
        addPresetButton(presetPanel, "1280x720");
        addPresetButton(presetPanel, "1280x1024");
        addPresetButton(presetPanel, "1640x1000");
        addPresetButton(presetPanel, "1920x1080");
        
        mainPanel.add(presetPanel, gbc);
        
        // 创建按钮面板
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        
        JButton okButton = new JButton("确定");
        okButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (applySettings()) {
                    dispose();
                }
            }
        });
        
        JButton cancelButton = new JButton("取消");
        cancelButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
            }
        });
        
        JButton resetButton = new JButton("重置默认值");
        resetButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                resetToDefaults();
            }
        });
        
        buttonPanel.add(okButton);
        buttonPanel.add(cancelButton);
        buttonPanel.add(resetButton);
        
        // 添加面板到对话框
        add(mainPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }
    
    /**
     * 添加常用分辨率预设按钮
     */
    private void addPresetButton(JPanel panel, final String resolution) {
        JButton button = new JButton(resolution);
        button.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String[] parts = resolution.split("x");
                if (parts.length == 2) {
                    widthField.setText(parts[0]);
                    heightField.setText(parts[1]);
                }
            }
        });
        panel.add(button);
    }
    
    /**
     * 应用用户设置的分辨率
     */
    private boolean applySettings() {
        try {
            int width = Integer.parseInt(widthField.getText());
            int height = Integer.parseInt(heightField.getText());
            
            // 验证分辨率是否合理
            if (width < 800 || width > 4096) {
                JOptionPane.showMessageDialog(this, "窗口宽度应在800-4096像素之间", 
                                                "输入错误", JOptionPane.ERROR_MESSAGE);
                return false;
            }
            
            if (height < 600 || height > 2160) {
                JOptionPane.showMessageDialog(this, "窗口高度应在600-2160像素之间", 
                                                "输入错误", JOptionPane.ERROR_MESSAGE);
                return false;
            }
            
            // 更新配置
            configManager.setWindowWidth(width);
            configManager.setWindowHeight(height);
            configManager.saveConfig();
            
            // 即时应用新的分辨率
            parentFrame.setSize(width, height);
            
            JOptionPane.showMessageDialog(this, "分辨率设置已保存并应用", 
                                            "设置成功", JOptionPane.INFORMATION_MESSAGE);
            
            return true;
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "请输入有效的数字", 
                                            "输入错误", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }
    
    /**
     * 重置为默认分辨率设置
     */
    private void resetToDefaults() {
        configManager.resetToDefaults();
        
        widthField.setText(String.valueOf(configManager.getWindowWidth()));
        heightField.setText(String.valueOf(configManager.getWindowHeight()));
        
        JOptionPane.showMessageDialog(this, "已重置为默认分辨率设置", 
                                        "重置成功", JOptionPane.INFORMATION_MESSAGE);
    }
}
