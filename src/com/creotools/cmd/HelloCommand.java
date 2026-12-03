package com.creotools.cmd;

import com.creotools.Log;
import com.creotools.SafeListener;
import com.creotools.Ui;
import com.ptc.pfc.pfcModel.Model;
import com.ptc.pfc.pfcSession.Session;

/** M1: proves load -> command -> ribbon -> listener -> dialog works end to end. */
public final class HelloCommand extends SafeListener {
    public HelloCommand() {
        super("Creo Tools: Hello");
    }

    @Override
    protected void run(Session s) throws Exception {
        Model m = currentModel(s);
        String model = m == null ? "(no model open)" : m.GetFileName();
        Ui.info(s, title(),
                "The custom button works.\n\n"
                        + "Current model: " + model + "\n"
                        + "Java: " + System.getProperty("java.version") + "\n"
                        + "Log file: " + Log.path());
    }
}
