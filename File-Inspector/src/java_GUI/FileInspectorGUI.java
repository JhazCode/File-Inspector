package java_GUI;

import javax.swing.*;
import java.awt.*;
import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.Transferable;
import java.awt.datatransfer.UnsupportedFlavorException;
import java.io.File;
import java.io.IOException;
import java.util.List;

public class FileInspectorGUI {
    public static JFrame frame1;	
    private static JTextField textArea;
    private static JPanel textPanel;
    private static JButton browseButton;
    private static JButton scanButton;
    private static JButton folderButton;
    private static JButton inspectButton;
    private static FolderScanner folderScanner;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {	
            initializeGUI();
            setupComponents();
            setupActions();
            FileInspectorGUI.showGUI(true);	// display main frame
        });

        folderScanner = new FolderScanner(); // initialize FolderScanner
    }

    private static void initializeGUI() {
        frame1 = new JFrame("File Inspector");
        frame1.setSize(600, 280);
        frame1.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame1.setResizable(false);
        frame1.setIconImage(new ImageIcon("FinalResize.png").getImage());
        frame1.setLocationRelativeTo(null); // center
    }

    private static void setupComponents() {
    	
    	ImageIcon imageTitle = new ImageIcon("Logo.png");
    	
        Font font = new Font("Verdana", Font.BOLD, 13);
        Font ftitle = new Font("Verdana", Font.BOLD, 20);

        JLabel label = new JLabel("Choose a file to inspect:");
        label.setBounds(230, 5, 180, 30);
        label.setFont(font);
        label.setForeground(Color.black);
        
        JLabel bg = new JLabel();
        bg.setBounds(0, 0, 220, 280);
        bg.setBackground(Color.DARK_GRAY);
        bg.setOpaque(true);
        
        JLabel logo = new JLabel();        
        logo.setIcon(imageTitle);
        logo.setBounds(60, 20, 100, 109);       
        
        JLabel title = new JLabel("FILE INSPECTOR");        
        title.setFont(ftitle);
        title.setForeground(Color.WHITE);
        title.setBounds(20, 140, 200, 30);
        
        JLabel subtitle = new JLabel("Ver 1.0");        
        subtitle.setFont(font);
        subtitle.setForeground(Color.LIGHT_GRAY);
        subtitle.setBounds(20, 170, 180, 30);
		
        textArea = new JTextField();
        textArea.setFont(new Font("Arial", Font.BOLD | Font.ITALIC, 12));
        textArea.setText("Drag and drop files here");
        textArea.setForeground(Color.LIGHT_GRAY);
        textArea.setBackground(Color.DARK_GRAY);
        textArea.setEditable(false);
        textArea.setFocusable(false); // remove cursor blink
        textArea.setHorizontalAlignment(JTextField.CENTER); // center text
        textArea.setBorder(BorderFactory.createEmptyBorder());
        textArea.setTransferHandler(new FileTransferHandler());
        
        textPanel = new JPanel(new BorderLayout());
        textPanel.add(textArea, BorderLayout.CENTER); // add JTextField to JPanel
        

        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setBounds(230, 30, 340, 100);

        browseButton = new JButton("Browse File");
        browseButton.setBounds(260, 140, 130, 35);
        browseButton.setFont(font);
        browseButton.setBackground(Color.DARK_GRAY);
        browseButton.setForeground(Color.white);
        browseButton.setFocusable(false);

        folderButton = new JButton("Select Folder");
        folderButton.setBounds(260, 190, 130, 35);
        folderButton.setFont(font);
        folderButton.setBackground(Color.DARK_GRAY);
        folderButton.setForeground(Color.white);
        folderButton.setFocusable(false);

        scanButton = new JButton("Scan File");
        scanButton.setBounds(410, 140, 130, 35);
        scanButton.setFont(font);
        scanButton.setBackground(Color.DARK_GRAY);
        scanButton.setForeground(Color.white);
        scanButton.setFocusable(false);
        
        inspectButton = new JButton("Inspect");
        inspectButton.setBounds(410, 190, 130, 35);
        inspectButton.setFont(font);
        inspectButton.setBackground(Color.DARK_GRAY);
        inspectButton.setForeground(Color.white);
        inspectButton.setFocusable(false);

        frame1.setLayout(null);
        
        frame1.add(logo);
        frame1.add(label);
        frame1.add(title);
        frame1.add(subtitle);
        frame1.add(bg);
        frame1.add(scrollPane);
        frame1.add(textPanel);
        frame1.add(browseButton);
        frame1.add(folderButton);
        frame1.add(scanButton);
        frame1.add(inspectButton);
    }

    private static void setupActions() {	
        browseButton.addActionListener(e -> browseAction());
        scanButton.addActionListener(e -> scanAction());
        folderButton.addActionListener(e -> selectFolderAction());
        inspectButton.addActionListener(e -> inspectAction());
        
    }

    public static void showGUI(boolean enable) {
    	
        frame1.setVisible(true);
        frame1.setEnabled(enable);
    }

    private static void browseAction() {
        frame1.dispose();
        JFileChooser fileChooser = new JFileChooser();

        int result = fileChooser.showOpenDialog(frame1);
        if (result == JFileChooser.APPROVE_OPTION) {
            textArea.setText(fileChooser.getSelectedFile().getAbsolutePath());
        }
        FileInspectorGUI.showGUI(true);
    }

    private static void selectFolderAction() {
        frame1.dispose();
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);

        int result = fileChooser.showOpenDialog(frame1);
        if (result == JFileChooser.APPROVE_OPTION) {
            String folderPath = fileChooser.getSelectedFile().getAbsolutePath();
            FileInspectorGUI.showGUI(false);
            folderScanner.scanFolder(folderPath); // pass folderPath to scanFolder
        }

    }
    
    private static void scanAction() {
        String filePath = textArea.getText();
        File file = new File(filePath);

        if (!filePath.isEmpty() && file.exists()) {
            if (isFileHarmful(filePath)) {
                showWarningDialog("This file might contain harm for your computer.", "Warning!", JOptionPane.WARNING_MESSAGE);
            } else {
                showWarningDialog("This file is safe for your computer.", "Safe", JOptionPane.INFORMATION_MESSAGE);
            }
        } else {
            showWarningDialog("Kindly select a valid file.", "Error", JOptionPane.ERROR_MESSAGE);
        }
        FileInspectorGUI.showGUI(true);
    }
    
    private static void inspectAction() {
        String filePath = textArea.getText();
        File file = new File(filePath);

        if (!filePath.isEmpty() && file.exists()) {
           FileInspect.inspectFile(file);
        } else {
            showWarningDialog("Kindly select a valid file.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private static boolean isFileHarmful(String filePath) {
        File file = new File(filePath);
        String fileName = file.getName().toLowerCase();

        return fileName.endsWith(".exe") || fileName.endsWith(".bat") || fileName.endsWith(".js") ||
                fileName.endsWith(".vbs") || fileName.endsWith(".ps1") || fileName.endsWith(".jar") ||
                fileName.endsWith(".zip") || fileName.endsWith(".rar") || fileName.endsWith(".7z") ||
                fileName.endsWith(".dll") || fileName.endsWith(".wsf") || fileName.endsWith(".docm") ||
                fileName.endsWith(".xlsm") || fileName.endsWith(".pptm") || fileName.endsWith(".torrent");
    }

    static void showWarningDialog(String message, String title, int messageType) {
        JOptionPane.showMessageDialog(frame1, message, title, messageType);
    }

    private static class FileTransferHandler extends TransferHandler {
        @Override
        public boolean canImport(TransferHandler.TransferSupport support) {
            return support.isDataFlavorSupported(DataFlavor.javaFileListFlavor);
        }

        @Override
        public boolean importData(TransferHandler.TransferSupport support) {
            if (!canImport(support)) {
                return false;
            }

            Transferable transferable = support.getTransferable();
            try {
                List<File> files = (List<File>) transferable.getTransferData(DataFlavor.javaFileListFlavor);
                if (!files.isEmpty()) {
                    textArea.setText(files.get(0).getAbsolutePath());
                    return true;
                }
            } catch (UnsupportedFlavorException | IOException e) {
                e.printStackTrace();
            }
            return false;
        }
    }
} 