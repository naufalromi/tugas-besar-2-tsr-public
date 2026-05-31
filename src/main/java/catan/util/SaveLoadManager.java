package catan.util;

import java.io.IOException;
import java.nio.file.Path;

public class SaveLoadManager{
    private final GameSaveStorage filetype;

    public SaveLoadManager(GameSaveStorage filetype){
        this.filetype=filetype;
    }
    public void save(GameSnap data, Path path) throws IOException{
        filetype.save(data, path);
    }
    public GameSnap load(Path path) throws IOException{
        return filetype.load(path);
    }
}