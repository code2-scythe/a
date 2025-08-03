package com.example.echotune;

import com.example.echotune.models.Sound;
import com.example.echotune.repositories.SoundRepository;
import com.example.echotune.settings.SoundDownloader;
import com.example.echotune.settings.SoundManager;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ApplicationContext;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.io.File;
import java.util.List;

@SpringBootApplication
public class EchoTune extends JDialog {

    private JPanel panelGeneral;
    private JPanel panelFields;
    private JTextField txtTitle;
    private JLabel lblTitle;
    private JPanel panelButtons;
    private JButton btnDownload;
    private JButton btnDelete;
    private JButton btnPlay;
    private JButton btnStop;
    private JScrollPane panelSounds;
    private JTable tblSounds;

    private final SoundRepository soundRepository;

    public EchoTune(SoundRepository soundRepository) {
        this.soundRepository = soundRepository;
        setContentPane(panelGeneral);
        setModal(true);

        deleteSoundsNotInDatabase();
        loadSoundTable();

        btnDownload.addActionListener(e -> {
            String title = txtTitle.getText();
            if (title != null && !title.trim().isEmpty()) {
                System.out.println("Downloading: " + title);
                SoundDownloader downloader = new SoundDownloader(soundRepository);
                downloader.download(title);
                loadSoundTable();
            } else {
                JOptionPane.showMessageDialog(null, "Please type a title before downloading.", "Missing Title", JOptionPane.WARNING_MESSAGE);
            }
        });

        btnDelete.addActionListener(e -> {
            int row = tblSounds.getSelectedRow();
            if (row != -1) {
                String path = tblSounds.getValueAt(row, 2).toString();
                int id = Integer.parseInt(tblSounds.getValueAt(row, 0).toString());

                if (SoundManager.isPlaying() && path.equals(SoundManager.getCurrentPath())) {
                    SoundManager.stop();
                }

                SoundDownloader downloader = new SoundDownloader(soundRepository);
                downloader.deleteFile(path);
                soundRepository.deleteById(id);
                loadSoundTable();

                JOptionPane.showMessageDialog(null, "The selected sound has been deleted successfully.", "Sound Deleted", JOptionPane.INFORMATION_MESSAGE);
                System.out.println("Deleted sound ID: " + id);
            } else {
                JOptionPane.showMessageDialog(null, "Please select a sound in the table to delete.", "No Sound Selected", JOptionPane.WARNING_MESSAGE);
            }
        });

        btnPlay.addActionListener(e -> {
            int row = tblSounds.getSelectedRow();
            if (row != -1) {
                String path = tblSounds.getValueAt(row, 2).toString();
                SoundManager.play(path);
                System.out.println("Playing sound: " + path);
            } else {
                JOptionPane.showMessageDialog(null, "Please select a sound to play.", "No Sound Selected", JOptionPane.WARNING_MESSAGE);
            }
        });

        btnStop.addActionListener(e -> {
            SoundManager.stop();
            System.out.println("Playback stopped.");
        });
    }

    private void deleteSoundsNotInDatabase() {
        String folderPath = "src/main/java/com/example/echotune/sounds/";
        File folder = new File(folderPath);
        if (!folder.exists() || !folder.isDirectory()) {
            JOptionPane.showMessageDialog(null, "Could not find the sounds folder.", "Folder Error", JOptionPane.WARNING_MESSAGE);
            System.err.println("Sounds folder not found: " + folderPath);
            return;
        }

        File[] files = folder.listFiles((dir, name) -> name.toLowerCase().endsWith(".wav") || name.toLowerCase().endsWith(".m4a"));
        if (files == null) return;

        List<Sound> dbSounds = soundRepository.findAll();

        for (File file : files) {
            try {
                String filePath = file.getCanonicalPath();
                boolean existsInDb = false;

                for (Sound sound : dbSounds) {
                    File dbFile = new File(sound.getPath());
                    if (dbFile.getCanonicalPath().equals(filePath)) {
                        existsInDb = true;
                        break;
                    }
                }

                if (!existsInDb) {
                    boolean deleted = file.delete();
                    if (deleted) {
                        System.out.println("Deleted orphan file: " + filePath);
                    } else {
                        System.err.println("Could not delete unused file: " + filePath);
                    }
                }
            } catch (Exception ex) {
                System.err.println("Problem while checking file: " + file.getPath());
            }
        }
    }

    private void loadSoundTable() {
        DefaultTableModel model = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // impede edição
            }
        };

        model.addColumn("ID");
        model.addColumn("Title");
        model.addColumn("Path");

        try {
            List<Sound> sounds = soundRepository.findAll();
            for (Sound sound : sounds) {
                model.addRow(new Object[]{
                        sound.getSoundId(),
                        sound.getTitle(),
                        sound.getPath()
                });
            }
            System.out.println("Sound table loaded with " + sounds.size() + " entries.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(null, "Could not load sound list. Please try again.", "Load Error", JOptionPane.ERROR_MESSAGE);
            System.err.println("Error loading table.");
        }

        tblSounds.setModel(model);
        tblSounds.getTableHeader().setReorderingAllowed(false); // impede rearranjo das colunas
    }

    public static void main(String[] args) {
        ApplicationContext context = SpringApplication.run(EchoTune.class, args);
        SoundRepository repo = context.getBean(SoundRepository.class);

        SwingUtilities.invokeLater(() -> {
            EchoTune dialog = new EchoTune(repo);
            dialog.pack();
            dialog.setLocationRelativeTo(null);
            dialog.setVisible(true);
            System.exit(0);
        });
    }

}