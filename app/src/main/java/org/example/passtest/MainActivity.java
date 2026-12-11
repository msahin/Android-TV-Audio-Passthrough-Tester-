package org.example.passtest;
import android.app.Activity;
import android.os.Bundle;
import android.os.Build;
import android.content.*;
import android.media.*;
import android.widget.*;
import android.util.Log;
import java.util.Arrays;
public class MainActivity extends Activity {
 TextView report; Button run; String result="";
 final AudioAttributes attrs=new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_MEDIA).setContentType(AudioAttributes.CONTENT_TYPE_MOVIE).build();
 @Override public void onCreate(Bundle b){super.onCreate(b); LinearLayout root=new LinearLayout(this); root.setOrientation(1); root.setPadding(24,24,24,24); run=new Button(this);run.setText("Run audio capability tests");root.addView(run); Button copy=new Button(this);copy.setText("Copy report");root.addView(copy); ScrollView scroll=new ScrollView(this);report=new TextView(this);report.setTextSize(16);report.setText("Connect eARC, stop other players, then run.");scroll.addView(report);root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));setContentView(root);run.requestFocus();run.setOnClickListener(v->{run.setEnabled(false);new Thread(()->{String s;try{s=test();}catch(Exception e){s=e.toString();}final String out=s;runOnUiThread(()->{result=out;report.setText(out);run.setEnabled(true);});}).start();});copy.setOnClickListener(v->{((android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE)).setPrimaryClip(ClipData.newPlainText("Audio report",result));});}
 void line(StringBuilder b,String s){b.append(s).append('\n');Log.i("PassTest",s);}
 String test(){StringBuilder b=new StringBuilder();AudioManager am=(AudioManager)getSystemService(AUDIO_SERVICE);line(b,Build.MODEL+" SDK "+Build.VERSION.SDK_INT);for(AudioDeviceInfo d:am.getDevices(AudioManager.GET_DEVICES_OUTPUTS)){line(b,"Device "+d.getType()+" "+d.getProductName()+" enc="+Arrays.toString(d.getEncodings())+" rates="+Arrays.toString(d.getSampleRates())+" channels="+Arrays.toString(d.getChannelCounts()));}
 int[] enc={2,5,6,7,8,13,14};String[] names={"PCM16","AC3","EAC3","DTS","DTS-HD","IEC61937","TrueHD"};int[] masks={AudioFormat.CHANNEL_OUT_STEREO,AudioFormat.CHANNEL_OUT_5POINT1,AudioFormat.CHANNEL_OUT_7POINT1_SURROUND};int[] rates={48000,96000,192000};for(int i=0;i<enc.length;i++)for(int rate:rates)for(int mask:masks){String prefix=names[i]+" "+rate+"Hz "+Integer.bitCount(mask)+"ch";AudioTrack t=null;try{AudioFormat f=new AudioFormat.Builder().setEncoding(enc[i]).setSampleRate(rate).setChannelMask(mask).build();boolean direct=AudioTrack.isDirectPlaybackSupported(f,attrs);int support=Build.VERSION.SDK_INT>=33?AudioManager.getDirectPlaybackSupport(f,attrs):-1;int min=AudioTrack.getMinBufferSize(rate,mask,enc[i]);String info=prefix+" direct="+direct+" flags="+support+" min="+min;try{t=new AudioTrack.Builder().setAudioAttributes(attrs).setAudioFormat(f).setTransferMode(AudioTrack.MODE_STREAM).setBufferSizeInBytes(Math.max(65536,min)).build();info+=" init="+(t.getState()==AudioTrack.STATE_INITIALIZED);}catch(Exception e){info+=" init error="+e.getClass().getSimpleName()+": "+e.getMessage();}line(b,info);}catch(Exception e){line(b,prefix+" error="+e);}finally{if(t!=null)t.release();}}line(b,"No audio payload sent. Initialization does not prove passthrough.");return b.toString();}
}
