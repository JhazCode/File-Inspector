package java_GUI;

import javax.swing.*;
import java.awt.*;
import java.io.File;

public class FolderScanner {
	
	boolean isFileHarmful = true;

    public void scanFolder(String folderPath) {
    	
        JFrame frame2 = new JFrame("Scanning");
        frame2.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame2.setSize(350, 150);
        frame2.setIconImage(new ImageIcon("FinalResize.png").getImage());
        frame2.setResizable(false);
        frame2.setLocationRelativeTo(null); //center

        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JProgressBar progressBar = new JProgressBar(0, 100); // percentage
        progressBar.setStringPainted(true);

        JLabel label = new JLabel("Scanning files in progress...");
        label.setHorizontalAlignment(SwingConstants.CENTER);

        panel.add(label, BorderLayout.NORTH);
        panel.add(progressBar, BorderLayout.CENTER);

        frame2.add(panel);
        frame2.setVisible(true);

        // scanning 
        SwingWorker<Void, Integer> worker = new SwingWorker<>() {
            @Override
            protected Void doInBackground() {
                File folder = new File(folderPath);
                if (!folder.isDirectory()) {
                    throw new IllegalArgumentException("Invalid folder path");
                }

                File[] files = folder.listFiles();
                if (files != null) {
                    int numFiles = files.length;
                    int scannedFiles = 0;
                    for (File file : files) {
                        // scanning delay
                        try {
                            Thread.sleep(200); // adjust delay time
                        } catch (InterruptedException e) {
                            e.printStackTrace();
                        }

                        scannedFiles++;
                        int progress = (int) (((double) scannedFiles / numFiles) * 100);
                        publish(progress);

                        if (isFileHarmful(file.getAbsolutePath())) {
                            displayResult(true, frame2);
                            return null;
                        }
                    }
                }

                displayResult(false, frame2);
                return null;
            }

            @Override
            protected void process(java.util.List<Integer> chunks) {
                for (int progress : chunks) {
                    progressBar.setValue(progress);
                }
            }
        };
        
        worker.execute();
    }

    private boolean isFileHarmful(String filePath) {
        File file = new File(filePath);
        String fileName = file.getName().toLowerCase();

        return fileName.endsWith(".exe") || fileName.endsWith(".bat") || fileName.endsWith(".js") ||
                fileName.endsWith(".vbs") || fileName.endsWith(".ps1") || fileName.endsWith(".jar") ||
                fileName.endsWith(".zip") || fileName.endsWith(".rar") || fileName.endsWith(".7z") ||
                fileName.endsWith(".dll") || fileName.endsWith(".wsf") || fileName.endsWith(".docm") ||
                fileName.endsWith(".xlsm") || fileName.endsWith(".pptm") || fileName.endsWith(".torrent");
    }

    private void displayResult(boolean isFileHarmful, JFrame frame) {
        frame.dispose();

        if (isFileHarmful) {
            FileInspectorGUI.showWarningDialog("The folder contains files that might harm your computer.",
                    "Warning!", JOptionPane.WARNING_MESSAGE);

        } else {
            FileInspectorGUI.showWarningDialog("The files in the folder are safe for your computer.",
                    "Safe", JOptionPane.INFORMATION_MESSAGE);
        }
        FileInspectorGUI.showGUI(true);
    }
}
