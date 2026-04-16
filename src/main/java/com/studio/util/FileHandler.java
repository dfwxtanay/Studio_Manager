package com.studio.util;

import com.studio.model.Client;

import java.io.*;
import java.util.ArrayList;

//SAVING & LOADING OF FILES
public class FileHandler {

    private static final String FILE_PATH = "studio_data.dat";

    //SERIALIZES CLIENT
    public static void saveClients(ArrayList<Client> clients) throws IOException {
        try (ObjectOutputStream oos =
                     new ObjectOutputStream(new FileOutputStream(FILE_PATH))) {
            oos.writeObject(clients);
        }
    }

    //DESERIALIZES CLIENT FROM LIST
    @SuppressWarnings("unchecked")
    public static ArrayList<Client> loadClients()
            throws IOException, ClassNotFoundException {
        File file = new File(FILE_PATH);
        if (!file.exists()) {
            return new ArrayList<>();           // first launch – no data yet
        }
        try (ObjectInputStream ois =
                     new ObjectInputStream(new FileInputStream(file))) {
            return (ArrayList<Client>) ois.readObject();
        }
    }
}
