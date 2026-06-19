package catan.service;

import java.io.File;
import java.net.URL;
import java.net.URLClassLoader;
import java.util.Enumeration;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;

import catan.api.ExperimentCard;
import catan.model.state.GameStateImpl;
import catan.api.MapGeneratorPlugin;
import catan.model.graph.Board;

public class PluginService {

    /**
     * Loads a .jar file, finds the ExperimentCard implementation, and puts it into the game deck
     */
    public void loadAndInjectCardPlugin(File jarFile, GameStateImpl currentGameState, int amount) throws Exception {
        URL[] urls = { jarFile.toURI().toURL() };
        try (URLClassLoader classLoader = new URLClassLoader(urls, PluginService.class.getClassLoader());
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
                        for (int i = 0; i < amount; i++) {
                            ExperimentCard newCard = (ExperimentCard) loadedClass.getDeclaredConstructor().newInstance();
                            currentGameState.getDeck().addToDeck(newCard);
                        }
                        currentGameState.getDeck().shuffle();
                        System.out.println("Successfully loaded " + amount + " instances of: " + loadedClass.getSimpleName());
                        return;
                    }
                }
            }

            throw new Exception("The provided JAR file does not contain any class that correctly implements the plugin interfaces.");
        }
    }

    /**
     * Loads a .jar file, finds the MapGeneratorPlugin implementation, and generates the board.
     */
    public MapGeneratorPlugin loadMapPlugin(File jarFile) throws Exception {
        URL[] urls = { jarFile.toURI().toURL() };

        try (URLClassLoader classLoader = new URLClassLoader(urls, PluginService.class.getClassLoader());
             JarFile jar = new JarFile(jarFile)) {

            Enumeration<JarEntry> entries = jar.entries();

            while (entries.hasMoreElements()) {
                JarEntry entry = entries.nextElement();
                if (entry.getName().endsWith(".class")) {
                    String className = entry.getName().replace('/', '.').replace(".class", "");
                    Class<?> loadedClass = classLoader.loadClass(className);

                    if (MapGeneratorPlugin.class.isAssignableFrom(loadedClass) && !loadedClass.isInterface()) {
                        MapGeneratorPlugin plugin = (MapGeneratorPlugin) loadedClass.getDeclaredConstructor().newInstance();
                        System.out.println("Successfully loaded map plugin: " + className);
                        return plugin;
                    }
                }
            }

            throw new Exception("The provided JAR file does not contain any class that correctly implements MapGeneratorPlugin.");
        }
    }

    /**
     * Loads a .jar file, finds the Bot implementation, and returns an instance.
     */
    public catan.api.Bot instantiateBot(File jarFile, String name, String color) throws Exception {
        URL[] urls = { jarFile.toURI().toURL() };
        URLClassLoader classLoader = new URLClassLoader(urls, PluginService.class.getClassLoader());

        try (JarFile jar = new JarFile(jarFile)) {
            Enumeration<JarEntry> entries = jar.entries();

            while (entries.hasMoreElements()) {
                JarEntry entry = entries.nextElement();
                if (entry.getName().endsWith(".class")) {
                    String className = entry.getName().replace('/', '.').replace(".class", "");
                    Class<?> loadedClass = classLoader.loadClass(className);

                    if (catan.api.Bot.class.isAssignableFrom(loadedClass) && !loadedClass.isInterface()) {
                        System.out.println("Successfully instantiated bot plugin: " + className);
                        return (catan.api.Bot) loadedClass.getDeclaredConstructor(String.class, String.class).newInstance(name, color);
                    }
                }
            }

            throw new Exception("The provided JAR file does not contain a valid BotPlayer implementation.");
        }
    }

    /**
     * Loads a .jar file, finds the BotPlayer implementation, and returns its Class.
     */
    public Class<? extends catan.api.Bot> loadBotPlugin(File jarFile) throws Exception {
        URL[] urls = { jarFile.toURI().toURL() };

        // WARNING: This method returns a class from a closed classloader, 
        // which may cause ClassNotFoundException later. Use instantiateBot instead.
        try (URLClassLoader classLoader = new URLClassLoader(urls, PluginService.class.getClassLoader());
             JarFile jar = new JarFile(jarFile)) {

            Enumeration<JarEntry> entries = jar.entries();

            while (entries.hasMoreElements()) {
                JarEntry entry = entries.nextElement();
                if (entry.getName().endsWith(".class")) {
                    String className = entry.getName().replace('/', '.').replace(".class", "");
                    Class<?> loadedClass = classLoader.loadClass(className);

                    if (catan.api.Bot.class.isAssignableFrom(loadedClass) && !loadedClass.isInterface()) {
                        System.out.println("Successfully loaded bot plugin: " + className);
                        return (Class<? extends catan.api.Bot>) loadedClass;
                    }
                }
            }

            throw new Exception("The provided JAR file does not contain a valid BotPlayer implementation.");
        }
    }
}
