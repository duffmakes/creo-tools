package com.creotools;

import com.ptc.pfc.pfcCommand.DefaultUICommandActionListener;
import com.ptc.pfc.pfcGlobal.pfcGlobal;
import com.ptc.pfc.pfcSession.Session;

/**
 * Base class for every button. Creo swallows exceptions thrown from OnCommand (a click just
 * "does nothing"), so every click is logged and any failure becomes an error dialog plus a
 * stack trace in the log.
 */
public abstract class SafeListener extends DefaultUICommandActionListener {
    private final String title;

    protected SafeListener(String title) {
        this.title = title;
    }

    public String title() {
        return title;
    }

    @Override
    public final void OnCommand() {
        Log.info("click: " + title);
        Session s = null;
        try {
            s = pfcGlobal.GetProESession();
            run(s);
            Log.info("done: " + title);
        } catch (Throwable t) {
            Log.error(title + " failed", t);
            if (s != null) {
                Ui.error(s, title, title + " failed:\n" + t + "\n\nFull details: " + Log.path());
            }
        }
    }

    /** Current model, or null if none is open (some releases throw instead of returning null). */
    protected static com.ptc.pfc.pfcModel.Model currentModel(Session s) {
        try {
            return s.GetCurrentModel();
        } catch (Throwable t) {
            Log.info("GetCurrentModel threw " + t + "; treating as no model open");
            return null;
        }
    }

    /** The command body. Throw anything; the base class reports it. */
    protected abstract void run(Session s) throws Exception;
}
