package com.meditrack.util;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;

/** Saves lists to files and loads them again. */
public class FileHandler {

    private static final String FOLDER = "data";

    /** Returns true if nothing has been saved yet. */
    public static boolean isFirstRun() {
        return !new File(FOLDER).exists();
    }

    /** Writes the whole list to a file. Shows a message if it fails. */
    public static void save(String fileName, List<?> list) {
        new File(FOLDER).mkdirs();                     // creates the folder if it is missing
        File file = new File(FOLDER, fileName);
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(file))) {
            out.writeObject(list);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null, "Could not save " + fileName
                    + ". Your last change will be lost when you close the app.");
        }
    }

    /** Reads the list from a file. Returns an empty list if there is no file yet. */
    @SuppressWarnings("unchecked")
    public static <T> List<T> load(String fileName) {
        File file = new File(FOLDER, fileName);
        if (!file.exists()) {
            return new ArrayList<>();
        }
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(file))) {
            return (List<T>) in.readObject();
        } catch (IOException | ClassNotFoundException e) {
            // keep the damaged file, so the next save doesn't replace it
            file.renameTo(new File(FOLDER, fileName + ".damaged"));
            JOptionPane.showMessageDialog(null, "Could not read " + fileName
                    + ". The list will start empty.");
            return new ArrayList<>();
        }
    }
}
