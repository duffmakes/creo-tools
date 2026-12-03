package com.creotools;

import com.ptc.pfc.pfcSession.Session;
import com.ptc.pfc.pfcUI.MessageDialogOptions;
import com.ptc.pfc.pfcUI.MessageDialogType;
import com.ptc.pfc.pfcUI.pfcUI;

/** Message dialogs. Falls back to the log if the dialog itself fails, so nothing is ever silent. */
public final class Ui {
    private Ui() {}

    public static void info(Session s, String title, String msg) {
        show(s, title, msg, false);
    }

    public static void error(Session s, String title, String msg) {
        show(s, title, msg, true);
    }

    private static void show(Session s, String title, String msg, boolean isError) {
        Log.info("dialog [" + title + "]: " + msg.replace("\n", " | "));
        try {
            MessageDialogOptions o = pfcUI.MessageDialogOptions_Create();
            o.SetMessageDialogType(isError ? MessageDialogType.MESSAGE_ERROR : MessageDialogType.MESSAGE_INFO);
            o.SetDialogLabel(title);
            s.UIShowMessageDialog(msg, o);
        } catch (Throwable t) {
            Log.error("UIShowMessageDialog with options failed; retrying without options", t);
            try {
                s.UIShowMessageDialog(msg, null);
            } catch (Throwable t2) {
                Log.error("UIShowMessageDialog failed; message is only in this log", t2);
            }
        }
    }

    /** Keep dialogs readable: show the first {@code max} lines, say how many more are in the log. */
    public static String list(java.util.List<String> items, int max) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < items.size() && i < max; i++) {
            sb.append("  ").append(items.get(i)).append('\n');
        }
        if (items.size() > max) {
            sb.append("  ... and ").append(items.size() - max).append(" more (full list in ").append(Log.path()).append(")\n");
        }
        return sb.toString();
    }
}
