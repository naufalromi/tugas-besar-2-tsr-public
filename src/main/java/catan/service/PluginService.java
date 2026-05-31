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
    // public void loadAndInjectCardPlugin(File jarFile, GameStateImpl currentGameState) throws Exception {
    //     System.out.println("--- PLUGIN INJECTION DIAGNOSTICS ---");
    //     System.out.println("1. Target JAR: " + jarFile.getName());
    //     System.out.println("2. Deck Size BEFORE: " + currentGameState.getDeck().remainingCards());

    //     URL[] urls = { jarFile.toURI().toURL() };
        
    //     // Ensure the URLClassLoader binds strictly to the parent game's memory context
    //     try (URLClassLoader classLoader = new URLClassLoader(urls, PluginService.class.getClassLoader());
    //          JarFile jar = new JarFile(jarFile)) {
             
    //         Enumeration<JarEntry> entries = jar.entries();
    //         boolean foundClass = false;
            
    //         while (entries.hasMoreElements()) {
    //             JarEntry entry = entries.nextElement();
    //             if (entry.getName().endsWith(".class")) {
    //                 foundClass = true;
    //                 String className = entry.getName().replace('/', '.').replace(".class", "");
    //                 System.out.println("3. Found compiled binary: " + className);
                    
    //                 Class<?> loadedClass = classLoader.loadClass(className);
    //                 System.out.println("4. Successfully loaded Class object into memory.");
                    
    //                 // The JVM interface validation check
    //                 boolean isAssignable = ExperimentCard.class.isAssignableFrom(loadedClass);
    //                 System.out.println("5. Does it implement ExperimentCard? " + isAssignable);
                    
    //                 if (isAssignable && !loadedClass.isInterface()) {
    //                     System.out.println("6. Interface match confirmed. Instantiating...");
    //                     ExperimentCard newCard = (ExperimentCard) loadedClass.getDeclaredConstructor().newInstance();
                        
    //                     currentGameState.getDeck().addToDeck(newCard);
    //                     System.out.println("7. Card injected into memory reference!");
    //                     System.out.println("8. Deck Size AFTER: " + currentGameState.getDeck().remainingCards());
    //                     return; 
    //                 } else {
    //                     System.out.println("-> FAILED: The JVM rejected the interface match.");
    //                 }
    //             }
    //         }
            
    //         if (!foundClass) {
    //             System.out.println("-> FAILED: No .class files found in the JAR.");
    //         }
            
    //         throw new Exception("The provided JAR file did not successfully inject. Check console diagnostics.");
    //     }
    // }
}