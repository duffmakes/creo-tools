package com.ptc.pfc.pfcFeature;
public class FeatureStatus { public static final int _FEAT_ACTIVE=0,_FEAT_SUPPRESSED=2; private final int v; public FeatureStatus(int v){this.v=v;} public int getValue(){return v;} public String toString(){return "FEAT_"+v;} }
