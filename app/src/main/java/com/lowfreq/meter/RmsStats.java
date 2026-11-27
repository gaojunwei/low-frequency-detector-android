package com.lowfreq.meter;
import java.util.*;
final class RmsStats {
 final TreeMap<Integer,Integer> hist=new TreeMap<>(); final ArrayDeque<Double> trend=new ArrayDeque<>(); int n,moves; double sum;
 double quantile(double q){if(n==0)return Double.NaN;int target=Math.max(1,(int)Math.ceil(n*q)),k=0;for(Map.Entry<Integer,Integer> e:hist.entrySet()){k+=e.getValue();if(k>=target)return e.getKey()/10000.0;}return Double.NaN;}
 boolean add(double x){double med=quantile(.5);boolean move=x>=.5||(n>=10&&x>Math.max(.05,med*5));if(move)moves++;int bin=(int)Math.min(1000000,Math.round(x*10000));hist.merge(bin,1,Integer::sum);n++;sum+=x;trend.add(x);if(trend.size()>300)trend.removeFirst();return move;}
 String describe(){return n==0?"暂无有效振动数据":String.format(Locale.CHINA,"平均 %.5f · 中位数 %.5f · P95 %.5f m/s²\n疑似动作窗口 %d / %d（未剔除）",sum/n,quantile(.5),quantile(.95),moves,n);}
 double[] trend(){double[] a=new double[trend.size()];int i=0;for(double v:trend)a[i++]=v;return a;}
 static double band(double[][] x,double rate,int lo,int hi){if(rate*.4<hi||x[0].length<20)return Double.NaN;int n=x[0].length;double duration=n/rate,energy=0,windowEnergy=0;for(int j=0;j<n;j++){double w=.5-.5*Math.cos(2*Math.PI*j/(n-1));windowEnergy+=w*w;}for(int k=Math.max(1,(int)Math.ceil(lo*duration));k<hi*duration;k++){for(double[] axis:x){double amp=Monitor.power(axis,k/duration,rate);energy+=amp*amp*n/(8*windowEnergy);}}return Math.sqrt(energy);}
}