package com.lowfreq.meter;
import java.util.*;
final class NoiseType {
 final double[] sums=new double[4]; int valid,total; double maxRms;
 static final String[] LABEL={"极低频信号特征","低频噪声为主","中频噪声为主","较高频噪声为主"};
 double[] add(double[] x,int fs){int n=1;while(n<x.length)n<<=1;double[] re=new double[n],im=new double[n];double mean=0,ss=0;for(double v:x)mean+=v/x.length;for(int i=0;i<x.length;i++){double v=x[i]-mean;ss+=v*v;re[i]=v*(.5-.5*Math.cos(2*Math.PI*i/(x.length-1)));}double rms=Math.sqrt(ss/x.length);maxRms=Math.max(maxRms,rms);total++;
 for(int i=1,j=0;i<n;i++){int bit=n>>1;for(; (j&bit)!=0;bit>>=1)j^=bit;j^=bit;if(i<j){double t=re[i];re[i]=re[j];re[j]=t;}}
 for(int len=2;len<=n;len<<=1){double a=-2*Math.PI/len;for(int i=0;i<n;i+=len)for(int j=0;j<len/2;j++){int u=i+j,v=u+len/2;double c=Math.cos(a*j),s=Math.sin(a*j),r=re[v]*c-im[v]*s,m=re[v]*s+im[v]*c;re[v]=re[u]-r;im[v]=im[u]-m;re[u]+=r;im[u]+=m;}}
 double[] e=new double[4];for(int i=1;i<n/2;i++){double f=i*(double)fs/n;if(f<5||f>=3500)continue;int k=f<20?0:f<200?1:f<1000?2:3;e[k]+=re[i]*re[i]+im[i]*im[i];}double sum=0;for(double v:e)sum+=v;if(rms<0.0001||sum<=0){Arrays.fill(e,Double.NaN);return e;}valid++;for(int i=0;i<4;i++){sums[i]+=e[i];e[i]/=sum;}return e;}
 static final String HEARING_GUIDE="人耳听觉参考（健康年轻人典型范围，因人而异）：20–20000 Hz。低于20 Hz通常称次声；20–200 Hz为本App低频分类范围；200–1000 Hz为中频；1000–3500 Hz为较高频（本App分类）。3500–20000 Hz虽在人耳典型可听范围内，但本App未分析。低频听觉还取决于声压级，次声在足够强时也可能被感知。";
 double[] fractions(){double s=0;for(double v:sums)s+=v;double[] p=new double[4];for(int i=0;i<4;i++)p[i]=s>0?sums[i]/s:0;return p;}
 String type(){if(valid<10||valid*2<total)return "特征不明显 / 数据不足";double[] p=fractions();int k=0;for(int i=1;i<4;i++)if(p[i]>p[k])k=i;return p[k]>=.6?LABEL[k]:"混合频段噪声";}
 String describe(){double[] p=fractions();return String.format(Locale.CHINA,"噪声类型：%s\n频段能量占比（5–3500 Hz，非声压级）\n5–20 Hz %.1f%% · 20–200 Hz %.1f%%\n200–1000 Hz %.1f%% · 1000–3500 Hz %.1f%%\n有效分类窗口 %d / %d",type(),100*p[0],100*p[1],100*p[2],100*p[3],valid,total);}
}