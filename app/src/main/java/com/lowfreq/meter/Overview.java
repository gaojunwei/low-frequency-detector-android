package com.lowfreq.meter;
import java.util.*;
final class Overview {
 static final class Bin {double[] spectrum;double rms;int count;Bin(double[] p,double r){spectrum=p.clone();rms=r;count=1;}void merge(Bin b){for(int i=0;i<spectrum.length;i++)spectrum[i]=Math.max(spectrum[i],b.spectrum[i]);rms=Double.isNaN(rms)?b.rms:Double.isNaN(b.rms)?rms:Math.max(rms,b.rms);count+=b.count;}}
 final ArrayList<Bin> bins=new ArrayList<>();int span=1;Bin pending;
 void add(double[] p,double r,boolean valid){Bin b=new Bin(p,valid?r:Double.NaN);if(pending==null)pending=b;else pending.merge(b);if(pending.count>=span){bins.add(pending);pending=null;}if(bins.size()>=240){ArrayList<Bin> merged=new ArrayList<>();for(int i=0;i<bins.size();i+=2){Bin a=bins.get(i);a.merge(bins.get(i+1));merged.add(a);}bins.clear();bins.addAll(merged);span*=2;}}
 ArrayList<Bin> all(){ArrayList<Bin> a=new ArrayList<>(bins);if(pending!=null)a.add(pending);return a;}
}