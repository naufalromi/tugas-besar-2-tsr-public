package catan.util;
import java.io.IOException;
import java.nio.file.Path;

public interface GameSaveStorage {
    void save(GameSnap data, Path path) throws IOException;
    GameSnap load(Path path) throws IOException;
}