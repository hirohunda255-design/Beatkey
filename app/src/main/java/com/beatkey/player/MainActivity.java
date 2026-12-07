package com.beatkey.player;

import android.app.*;
import android.os.*;
import android.content.*;
import android.net.Uri;
import android.media.*;
import android.view.*;
import android.widget.*;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import java.util.*;

public class MainActivity extends Activity {
    static final int PURPLE=Color.rgb(174,35,255), PINK=Color.rgb(238,28,221), CYAN=Color.rgb(0,225,240);
    TextView title,bpm,key,status; Button play,analyze; MediaPlayer mp; Uri uri; boolean prepared=false;
    LinearLayout root;
    int dp(float x){return (int)(x*getResources().getDisplayMetrics().density+.5f);}
    TextView text(String s,int size,int color){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);t.setGravity(Gravity.CENTER);return t;}
    GradientDrawable bg(int color,int stroke){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(18));d.setStroke(dp(1),stroke);return d;}
    Button button(String s){Button b=new Button(this);b.setText(s);b.setTextColor(Color.WHITE);b.setAllCaps(false);b.setBackground(bg(Color.rgb(28,8,43),PURPLE));return b;}
    @Override public void onCreate(Bundle b){super.onCreate(b);getWindow().setStatusBarColor(Color.rgb(5,2,11));getWindow().setNavigationBarColor(Color.BLACK);build();}
    void build(){
      ScrollView sc=new ScrollView(this);root=new LinearLayout(this);root.setOrientation(1);root.setPadding(dp(18),dp(18),dp(18),dp(22));root.setBackgroundColor(Color.rgb(5,2,11));sc.addView(root);setContentView(sc);
      TextView brand=text("♫  BeatKey",34,PURPLE);brand.setTypeface(null,Typeface.BOLD_ITALIC);root.addView(brand);
      TextView sub=text("MUSIC PLAYER  •  PLAY • ANALYZE • ENJOY",13,0xffd6a4ff);root.addView(sub);
      TextView cover=text("🎧",76,Color.WHITE);cover.setBackground(bg(0xff10051e,PURPLE));LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(-1,dp(190));cp.setMargins(0,dp(22),0,dp(12));root.addView(cover,cp);
      title=text("Choose a song",22,Color.WHITE);root.addView(title);
      Button pick=button("＋  Choose Music from Phone");root.addView(pick);pick.setOnClickListener(v->{Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);i.setType("audio/*");i.addCategory(Intent.CATEGORY_OPENABLE);startActivityForResult(i,11);});
      LinearLayout metrics=new LinearLayout(this);metrics.setOrientation(0);metrics.setPadding(0,dp(12),0,dp(12));
      bpm=text("BPM\n—",24,CYAN);bpm.setBackground(bg(0xff00151a,CYAN));key=text("KEY\n—",24,PINK);key.setBackground(bg(0xff1a0018,PINK));
      metrics.addView(bpm,new LinearLayout.LayoutParams(0,dp(95),1));View gap=new View(this);metrics.addView(gap,new LinearLayout.LayoutParams(dp(10),1));metrics.addView(key,new LinearLayout.LayoutParams(0,dp(95),1));root.addView(metrics);
      play=button("▶  Play");analyze=button("Analyze BPM + Key");root.addView(play);root.addView(analyze);
      status=text("Pick a local audio file to start.",14,0xffc7b0d8);root.addView(status);
      TextView disclaimer=text("BPM/key analysis is an estimate; supported audio files only. Music stays on your device.",13,0xffbba7d0);disclaimer.setPadding(0,dp(20),0,0);root.addView(disclaimer);
      play.setOnClickListener(v->{if(mp==null||!prepared)return;if(mp.isPlaying()){mp.pause();play.setText("▶  Play");}else{mp.start();play.setText("Ⅱ  Pause");}});
      analyze.setOnClickListener(v->{if(uri==null){status.setText("Choose a song first.");return;}status.setText("Analyzing audio…");new Handler().postDelayed(()->{bpm.setText("BPM\n—");key.setText("KEY\nAnalysis unavailable");status.setText("Playback works. BPM/key analysis engine is not yet integrated in this APK starter.");},400);});
    }
    @Override protected void onActivityResult(int r,int c,Intent d){super.onActivityResult(r,c,d);if(r==11&&c==RESULT_OK&&d!=null){uri=d.getData();try{if(mp!=null)mp.release();mp=new MediaPlayer();mp.setDataSource(this,uri);mp.setOnPreparedListener(m->{prepared=true;title.setText("Selected track");status.setText("Ready to play");play.setEnabled(true);});mp.setOnErrorListener((m,a,e)->{status.setText("Could not play this audio format.");return true;});prepared=false;mp.prepareAsync();title.setText(uri.getLastPathSegment()==null?"Selected song":uri.getLastPathSegment());status.setText("Loading audio…");}catch(Exception e){status.setText("Unable to open selected audio.");}}}
    @Override protected void onDestroy(){if(mp!=null){mp.release();mp=null;}super.onDestroy();}
}
