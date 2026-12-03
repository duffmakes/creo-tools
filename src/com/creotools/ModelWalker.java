package com.creotools;

import com.ptc.pfc.pfcComponentFeat.ComponentFeat;
import com.ptc.pfc.pfcFeature.Feature;
import com.ptc.pfc.pfcFeature.FeatureStatus;
import com.ptc.pfc.pfcFeature.FeatureType;
import com.ptc.pfc.pfcFeature.Features;
import com.ptc.pfc.pfcModel.Model;
import com.ptc.pfc.pfcModel.ModelDescriptor;
import com.ptc.pfc.pfcModel.ModelType;
import com.ptc.pfc.pfcPart.Part;
import com.ptc.pfc.pfcSession.Session;
import com.ptc.pfc.pfcSolid.Solid;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Collects every unique part under a part or assembly, going through all subassembly levels. */
public final class ModelWalker {
    /** Unique parts, keyed by file name (e.g. BRACKET.PRT), in model-tree order. */
    public final Map<String, Part> parts = new LinkedHashMap<>();
    /** Components that were not walked, with the reason (suppressed, not in session, ...). */
    public final List<String> skipped = new ArrayList<>();

    private final Session session;
    private final Set<String> visitedAssemblies = new HashSet<>();

    private ModelWalker(Session session) {
        this.session = session;
    }

    public static ModelWalker walk(Session s, Model top) throws Exception {
        ModelWalker w = new ModelWalker(s);
        w.visit(top, 0);
        Log.info("walk: " + w.parts.size() + " unique parts, " + w.skipped.size() + " skipped");
        return w;
    }

    public static String nameOf(Model m) {
        try {
            return m.GetFileName();
        } catch (Throwable t) {
            try {
                return m.GetInstanceName();
            } catch (Throwable t2) {
                return "<unnamed>";
            }
        }
    }

    private void visit(Model m, int depth) throws Exception {
        if (depth > 100) {
            throw new IllegalStateException("assembly nesting deeper than 100 levels at " + nameOf(m));
        }
        String name = nameOf(m);
        int type = m.GetType().getValue();
        if (type == ModelType._MDL_PART) {
            if (!parts.containsKey(name)) {
                parts.put(name, (Part) m);
            }
            return;
        }
        if (type != ModelType._MDL_ASSEMBLY) {
            skipped.add(name + ": not a part or assembly");
            return;
        }
        if (!visitedAssemblies.add(name)) {
            return; // same subassembly placed more than once
        }
        Features feats = ((Solid) m).ListFeaturesByType(Boolean.FALSE, FeatureType.FEATTYPE_COMPONENT);
        if (feats == null) {
            return;
        }
        for (int i = 0; i < feats.getarraysize(); i++) {
            Feature f = feats.get(i);
            ComponentFeat cf = (ComponentFeat) f;
            ModelDescriptor d = cf.GetModelDescr();
            String childName = d == null ? "<no descriptor>" : d.GetFileName();
            int status = f.GetStatus().getValue();
            if (status != FeatureStatus._FEAT_ACTIVE) {
                skipped.add(childName + " in " + name + ": component not active (status " + f.GetStatus() + ")");
                continue;
            }
            Model child = d == null ? null : session.GetModelFromDescr(d);
            if (child == null) {
                skipped.add(childName + " in " + name + ": not loaded in session");
                continue;
            }
            visit(child, depth + 1);
        }
    }
}
