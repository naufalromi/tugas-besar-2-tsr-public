package catan.service;

import java.io.File;
import java.net.URL;
import java.net.URLClassLoader;
import java.util.Enumeration;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;

import catan.api.ExperimentCard;
import catan.model.state.GameStateImpl;

public class PluginService {

    /**
     * Loads a .jar file, finds the ExperimentCard implementation, and puts it into the game deck
     */
    public void loadAndInjectCardPlugin(File jarFile, GameStateImpl currentGameState) throws Exception {
        URL[] urls = { jarFile.toURI().toURL() };
        try (URLClassLoader classLoader = new URLClassLoader(urls);
             JarFile jar = new JarFile(jarFile)) {
            Enumeration<JarEntry> entries = jar.entries();
            
            while (entries.hasMoreElements()) {
                JarEntry entry = entries.nextElement();
                if (entry.getName().endsWith(".class")) {
                    // Convert file path "com/example/MyCard.class" to package name "com.example.MyCard"
                    String className = entry.getName().replace('/', '.').replace(".class", "");
                    Class<?> loadedClass = classLoader.loadClass(className);
                    
                    // Validator if the class implements the interface like a good boy
                    if (ExperimentCard.class.isAssignableFrom(loadedClass) && !loadedClass.isInterface()) {
                        ExperimentCard newCard = (ExperimentCard) loadedClass.getDeclaredConstructor().newInstance();
                        currentGameState.getDeck().addToDeck(newCard);
                        currentGameState.getDeck().shuffle();
                        
                        System.out.println("Successfully loaded: " + newCard.getCardName());
                        return; 
                    }
                }
            }
            
            throw new Exception("The provided JAR file does not contain any class that correctly implements the plugin interfaces.");
        }
    }
}