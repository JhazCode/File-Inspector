package java_GUI;

import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;

public class FileInspect {
    private File file;
    private JFrame frame3;
    private JLabel nameLabel;
    private JLabel locationLabel;
    private JLabel sizeLabel;
    private JLabel dateAddedLabel;

    public FileInspect(File file) {
        this.file = file;
    }

    public void displayProperties() {
        JFrame mainFrame = FileInspectorGUI.frame1;
        mainFrame.setVisible(false);

        Font font = new Font("Verdana", Font.BOLD, 11);

        frame3 = new JFrame("File Properties");
        frame3.setSize(400, 220);
        frame3.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame3.setIconImage(new ImageIcon("FinalResize.png").getImage());
        frame3.setLocationRelativeTo(null);
        frame3.setResizable(false);
        frame3.setLayout(null);

        nameLabel = new JLabel("Name: " + file.getName());
        nameLabel.setBounds(20, 20, 360, 25);
        nameLabel.setFont(font);

        locationLabel = new JLabel("Location: " + file.getParent());
        locationLabel.setBounds(20, 50, 360, 25);
        locationLabel.setFont(font);

        sizeLabel = new JLabel("Size: " + getFileSize(file.length()));
        sizeLabel.setBounds(20, 80, 360, 25);
        sizeLabel.setFont(font);

        dateAddedLabel = new JLabel("Date Added to Computer: " + getFormattedDate(file.lastModified()));
        dateAddedLabel.setBounds(20, 110, 360, 25);
        dateAddedLabel.setFont(font);

        frame3.add(nameLabel);
        frame3.add(locationLabel);
        frame3.add(sizeLabel);
        frame3.add(dateAddedLabel);

        frame3.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent windowEvent) {
                mainFrame.setVisible(true);
            }
        });

        frame3.setVisible(true);
    }

    private String getFormattedDate(long millis) {
        SimpleDateFormat sdf = new SimpleDateFormat("MM/dd/yyyy hh:mm:ss a");
        return sdf.format(new Date(millis));
    }

    private String getFileSize(long size) {
        if (size < 1024) {
            return size + " Bytes";
        } else if (size < 1024 * 1024) {
            return (size / 1024) + " KB";
        } else if (size < 1024 * 1024 * 1024) {
            return (size / (1024 * 1024)) + " MB";
        } else {
            return (size / (1024 * 1024 * 1024)) + " GB";
        }
    }

    public static void inspectFile(File file) {
        SwingUtilities.invokeLater(() -> {
            FileInspect inspect = new FileInspect(file);
            inspect.displayProperties();
        });
    }
}