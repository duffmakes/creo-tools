package com.ptc.pfc.pfcPart;
public interface Part extends com.ptc.pfc.pfcSolid.Solid { Material GetCurrentMaterial() throws com.ptc.cipjava.jxthrowable; void SetCurrentMaterial(Material m) throws com.ptc.cipjava.jxthrowable; Material RetrieveMaterial(String n) throws com.ptc.cipjava.jxthrowable; Materials ListMaterials() throws com.ptc.cipjava.jxthrowable; }
