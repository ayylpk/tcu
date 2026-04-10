import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

public class start extends JFrame implements ActionListener {

    private JButton create;
    private JButton open;
    private JButton delete;
    private JButton confirmBtn;
    private JTextField num1;
    private JTextField num2;
    private JLabel prompt0;
    private JLabel prompt1;
    private JLabel prompt2;
    private JLabel prompt3;
    // 修正路径分隔符，防止出错
    private static final String path = "F:\\code\\diary";
    private static final String CONFIG_FILE = "txt/config.properties";
    private Properties config = new Properties();

    public Map<String, file> Files = new HashMap<>();

    public int MOD; // 0: 创建, 1: 打开, 2: 删除

    private DefaultListModel<String> listModel;
    private JList<String> fileList;

    public start() {
        loadConfig();
        initJFrame();
        initcomponent();
        this.setVisible(true);
    }

    private void initJFrame() {
        this.setSize(900, 600);
        this.setTitle("文档加密软件");
        this.setLocationRelativeTo(null);
        this.setLayout(null);
        this.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
    }

    public void initcomponent() {
        JLabel titleLabel = new JLabel("文档加密软件", JLabel.CENTER);
        titleLabel.setFont(new Font("仿宋", Font.BOLD, 28));
        titleLabel.setBounds(40, 50, 300, 40);
        this.add(titleLabel);

        create = new JButton("创建");
        create.setBounds(500, 75, 85, 45);
        create.addActionListener(this);

        open = new JButton("打开");
        open.setBounds(620, 75, 85, 45);
        open.addActionListener(this);

        delete = new JButton("删除");
        delete.setBounds(740, 75, 85, 45);
        delete.addActionListener(this);

        confirmBtn = new JButton("确定");
        confirmBtn.setBounds(630, 400, 90, 40);
        confirmBtn.addActionListener(this);

        // 文件名输入框
        num2 = new JTextField();
        num2.setBounds(530, 250, 300, 50);
        num2.setFont(new Font("宋体", Font.PLAIN, 20));
        this.add(num2);

        // 密码输入框
        num1 = new JTextField();
        num1.setBounds(530, 330, 300, 50);
        num1.setFont(new Font("宋体", Font.PLAIN, 20));
        this.add(num1);

        // 提示标签初始化
        prompt0 = new JLabel("请在第一行输入文件名，第二行输入密钥");
        prompt0.setBounds(530, 220, 400, 30);

        prompt1 = new JLabel("请在第二行输入密钥");
        prompt1.setBounds(530, 300, 200, 30); // 调整位置避免重叠

        prompt2 = new JLabel("请选择要删除的文件,并输入密钥");
        prompt2.setBounds(530, 220, 400, 30);

        prompt3 = new JLabel("请在第一行输入旧密钥，第二行输入新的密钥");
        prompt3.setBounds(530, 220, 400, 30);

        // 初始全部隐藏
        prompt0.setVisible(false);
        prompt1.setVisible(false);
        prompt2.setVisible(false);
        prompt3.setVisible(false);

        this.add(prompt0);
        this.add(prompt1);
        this.add(prompt2);
        this.add(prompt3);

        this.add(confirmBtn);
        this.add(open);
        this.add(create);
        this.add(delete);

        listModel = new DefaultListModel<>();
        fileList = new JList<>(listModel);
        fileList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        fileList.setFont(new Font("微软雅黑", Font.PLAIN, 14));

        JScrollPane scrollPane = new JScrollPane(fileList);
        scrollPane.setBounds(50, 200, 400, 350);
        scrollPane.setBorder(BorderFactory.createTitledBorder("选择文件（点击后点“确定”）"));
        this.add(scrollPane);

        loadFilesFromDirectory();
    }

    private void loadFilesFromDirectory() {
        listModel.clear();
        File dir = new File(path);
        if (dir.exists() && dir.isDirectory()) {
            File[] files = dir.listFiles(File::isFile);
            if (files != null) {
                for (File file : files) {
                    String name = file.getName();
                    if (!name.equals("config.properties") && !name.startsWith(".temp_")) {
                        listModel.addElement(name);
                    }
                }
            }
        }
    }

