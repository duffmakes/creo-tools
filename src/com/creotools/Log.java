package com.creotools;

import java.io.File;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * Append-only log at %TEMP%\creo-tools.log, also echoed to System.out (which Creo sends to std.out).
 * Logging must never throw: a broken log should not break a command.
 */
public final class Log {
    private static final File FILE = new File(tempDir(), "creo-tools.log");

    private Log() {}

    private static String tempDir() {
        String t = System.getenv("TEMP");
        return (t != null && !t.isEmpty()) ? t : System.getProperty("java.io.tmpdir");
    }

    public static String path() {
        return FILE.getAbsolutePath();
    }

    public static void info(String msg) {
        write("INFO ", msg, null);
    }

    public static void error(String msg, Throwable t) {
        write("ERROR", msg, t);
    }

    private static synchronized void write(String level, String msg, Throwable t) {
        String stamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS").format(new Date());
        StringBuilder sb = new StringBuilder();
        sb.append(stamp).append(' ').append(level).append(' ').append(msg).append(System.lineSeparator());
        if (t != null) {
            StringWriter sw = new StringWriter();
            t.printStackTrace(new PrintWriter(sw));
            sb.append(sw);
        }
        String line = sb.toString();
        try {
            System.out.print("[creo-tools] " + line);
        } catch (Throwable ignored) {
            // nothing sensible to do
        }
        try (FileWriter w = new FileWriter(FILE, true)) {
            w.write(line);
        } catch (Throwable ignored) {
            // nothing sensible to do
        }
    }
}
