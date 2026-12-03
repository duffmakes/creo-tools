package com.creotools;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.util.Properties;

/**
 * Reads creo-tools.properties from the project root, then build/generated.properties
 * (written by install.bat with auto-detected paths) for any value left blank.
 * The project root is found from where these classes were loaded: ROOT\build\classes.
 */
public final class Settings {
    public final File root;
    public final String materialName;
    public final String materialDir;

    private Settings(File root, String materialName, String materialDir) {
        this.root = root;
        this.materialName = materialName;
        this.materialDir = materialDir;
    }

    public static Settings load() {
        File root = findRoot();
        Properties user = read(new File(root, "creo-tools.properties"));
        Properties gen = read(new File(root, "build" + File.separator + "generated.properties"));
        String name = pick(user, gen, "material_name", "al6061");
        String dir = pick(user, gen, "material_dir", "");
        Settings s = new Settings(root, name, dir);
        Log.info("settings: root=" + root + " material_name=" + name + " material_dir=" + dir);
        return s;
    }

    private static String pick(Properties user, Properties gen, String key, String dflt) {
        String v = user.getProperty(key, "").trim();
        if (v.isEmpty()) {
            v = gen.getProperty(key, "").trim();
        }
        return v.isEmpty() ? dflt : v;
    }

    private static File findRoot() {
        try {
            File classes = new File(Settings.class.getProtectionDomain().getCodeSource().getLocation().toURI());
            // ROOT\build\classes -> ROOT
            File root = classes.getParentFile().getParentFile();
            if (root != null) {
                return root;
            }
        } catch (Throwable t) {
            Log.error("could not locate project root from class location", t);
        }
        return new File(".");
    }

    private static Properties read(File f) {
        Properties p = new Properties();
        if (f.isFile()) {
            try (InputStream in = new FileInputStream(f)) {
                p.load(in);
            } catch (Throwable t) {
                Log.error("could not read " + f, t);
            }
        }
        return p;
    }
}
