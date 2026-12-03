package com.creotools;

import com.creotools.cmd.AssignAl6061Command;
import com.creotools.cmd.HelloCommand;
import com.creotools.cmd.ReportMaterialsCommand;
import com.ptc.pfc.pfcCommand.UICommand;
import com.ptc.pfc.pfcGlobal.pfcGlobal;
import com.ptc.pfc.pfcSession.Session;

import java.util.ArrayList;
import java.util.List;

/**
 * Entry point named in protk.dat (java_app_start = start, java_app_stop = stop).
 *
 * To add a button: write a SafeListener subclass in cmd/, add one register(...) line below,
 * and add its _LABEL/_HELP/_DESC entries to text/usascii/creo_tools_msg.txt.
 */
public final class Main {
    /** Message file in text_dir\\usascii\\ that holds button labels and tooltips. */
    public static final String MSG_FILE = "creo_tools_msg.txt";

    /** Strong references so the commands and listeners are never garbage collected. */
    private static final List<Object> KEEP = new ArrayList<>();

    private Main() {}

    public static void start() {
        Log.info("start(): java " + System.getProperty("java.version")
                + ", classpath=" + System.getProperty("java.class.path"));
        try {
            Session s = pfcGlobal.GetProESession();
            register(s, "CreoToolsHello", "CT_HELLO", new HelloCommand());
            register(s, "CreoToolsReportMaterials", "CT_REPORT_MAT", new ReportMaterialsCommand());
            register(s, "CreoToolsAssignAl6061", "CT_ASSIGN_AL", new AssignAl6061Command());
            Log.info("start(): done, " + (KEEP.size() / 2) + " commands registered");
        } catch (Throwable t) {
            Log.error("start() failed", t);
        }
    }

    public static void stop() {
        Log.info("stop()");
        KEEP.clear();
    }

    private static void register(Session s, String name, String msgKey, SafeListener listener) throws Exception {
        UICommand cmd = s.UICreateCommand(name, listener);
        KEEP.add(cmd);
        KEEP.add(listener);
        try {
            cmd.Designate(MSG_FILE, msgKey + "_LABEL", msgKey + "_HELP", msgKey + "_DESC");
        } catch (Throwable t) {
            // The command still exists, but won't show up in Customize Ribbon without this.
            Log.error("Designate failed for " + name + " (check text_dir and " + MSG_FILE + ")", t);
        }
        Log.info("registered command " + name);
    }
}
