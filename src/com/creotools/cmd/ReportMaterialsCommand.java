package com.creotools.cmd;

import com.creotools.Log;
import com.creotools.ModelWalker;
import com.creotools.SafeListener;
import com.creotools.Ui;
import com.ptc.pfc.pfcModel.Model;
import com.ptc.pfc.pfcPart.Material;
import com.ptc.pfc.pfcPart.Part;
import com.ptc.pfc.pfcSession.Session;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** M2 (read-only): lists every unique part and its current material. Changes nothing. */
public final class ReportMaterialsCommand extends SafeListener {
    public ReportMaterialsCommand() {
        super("Creo Tools: Report Materials");
    }

    @Override
    protected void run(Session s) throws Exception {
        Model top = currentModel(s);
        if (top == null) {
            Ui.info(s, title(), "Open a part or assembly first.");
            return;
        }
        ModelWalker w = ModelWalker.walk(s, top);
        List<String> lines = new ArrayList<>();
        int none = 0;
        for (Map.Entry<String, Part> e : w.parts.entrySet()) {
            String mat = currentMaterialName(e.getValue());
            if (mat == null) {
                none++;
                mat = "(none)";
            }
            lines.add(e.getKey() + "  ->  " + mat);
        }
        for (String l : lines) {
            Log.info("report: " + l);
        }
        for (String l : w.skipped) {
            Log.info("report skipped: " + l);
        }
        StringBuilder msg = new StringBuilder();
        msg.append(top.GetFileName()).append(": ").append(w.parts.size()).append(" unique parts, ")
                .append(none).append(" without a material.\n\n");
        msg.append(Ui.list(lines, 40));
        if (!w.skipped.isEmpty()) {
            msg.append("\nNot checked (").append(w.skipped.size()).append("):\n").append(Ui.list(w.skipped, 10));
        }
        Ui.info(s, title(), msg.toString());
    }

    /** Material name, or null if none is assigned. */
    static String currentMaterialName(Part p) {
        try {
            Material m = p.GetCurrentMaterial();
            return m == null ? null : m.GetName();
        } catch (Throwable t) {
            // Some releases throw (not-found) instead of returning null when no material is set.
            return null;
        }
    }
}
