package com.ptc.pfc.pfcSession;
public interface Session {
 com.ptc.pfc.pfcCommand.UICommand UICreateCommand(String n, com.ptc.pfc.pfcCommand.UICommandActionListener l) throws com.ptc.cipjava.jxthrowable;
 Object UIShowMessageDialog(String m, com.ptc.pfc.pfcUI.MessageDialogOptions o) throws com.ptc.cipjava.jxthrowable;
 com.ptc.pfc.pfcModel.Model GetCurrentModel() throws com.ptc.cipjava.jxthrowable;
 com.ptc.pfc.pfcModel.Model GetModelFromDescr(com.ptc.pfc.pfcModel.ModelDescriptor d) throws com.ptc.cipjava.jxthrowable;
 void SetConfigOption(String n, String v) throws com.ptc.cipjava.jxthrowable;
 String GetConfigOption(String n) throws com.ptc.cipjava.jxthrowable; }
