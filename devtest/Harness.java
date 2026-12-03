import com.ptc.pfc.pfcModel.*; import com.ptc.pfc.pfcPart.*; import com.ptc.pfc.pfcFeature.*;
import com.ptc.pfc.pfcComponentFeat.*; import com.ptc.pfc.pfcSession.*; import com.ptc.pfc.pfcCommand.*; import com.ptc.pfc.pfcUI.*;
import java.util.*;
public class Harness {
  static List<String> dialogs=new ArrayList<>(); static String matDir=null; static Set<String> loadable=new HashSet<>();
  static class Mat implements Material { String n; Mat(String n){this.n=n;} public String GetName(){return n;} }
  static class P implements Part { String n; Material cur; boolean readOnly;
    P(String n,String m){this.n=n; cur=m==null?null:new Mat(m);}
    public String GetFileName(){return n;} public String GetInstanceName(){return n;} public ModelType GetType(){return new ModelType(1);}
    public Features ListFeaturesByType(Boolean b,FeatureType t){return null;}
    public Material GetCurrentMaterial(){return cur;} public void SetCurrentMaterial(Material m) throws com.ptc.cipjava.jxthrowable { if(readOnly) throw new com.ptc.cipjava.jxthrowable(); cur=m;}
    public Material RetrieveMaterial(String nm) throws com.ptc.cipjava.jxthrowable { if(!loadable.contains(String.valueOf(matDir))) throw new com.ptc.cipjava.jxthrowable(); return new Mat(nm.toUpperCase()); }
    public Materials ListMaterials(){return null;} }
  static class Comp implements ComponentFeat { Model m; int st; Comp(Model m,int st){this.m=m;this.st=st;}
    public FeatureStatus GetStatus(){return new FeatureStatus(st);} public ModelDescriptor GetModelDescr(){final Model mm=m; return new ModelDescriptor(){public String GetFileName() throws com.ptc.cipjava.jxthrowable {return mm.GetFileName();}};}
  }
  static Map<String,Model> session=new HashMap<>();
  static class A implements com.ptc.pfc.pfcSolid.Solid { String n; List<Comp> cs=new ArrayList<>(); A(String n){this.n=n;}
    A add(Model m) throws Exception {return add(m,0);} A add(Model m,int st) throws Exception {cs.add(new Comp(m,st)); session.put(m.GetFileName(),m); return this;}
    public String GetFileName(){return n;} public String GetInstanceName(){return n;} public ModelType GetType(){return new ModelType(0);}
    public Features ListFeaturesByType(Boolean b,FeatureType t){ return new Features(){ public int getarraysize(){return cs.size();} public Feature get(int i){return cs.get(i);} }; } }
  static Model current;
  static Session S=new Session(){
    public UICommand UICreateCommand(String n,UICommandActionListener l){return (a,b,c,d)->{};}
    public Object UIShowMessageDialog(String m,MessageDialogOptions o){dialogs.add(m);return null;}
    public Model GetCurrentModel(){return current;}
    public Model GetModelFromDescr(ModelDescriptor d) throws com.ptc.cipjava.jxthrowable {return session.get(d.GetFileName());}
    public void SetConfigOption(String n,String v){matDir=v;} public String GetConfigOption(String n){return matDir;} };
  public static void main(String[] a) throws Exception {
    // inject fake session into pfcGlobal via a static field the stub reads
    com.ptc.pfc.pfcGlobal.pfcGlobal.S=S;
    P bolt=new P("BOLT.PRT",null), plate=new P("PLATE.PRT","STEEL"), brkt=new P("BRKT.PRT",null), sup=new P("SUP.PRT",null), lid=new P("LID.PRT",null);
    A sub=new A("SUB.ASM").add(bolt).add(brkt);
    A top=new A("TOP.ASM").add(plate).add(bolt).add(sub).add(sup,2).add(lid);
    lid.readOnly=true;
    String dir=System.getProperty("matdir");
    current=null; run(new com.creotools.cmd.AssignAl6061Command());
    current=top; run(new com.creotools.cmd.ReportMaterialsCommand());
    loadable.add("NOPE"); run(new com.creotools.cmd.AssignAl6061Command());   // material dir wrong -> clear error
    loadable.clear(); loadable.add(dir); matDir=null; run(new com.creotools.cmd.AssignAl6061Command()); // fallback to material_dir
    run(new com.creotools.cmd.AssignAl6061Command());                          // second run: 0 newly assigned (LID still fails)
    current=bolt; run(new com.creotools.cmd.HelloCommand());
    if (sup.cur!=null) throw new AssertionError("suppressed part was changed");
    if (!"STEEL".equals(plate.cur.GetName())) throw new AssertionError("existing material overwritten");
    System.out.println("ASSERTIONS OK");
  }
  static void run(DefaultUICommandActionListener l) throws Exception { dialogs.clear(); l.OnCommand(); System.out.println("=== "+l.getClass().getSimpleName()+" ===\n"+String.join("\n---\n",dialogs)+"\n"); }
}
