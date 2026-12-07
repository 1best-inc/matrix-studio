package io.matrix.codegen.loader;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;

public class ExtensionUtil<T> {
    private static final String SERVICES_DIRECTORY = "META-INF/matrix/";
    private static final int DEFAULT_PRIORITY = 100;
    private static final Map<Class<?>, ExtensionUtil<?>> EXTENSION_LOADERS = new ConcurrentHashMap<>();
    private static final Map<Class<?>, Object> EXTENSION_INSTANCES = new ConcurrentHashMap<>();

    private final Class<T> type;
    private final ClassLoader classLoader;
    private final Map<String, Class<?>> cachedClasses = new ConcurrentHashMap<>();
    private final Map<String, Object> cachedInstances = new ConcurrentHashMap<>();
    private final Map<String, Integer> cachedPriorities = new ConcurrentHashMap<>();
    private volatile boolean loaded = false;

    private ExtensionUtil(Class<T> type) {
        this.type = type;
        this.classLoader = type.getClassLoader();
    }

    private ExtensionUtil(ClassLoader classLoader, Class<T> type) {
        this.classLoader = classLoader;
        this.type = type;
    }

    @SuppressWarnings("unchecked")
    static <T> ExtensionUtil<T> getLoader(Class<T> type) {
        if (type == null) {
            throw new IllegalArgumentException("Extension type == null");
        }
        if (!type.isInterface() && !java.lang.reflect.Modifier.isAbstract(type.getModifiers())) {
            throw new IllegalArgumentException("Extension type (" + type + ") is not an interface or abstract class!");
        }
        return (ExtensionUtil<T>) EXTENSION_LOADERS.computeIfAbsent(type, ExtensionUtil::new);
    }

    static <T> ExtensionUtil<T> getLoader(ClassLoader classLoader, Class<T> type) {
        if (type == null) {
            throw new IllegalArgumentException("Extension type == null");
        }
        if (!type.isInterface() && !java.lang.reflect.Modifier.isAbstract(type.getModifiers())) {
            throw new IllegalArgumentException("Extension type (" + type + ") is not an interface or abstract class!");
        }
        return (ExtensionUtil<T>) EXTENSION_LOADERS.computeIfAbsent(type, clazz -> new ExtensionUtil(classLoader, clazz));
    }

    public static <E> E load(ClassLoader classLoader, Class<E> type, String name) {
        ExtensionUtil<E> loader = ExtensionUtil.getLoader(classLoader, type);
        return loader.getExtension(name);
    }

    public static <E> E load(Class<E> type, String name) {
        ExtensionUtil<E> loader = ExtensionUtil.getLoader(type);
        return loader.getExtension(name);
    }

    public static <E> E load(Class<E> type) {
        ExtensionUtil<E> loader = ExtensionUtil.getLoader(type);
        return loader.getDefaultExtension();
    }

    public static <E> List<E> loadAll(ClassLoader classLoader, Class<E> type) {
        ExtensionUtil<E> loader = ExtensionUtil.getLoader(classLoader, type);
        return loader.getExtensions();
    }

    public static <E> List<E> loadAll(Class<E> type) {
        ExtensionUtil<E> loader = ExtensionUtil.getLoader(type);
        return loader.getExtensions();
    }

    @SuppressWarnings("unchecked")
    public T getExtension(String name) {
        ensureLoaded();
        if (name == null || name.isBlank()) {
            return getDefaultExtension();
        }

        Object instance = cachedInstances.get(name);
        if (instance == null) {
            synchronized (cachedInstances) {
                instance = cachedInstances.get(name);
                if (instance == null) {
                    Class<?> clazz = cachedClasses.get(name);
                    if (clazz == null) {
                        return null;
                    }
                    try {
                        instance = EXTENSION_INSTANCES.get(clazz);
                        if (instance == null) {
                            instance = clazz.getDeclaredConstructor().newInstance();
                            EXTENSION_INSTANCES.putIfAbsent(clazz, instance);
                        }
                        cachedInstances.put(name, instance);
                    } catch (Exception t) {
                        throw new IllegalStateException("Extension instance (name: " + name + ", class: " +
                                type + ") could not be instantiated: " + t.getMessage(), t);
                    }
                }
            }
        }
        return (T) instance;
    }

    public T getDefaultExtension() {
        ensureLoaded();
        String forced = System.getProperty("matrix.extension.default." + type.getName());
        if (forced != null && !forced.isBlank()) {
            T ext = getExtension(forced.trim());
            if (ext != null) {
                return ext;
            }
        }
        String best = selectHighestPriorityName();
        if (best == null) {
            return null;
        }
        return getExtension(best);
    }

    public List<T> getExtensions() {
        ensureLoaded();
        List<String> names = getExtensionNames();
        List<T> list = new ArrayList<>(names.size());
        for (String name : names) {
            T ext = getExtension(name);
            if (ext != null) {
                list.add(ext);
            }
        }
        return List.copyOf(list);
    }

    public List<String> getExtensionNames() {
        ensureLoaded();
        List<String> names = new ArrayList<>(cachedClasses.keySet());
        names.sort(Comparator.<String>comparingInt(this::getPriority).reversed().thenComparing(s -> s));
        return List.copyOf(names);
    }

    private void ensureLoaded() {
        if (!loaded) {
            synchronized (cachedClasses) {
                if (!loaded) {
                    loadExtensionClasses();
                    loaded = true;
                }
            }
        }
    }

