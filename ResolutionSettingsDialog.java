import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class ResolutionSettingsDialog extends JDialog {
    private JTextField widthField;
    private JTextField heightField;
    private JButton okButton;
    private JButton cancelButton;
    private JButton defaultButton;
    
    private int newWidth;
    private int newHeight;
    private boolean confirmed;
    
    public ResolutionSettingsDialog(Frame owner) {
        super(owner, "分辨率设置", true);
        initComponents();
        pack();
        setLocationRelativeTo(owner);
    }
    
    private void initComponents() {
        // 创建面板
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // 创建分辨率输入面板
        JPanel inputPanel = new JPanel(new GridLayout(2, 2, 10, 10));
        inputPanel.add(new JLabel("宽度:"));
        widthField = new JTextField(10);
        inputPanel.add(widthField);
        inputPanel.add(new JLabel("高度:"));
        heightField = new JTextField(10);
        inputPanel.add(heightField);
        
        // 创建按钮面板
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        okButton = new JButton("确定");
        cancelButton = new JButton("取消");
        defaultButton = new JButton("默认");
        buttonPanel.add(okButton);
        buttonPanel.add(cancelButton);
        buttonPanel.add(defaultButton);
        
        // 添加面板到主面板
        mainPanel.add(inputPanel, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        // 添加主面板到对话框
        add(mainPanel);
        
        // 添加事件监听器
        okButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    newWidth = Integer.parseInt(widthField.getText());
                    newHeight = Integer.parseInt(heightField.getText());
                    if (newWidth > 0 && newHeight > 0) {
                        confirmed = true;
                        dispose();
                    } else {
                        JOptionPane.showMessageDialog(ResolutionSettingsDialog.this, "请输入有效的分辨率值", "错误", JOptionPane.ERROR_MESSAGE);
                    }
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(ResolutionSettingsDialog.this, "请输入有效的数字", "错误", JOptionPane.ERROR_MESSAGE);
                }
            }
        });
        
        cancelButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                confirmed = false;
                dispose();
            }
        });
        
        defaultButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                widthField.setText("1640");
                heightField.setText("1000");
            }
        });
    }
    
    public void setCurrentResolution(int width, int height) {
        widthField.setText(String.valueOf(width));
        heightField.setText(String.valueOf(height));
    }
    
    public int getNewWidth() {
        return newWidth;
    }
    
    public int getNewHeight() {
        return newHeight;
    }
    
    public boolean isConfirmed() {
        return confirmed;
    }
}