    private void loadConfig() {
        try (FileInputStream fis = new FileInputStream(CONFIG_FILE)) {
            config.load(fis);
        } catch (IOException e) {
        }
    }

    private void saveConfig() {
        try (FileOutputStream fos = new FileOutputStream(CONFIG_FILE)) {
            config.store(fos, null);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void updateButtonColors(int mode) {
        Color defaultColor = UIManager.getColor("Button.background");
        Color redColor = Color.GREEN;
        
        create.setBackground(mode == 0 ? redColor : defaultColor);
        open.setBackground(mode == 1 ? redColor : defaultColor);
        delete.setBackground(mode == 2 ? redColor : defaultColor);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Object obj = e.getSource();

        if (obj == open) {
            MOD = 1;
            prompt0.setVisible(false);
            prompt1.setVisible(true);
            prompt2.setVisible(false);
            prompt3.setVisible(false);
            updateButtonColors(1);
        }

        if (obj == create) {
            MOD = 0;
            prompt0.setVisible(true);
            prompt1.setVisible(false);
            prompt2.setVisible(false);
            prompt3.setVisible(false);
            updateButtonColors(0);
        }

        if (obj == delete) {
            MOD = 2;
            prompt0.setVisible(false);
            prompt1.setVisible(false);
            prompt2.setVisible(true);
            prompt3.setVisible(false);
            updateButtonColors(2);
        }

        if (obj == confirmBtn) {
            if (MOD == 1) {
                String K = num1.getText();
                String selectedFileName = fileList.getSelectedValue();
                if (selectedFileName == null) return;

                File targetFile = new File(path + "\\" + selectedFileName);

                if (!targetFile.exists()) {
                    JOptionPane.showMessageDialog(this, "文件不存在！");
                    return;
                }

                SwingWorker<Void, Void> worker = new SwingWorker<>() {
                    @Override
                    protected Void doInBackground() throws Exception {
                        String storedKey = config.getProperty(selectedFileName);
                        if (storedKey != null && K.equals(storedKey)) {
                            Desktop.getDesktop().open(targetFile);
                        } else {
                            throw new Exception("密码错误！");
                        }
                        return null;
                    }

                    @Override
                    protected void done() {
                        try {
                            get();
                        } catch (Exception ex) {
                            JOptionPane.showMessageDialog(start.this, "操作失败：" + ex.getMessage());
                        }
                    }
                };
                worker.execute();

            } else if (MOD == 0) {
                // 创建逻辑
                String fileName = num2.getText().trim();
                String key = num1.getText().trim();

                if (fileName.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "文件名不能为空！");
                    return;
                }

                if (!fileName.endsWith(".txt")) {
                    fileName += ".txt";
                }

                File newFile = new File(path + "\\" + fileName);
                try {
                    if (newFile.createNewFile()) {
                        try (java.io.FileWriter fw = new java.io.FileWriter(newFile)) {
                            fw.write("");
                        }
                        
                        file fileObj = new file(fileName, newFile, key);
                        Files.put(fileName, fileObj);
                        config.setProperty(fileName, key);
                        saveConfig();
                        loadFilesFromDirectory();
                        JOptionPane.showMessageDialog(this, "文件创建成功！");
                        num2.setText("");
                        num1.setText("");
                    } else {
                        JOptionPane.showMessageDialog(this, "文件已存在！");
                    }
                } catch (IOException ex) {
                    JOptionPane.showMessageDialog(this, "创建失败：" + ex.getMessage());
                    ex.printStackTrace();
                }

            } else if (MOD == 2) {
                String selectedFileName = fileList.getSelectedValue();
                if (selectedFileName == null) return;

                int result = JOptionPane.showConfirmDialog(this, "确定要删除 " + selectedFileName + " 吗？");
                if (result == JOptionPane.YES_OPTION) {
                    File f = new File(path + "\\" + selectedFileName);
                    if (f.delete()) {
                        Files.remove(selectedFileName);
                        config.remove(selectedFileName);
                        saveConfig();
                        loadFilesFromDirectory();
                        JOptionPane.showMessageDialog(this, "删除成功");
                    }
                }
            }
        }
    }
}