    private void loadExtensionClasses() {
        String fileName = SERVICES_DIRECTORY + type.getName();
        try {
            Enumeration<URL> urls;
            if (classLoader != null) {
                urls = classLoader.getResources(fileName);
            } else {
                urls = ClassLoader.getSystemResources(fileName);
            }
            if (urls != null) {
                while (urls.hasMoreElements()) {
                    URL resourceURL = urls.nextElement();
                    loadResource(resourceURL);
                }
            }
        } catch (Throwable t) {
            throw new IllegalStateException("Exception when load extension class (interface: " +
                    type + ", description file: " + fileName + ").", t);
        }
    }

    private void loadResource(URL url) {
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(url.openStream(), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                int ci = line.indexOf('#');
                if (ci >= 0) {
                    line = line.substring(0, ci);
                }
                line = line.trim();
                if (line.isEmpty()) {
                    continue;
                }
                try {
                    int i = line.indexOf('=');
                    if (i <= 0) {
                        continue;
                    }
                    String name = line.substring(0, i).trim();
                    String className = line.substring(i + 1).trim();
                    if (!name.isEmpty() && !className.isEmpty()) {
                        NameAndPriority np = parseNameAndPriority(name);
                        loadClass(className, np.name, np.priority);
                    }
                } catch (Throwable t) {
                    throw new IllegalStateException("Failed to load extension class (interface: " + type + ", class line: " + line + ") in " + url + ", cause: " + t.getMessage(), t);
                }
            }
        } catch (IOException e) {
            throw new IllegalStateException("Exception when load extension class (interface: " +
                    type + ", class file: " + url + ") in " + url, e);
        }
    }

    private void loadClass(String className, String name, int priority) throws ClassNotFoundException {
        Class<?> clazz = null;
        try {
            clazz = Class.forName(className, true, classLoader);
        } catch(ClassNotFoundException ex) {
            // ignore
        }
        if (clazz == null) {
            try {
                clazz = Class.forName(className, true, type.getClassLoader());
            } catch(ClassNotFoundException ex) {
                // ignore
            }
        }
        if (clazz == null) {
            return;
        }
        if (!type.isAssignableFrom(clazz)) {
            throw new IllegalStateException("Error when load extension class (interface: " +
                    type + ", class line: " + className + "), class "
                    + clazz.getName() + " is not subtype of interface.");
        }

        Integer existing = cachedPriorities.get(name);
        // 使用优先级高的同名工具替换已有工具
        if (existing == null || existing > priority) {
            cachedClasses.put(name, clazz);
            cachedPriorities.put(name, priority);
        }
    }

    public static <E> List<E> loadAll(ClassLoader classLoader, Class<E> type, Predicate<E> filter) {
        ExtensionUtil<E> loader = ExtensionUtil.getLoader(classLoader, type);
        List<E> allExtensions = loader.getExtensions();
        if (filter == null) {
            return allExtensions;
        }
        List<E> filteredExtensions = new ArrayList<>();
        for (E extension : allExtensions) {
            if (filter.test(extension)) {
                filteredExtensions.add(extension);
            }
        }
        return List.copyOf(filteredExtensions);
    }


    /**
     * Load all extensions of the specified type that match the given predicate.
     * @param type the extension type
     * @param filter the predicate to filter extensions
     * @param <E> the extension type
     * @return the list of extensions
     */
    public static <E> List<E> loadAll(Class<E> type, Predicate<E> filter) {
        ExtensionUtil<E> loader = ExtensionUtil.getLoader(type);
        List<E> allExtensions = loader.getExtensions();
        if (filter == null) {
            return allExtensions;
        }
        List<E> filteredExtensions = new ArrayList<>();
        for (E extension : allExtensions) {
            if (filter.test(extension)) {
                filteredExtensions.add(extension);
            }
        }
        return List.copyOf(filteredExtensions);
    }

    private String selectHighestPriorityName() {
        String best = null;
        int bestPriority = Integer.MIN_VALUE;
        for (String name : cachedClasses.keySet()) {
            int p = getPriority(name);
            if (best == null || p > bestPriority || (p == bestPriority && name.compareTo(best) < 0)) {
                best = name;
                bestPriority = p;
            }
        }
        return best;
    }

    private int getPriority(String name) {
        String overrideKey = "matrix.extension.priority." + type.getName() + "." + name;
        String override = System.getProperty(overrideKey);
        if (override != null && !override.isBlank()) {
            try {
                return Integer.parseInt(override.trim());
            } catch (NumberFormatException ignored) {
            }
        }
        return cachedPriorities.getOrDefault(name, DEFAULT_PRIORITY);
    }

    private static NameAndPriority parseNameAndPriority(String raw) {
        String s = raw.trim();
        int at = s.lastIndexOf('@');
        if (at > 0 && at < s.length() - 1) {
            String maybe = s.substring(at + 1).trim();
            Integer p = tryParseInt(maybe);
            if (p != null) {
                return new NameAndPriority(s.substring(0, at).trim(), p);
            }
        }
        int colon = s.lastIndexOf(':');
        if (colon > 0 && colon < s.length() - 1) {
            String maybe = s.substring(colon + 1).trim();
            Integer p = tryParseInt(maybe);
            if (p != null) {
                return new NameAndPriority(s.substring(0, colon).trim(), p);
            }
        }
        return new NameAndPriority(s, DEFAULT_PRIORITY);
    }

    private static Integer tryParseInt(String s) {
        try {
            return Integer.parseInt(s);
        } catch (Exception e) {
            return null;
        }
    }

    private record NameAndPriority(String name, int priority) {
    }
}
