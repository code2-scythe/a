package com.example.echotune.settings;

import com.example.echotune.models.Sound;
import com.example.echotune.repositories.SoundRepository;

import javax.swing.*;
import java.io.BufferedReader;
import java.io.File;
import java.io.InputStreamReader;

public class SoundDownloader {

    private final SoundRepository soundRepository;

    public SoundDownloader(SoundRepository soundRepository) {
        this.soundRepository = soundRepository;
    }

    public void download(String title) {
        if (title == null || title.trim().isEmpty()) {
            JOptionPane.showMessageDialog(null, "Please type a title before downloading.", "Missing Title", JOptionPane.WARNING_MESSAGE);
            System.out.println("Download canceled: No title entered.");
            return;
        }

        String safeTitle = formatFileName(title.trim());
        String audioPath = "src/main/java/com/example/echotune/sounds/" + safeTitle + ".m4a";
        String destinationPath = "src/main/java/com/example/echotune/sounds/" + safeTitle + ".wav";

        String downloadCommand = "src/main/java/com/example/echotune/technologies/yt-dlp.exe -f bestaudio -o \"" + audioPath + "\" \"ytsearch1:" + title + "\"";
        System.out.println("Starting download for: " + title);

        String downloadOutput = runCommand(downloadCommand);
        if (downloadOutput.isEmpty()) {
            JOptionPane.showMessageDialog(null, "Could not download the audio. Try again.", "Download Failed", JOptionPane.ERROR_MESSAGE);
            System.out.println("Download failed for: " + title);
            return;
        }

        System.out.println("Download completed. Now converting to WAV format...");

        if (!convertToWav(audioPath, destinationPath)) {
            JOptionPane.showMessageDialog(null, "Could not convert audio. Try again.", "Conversion Failed", JOptionPane.ERROR_MESSAGE);
            System.out.println("Conversion failed for: " + audioPath);
            return;
        }

        File wavFile = new File(destinationPath);
        if (!wavFile.exists()) {
            JOptionPane.showMessageDialog(null, "Converted audio not found.", "File Error", JOptionPane.ERROR_MESSAGE);
            System.out.println("Converted file not found at: " + destinationPath);
            return;
        }

        try {
            saveFile(safeTitle, destinationPath);
            deleteFile(audioPath);
            JOptionPane.showMessageDialog(null, "Sound downloaded and saved successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
            System.out.println("Sound saved to database: " + destinationPath);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Could not save audio to the list.", "Save Error", JOptionPane.ERROR_MESSAGE);
            System.err.println("Failed to save in database: " + e.getMessage());
        }
    }

    private boolean convertToWav(String audioPath, String destinationPath) {
        String command = "src/main/java/com/example/echotune/technologies/ffmpeg.exe -y -i \"" + audioPath + "\" -acodec pcm_s16le -ar 44100 -ac 2 \"" + destinationPath + "\"";
        System.out.println("Running conversion command...");
        String result = runCommand(command);
        boolean success = !result.isEmpty();
        if (success) {
            System.out.println("Conversion completed: " + destinationPath);
        } else {
            System.err.println("Conversion failed.");
        }
        return success;
    }

    private String runCommand(String command) {
        StringBuilder output = new StringBuilder();

        try {
            System.out.println("Executing command: " + command);
            Process process = Runtime.getRuntime().exec(command);

            Thread stdout = new Thread(() -> {
                try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
                    String line;
                    while ((line = reader.readLine()) != null) {
                        System.out.println("[stdout] " + line);
                        output.append(line).append("\n");
                    }
                } catch (Exception e) {
                    System.err.println("[stdout error] " + e.getMessage());
                }
            });

            Thread stderr = new Thread(() -> {
                try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getErrorStream()))) {
                    String line;
                    while ((line = reader.readLine()) != null) {
                        System.err.println("[stderr] " + line);
                        output.append(line).append("\n");
                    }
                } catch (Exception e) {
                    System.err.println("[stderr error] " + e.getMessage());
                }
            });

            stdout.start();
            stderr.start();

            stdout.join();
            stderr.join();
            process.waitFor();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Something went wrong running a system command.", "Execution Error", JOptionPane.ERROR_MESSAGE);
            System.err.println("Error executing command: " + e.getMessage());
        }

        return output.toString();
    }

    private void saveFile(String title, String path) {
        Sound sound = new Sound(null, title, path);
        soundRepository.save(sound);
        System.out.println("Saved sound to database → Title: " + title + " | Path: " + path);
    }

    public void deleteFile(String filePath) {
        File file = new File(filePath);
        if (file.exists()) {
            if (file.delete()) {
                System.out.println("Deleted file: " + filePath);
            }
        } else {
            System.out.println("File not found, nothing to delete: " + filePath);
        }
    }

    private String formatFileName(String name) {
        return name.replaceAll("[<>:\"/\\\\|?*]", "-").replace(" ", "_");
    }

}