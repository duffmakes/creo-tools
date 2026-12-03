package com.creotools.cmd;

import com.creotools.Log;
import com.creotools.ModelWalker;
import com.creotools.SafeListener;
import com.creotools.Settings;
import com.creotools.Ui;
import com.ptc.pfc.pfcModel.Model;
import com.ptc.pfc.pfcPart.Material;
import com.ptc.pfc.pfcPart.Materials;
import com.ptc.pfc.pfcPart.Part;
import com.ptc.pfc.pfcSession.Session;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * M3: gives every part with no material the configured material (al6061 by default),
 * so Mass Properties works. Parts that already have a material are left alone. Nothing is saved.
 */
public final class AssignAl6061Command extends SafeListener {
    public AssignAl6061Command() {
        super("Creo Tools: Assign Al6061");
    }

    /** Thrown when the .mtl file can't be found at all: stop the whole run with one clear message. */
    private static final class MaterialNotFound extends Exception {
        private static final long serialVersionUID = 1L;

        MaterialNotFound(String msg, Throwable cause) {
            super(msg, cause);
        }
    }

    private boolean dirFixTried;

    @Override
    protected void run(Session s) throws Exception {
        dirFixTried = false;
        Settings cfg = Settings.load();
        Model top = currentModel(s);
        if (top == null) {
            Ui.info(s, title(), "Open a part or assembly first.");
            return;
        }
        ModelWalker w = ModelWalker.walk(s, top);

        List<String> assigned = new ArrayList<>();
        List<String> already = new ArrayList<>();
        List<String> failed = new ArrayList<>();

        for (Map.Entry<String, Part> e : w.parts.entrySet()) {
            String name = e.getKey();
            Part p = e.getValue();
            String cur = ReportMaterialsCommand.currentMaterialName(p);
            if (cur != null) {
                already.add(name + " (" + cur + ")");
                continue;
            }
            try {
                Material m = materialFor(s, p, cfg);
                p.SetCurrentMaterial(m);
                assigned.add(name);
                Log.info("assigned " + cfg.materialName + " to " + name);
            } catch (MaterialNotFound nf) {
                Log.error(nf.getMessage(), nf.getCause());
                Ui.error(s, title(), nf.getMessage()
                        + "\n\nNo parts were changed after this point ("
                        + assigned.size() + " assigned before it).\nDetails: " + Log.path());
                return;
            } catch (Throwable t) {
                Log.error("could not assign material to " + name, t);
                failed.add(name + ": " + t);
            }
        }

        for (String l : w.skipped) {
            Log.info("assign skipped: " + l);
        }
        StringBuilder msg = new StringBuilder();
        msg.append("Assigned ").append(cfg.materialName).append(" to ").append(assigned.size()).append(" part(s)");
        msg.append(assigned.isEmpty() ? ".\n" : ":\n").append(Ui.list(assigned, 30));
        msg.append('\n').append(already.size()).append(" part(s) already had a material and were left alone.\n");
        if (!failed.isEmpty()) {
            msg.append('\n').append(failed.size()).append(" part(s) failed:\n").append(Ui.list(failed, 15));
        }
        if (!w.skipped.isEmpty()) {
            msg.append('\n').append(w.skipped.size()).append(" component(s) not checked (suppressed or not loaded).\n");
        }
        msg.append("\nNothing was saved. Run Mass Properties, then save if you're happy.");
        if (failed.isEmpty()) {
            Ui.info(s, title(), msg.toString());
        } else {
            Ui.error(s, title(), msg.toString());
        }
    }

    /** Reuse the material if the part already holds it; otherwise load the .mtl file. */
    private Material materialFor(Session s, Part p, Settings cfg) throws Exception {
        Materials held = p.ListMaterials();
        if (held != null) {
            for (int i = 0; i < held.getarraysize(); i++) {
                Material m = held.get(i);
                if (cfg.materialName.equalsIgnoreCase(m.GetName())) {
                    return m;
                }
            }
        }
        try {
            return p.RetrieveMaterial(cfg.materialName);
        } catch (Throwable first) {
            Log.error("RetrieveMaterial(" + cfg.materialName + ") failed with pro_material_dir="
                    + configOption(s, "pro_material_dir"), first);
            if (dirFixTried) {
                throw new MaterialNotFound(notFoundMessage(s, cfg), first);
            }
            dirFixTried = true;
            if (cfg.materialDir.isEmpty() || !new File(cfg.materialDir).isDirectory()) {
                throw new MaterialNotFound(notFoundMessage(s, cfg), first);
            }
            // Session only: this does not edit config.pro.
            s.SetConfigOption("pro_material_dir", cfg.materialDir);
            Log.info("set pro_material_dir for this session to " + cfg.materialDir);
            try {
                return p.RetrieveMaterial(cfg.materialName);
            } catch (Throwable second) {
                throw new MaterialNotFound(notFoundMessage(s, cfg), second);
            }
        }
    }

    private static String notFoundMessage(Session s, Settings cfg) {
        String dir = cfg.materialDir.isEmpty() ? "(not set)" : cfg.materialDir;
        boolean exists = !cfg.materialDir.isEmpty()
                && new File(cfg.materialDir, cfg.materialName + ".mtl").isFile();
        return "Could not load material '" + cfg.materialName + "'.\n\n"
                + "pro_material_dir is now: " + configOption(s, "pro_material_dir") + "\n"
                + "material_dir in creo-tools settings: " + dir + "\n"
                + (cfg.materialDir.isEmpty() ? "" : (exists ? "  (" + cfg.materialName + ".mtl IS in that folder)\n"
                        : "  (" + cfg.materialName + ".mtl is NOT in that folder)\n"))
                + "\nFix: set material_dir in " + new File(cfg.root, "creo-tools.properties")
                + " to the folder that holds " + cfg.materialName + ".mtl (use forward slashes).";
    }

    private static String configOption(Session s, String name) {
        try {
            String v = s.GetConfigOption(name);
            return v == null || v.isEmpty() ? "(not set)" : v;
        } catch (Throwable t) {
            return "(not set)";
        }
    }
}
