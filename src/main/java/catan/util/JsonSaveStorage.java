package catan.util;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

public class JsonSaveStorage implements GameSaveStorage{
    private static final Gson gson = new GsonBuilder().setPrettyPrinting().create();
    
    public void save(GameSnap data, Path path) throws IOException{
        String json = gson.toJson(data);
        Files.write(path, json.getBytes(StandardCharsets.UTF_8));
    }
    public GameSnap load(Path path) throws IOException{
        String json = Files.readString(path, StandardCharsets.UTF_8);
        return gson.fromJson(json, GameSnap.class);
    }
}
