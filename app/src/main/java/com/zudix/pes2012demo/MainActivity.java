package com.zudix.pes2012demo;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.database.Cursor;
import android.net.Uri;
import android.provider.OpenableColumns;
import android.graphics.*;
import android.view.*;
import android.widget.Toast;
import java.io.*;

public class MainActivity extends Activity {
    static final int PICK_GAME = 701;
    String importedName = "No game file selected";
    String importStatus = "Choose a PES file to import";
    public void onCreate(Bundle b) {
        super.onCreate(b);
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE);
        getWindow().getDecorView().setSystemUiVisibility(5894 | 1024 | 512);
        setContentView(new Game());
    }
    void chooseGameFile() {
        Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        i.addCategory(Intent.CATEGORY_OPENABLE);
        i.setType("*/*");
        i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
        startActivityForResult(i, PICK_GAME);
    }
    String displayName(Uri uri) {
        Cursor c = getContentResolver().query(uri, null, null, null, null);
        if (c != null) {
            try { if (c.moveToFirst()) { int n=c.getColumnIndex(OpenableColumns.DISPLAY_NAME); if(n>=0) return c.getString(n); } }
            finally { c.close(); }
        }
        return "selected_game_file";
    }
    @Override protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if(requestCode == PICK_GAME && resultCode == RESULT_OK && data != null && data.getData() != null) {
            Uri uri=data.getData();
            String name=displayName(uri);
            try {
                File dir=new File(getFilesDir(),"imported_games");
                if(!dir.exists()) dir.mkdirs();
                String safe=name.replaceAll("[^a-zA-Z0-9._-]", "_");
                File out=new File(dir,safe);
                InputStream in=getContentResolver().openInputStream(uri);
                FileOutputStream os=new FileOutputStream(out);
                byte[] buf=new byte[1024*1024]; int n;
                while((n=in.read(buf))>0) os.write(buf,0,n);
                in.close(); os.flush(); os.close();
                importedName=name;
                importStatus="Imported ("+(out.length()/1048576)+" MB)";
                Toast.makeText(this,"File imported: "+name,Toast.LENGTH_LONG).show();
            } catch(Exception ex) {
                importStatus="Import failed: "+ex.getClass().getSimpleName();
                Toast.makeText(this,importStatus,Toast.LENGTH_LONG).show();
            }
            if(gameView!=null) gameView.invalidate();
        }
    }
    Game gameView;
    class Game extends View {
        Paint p = new Paint(3);
        int page=0, selected=0;
        float px=.48f, py=.67f, bx=.50f, by=.59f, joyX=0, joyY=0;
        String action="READY";
        final String[] clubs={"REAL MADRID","BARCELONA","MAN UNITED","AC MILAN"};
        Game(){super(MainActivity.this);gameView=this;setLayerType(View.LAYER_TYPE_SOFTWARE,null);}
        void text(Canvas c,String s,float x,float y,float size,int color){
            p.setColor(color);p.setTextSize(size);p.setTypeface(Typeface.create("sans-serif-condensed",Typeface.BOLD));p.setStyle(Paint.Style.FILL);c.drawText(s,x,y,p);
        }
        void rect(Canvas c,float l,float t,float r,float b,int color,float rad){
            p.setColor(color);p.setStyle(Paint.Style.FILL);c.drawRoundRect(l,t,r,b,rad,rad,p);
        }
        void xbox(Canvas c,String letter,float x,float y,float radius,int color){
            p.setColor(0xff07111c);c.drawCircle(x,y,radius+4,p);p.setColor(color);c.drawCircle(x,y,radius,p);text(c,letter,x-radius*.34f,y+radius*.36f,radius*.95f,Color.WHITE);
        }
        protected void onDraw(Canvas c){
            float w=getWidth(),h=getHeight();c.drawColor(0xff07111c);
            if(page==0){
                text(c,"PES 2012",w*.07f,h*.20f,h*.15f,Color.WHITE);
                text(c,"MOBILE • FAN DEMO",w*.075f,h*.27f,h*.045f,0xff55dfff);
                rect(c,w*.08f,h*.35f,w*.43f,h*.49f,0xff12618a,14);text(c,"MATCH",w*.16f,h*.44f,h*.065f,Color.WHITE);
                rect(c,w*.08f,h*.53f,w*.43f,h*.67f,0xff173957,14);text(c,"TEAMS",w*.16f,h*.62f,h*.065f,Color.WHITE);
                rect(c,w*.08f,h*.71f,w*.43f,h*.85f,0xff24506a,14);text(c,"SETTINGS",w*.14f,h*.80f,h*.065f,Color.WHITE);
                text(c,"XBOX CONTROLS",w*.57f,h*.63f,h*.05f,0xffc7d9e8);
                text(c,"A  B  X  Y  •  LB RB LT RT",w*.57f,h*.72f,h*.04f,0xff55dfff);
            } else if(page==1){
                text(c,"SELECT TEAM",w*.08f,h*.22f,h*.09f,Color.WHITE);
                for(int i=0;i<clubs.length;i++){float x=w*.08f+(i%2)*w*.43f,y=h*.35f+(i/2)*h*.23f;rect(c,x,y,x+w*.35f,y+h*.15f,i==selected?0xff087da8:0xff18334d,12);text(c,clubs[i],x+15,y+h*.095f,h*.045f,Color.WHITE);}
                text(c,"TAP A CLUB  •  START MATCH",w*.08f,h*.88f,h*.04f,0xff9fc4dc);
                text(c,"BACK",w*.84f,h*.90f,h*.04f,Color.WHITE);
            } else if(page==3){
                text(c,"SETTINGS",w*.07f,h*.18f,h*.11f,Color.WHITE);
                text(c,"GAME FILE IMPORT",w*.08f,h*.34f,h*.055f,0xff55dfff);
                rect(c,w*.08f,h*.42f,w*.48f,h*.61f,0xff12618a,12);
                text(c,"CHOOSE PES FILE",w*.12f,h*.535f,h*.055f,Color.WHITE);
                text(c,"Selected: "+fit(importedName,38),w*.08f,h*.72f,h*.04f,0xffe6edf4);
                text(c,fit(importStatus,58),w*.08f,h*.81f,h*.035f,0xff9fc4dc);
                text(c,"BACK",w*.84f,h*.90f,h*.04f,Color.WHITE);
                text(c,"Supports file selection of ISO, CSO, BIN, IMG, ZIP and other formats.",w*.08f,h*.94f,h*.027f,0xff8099ad);
            } else {
                rect(c,w*.37f,h*.025f,w*.63f,h*.12f,0xdd07111c,10);text(c,"HOME  0  -  0  AWAY",w*.405f,h*.095f,h*.045f,Color.WHITE);
                p.setShader(new LinearGradient(0,h*.15f,0,h,0xff218451,0xff12623d,Shader.TileMode.CLAMP));c.drawRoundRect(w*.20f,h*.15f,w*.80f,h*.96f,8,8,p);p.setShader(null);
                p.setColor(0xffd5f1df);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(3);c.drawRect(w*.22f,h*.17f,w*.78f,h*.94f,p);c.drawLine(w*.22f,h*.55f,w*.78f,h*.55f,p);c.drawCircle(w*.5f,h*.55f,h*.09f,p);c.drawRect(w*.37f,h*.17f,w*.63f,h*.31f,p);c.drawRect(w*.37f,h*.80f,w*.63f,h*.94f,p);p.setStyle(Paint.Style.FILL);
                p.setColor(0xfff5f7fb);c.drawCircle(w*px,h*py,14,p);p.setColor(0xffe6c342);c.drawCircle(w*.43f,h*.38f,13,p);c.drawCircle(w*.57f,h*.42f,13,p);p.setColor(0xffd64b4b);c.drawCircle(w*.48f,h*.29f,13,p);c.drawCircle(w*.61f,h*.32f,13,p);p.setColor(Color.WHITE);c.drawCircle(w*bx,h*by,7,p);
                text(c,action,w*.025f,h*.20f,h*.045f,0xff8ee5ff);
                p.setColor(0x99506070);c.drawCircle(w*.105f,h*.72f,58,p);p.setColor(0xffd8e5ee);c.drawCircle(w*(.105f+joyX*.045f),h*(.72f+joyY*.045f),23,p);
                float ax=w*.89f,ay=h*.69f,r=Math.min(w*.027f,h*.075f);xbox(c,"Y",ax,ay-r*1.35f,r,0xffd6b52e);xbox(c,"X",ax-r*1.35f,ay,r,0xff2879c7);xbox(c,"B",ax+r*1.35f,ay,r,0xffbd3d45);xbox(c,"A",ax,ay+r*1.35f,r,0xff31965a);
                rect(c,w*.72f,h*.17f,w*.80f,h*.26f,0xff263e55,9);text(c,"LB",w*.745f,h*.235f,h*.045f,Color.WHITE);rect(c,w*.82f,h*.17f,w*.90f,h*.26f,0xff263e55,9);text(c,"RB",w*.845f,h*.235f,h*.045f,Color.WHITE);rect(c,w*.72f,h*.29f,w*.80f,h*.37f,0xff263e55,9);text(c,"LT",w*.745f,h*.345f,h*.04f,Color.WHITE);rect(c,w*.82f,h*.29f,w*.90f,h*.37f,0xff263e55,9);text(c,"RT",w*.845f,h*.345f,h*.04f,Color.WHITE);text(c,"BACK",w*.025f,h*.95f,h*.04f,Color.WHITE);
            }
        }
        String fit(String s,int max){return s.length()>max?s.substring(0,max-3)+"...":s;}
        public boolean onTouchEvent(MotionEvent e){
            float x=e.getX(),y=e.getY(),w=getWidth(),h=getHeight();
            if(page==4 && (e.getAction()==MotionEvent.ACTION_MOVE||e.getAction()==MotionEvent.ACTION_DOWN)&&x<w*.23f&&y>h*.48f){joyX=Math.max(-1,Math.min(1,(x/w-.105f)*8));joyY=Math.max(-1,Math.min(1,(y/h-.72f)*6));px=Math.max(.25f,Math.min(.75f,px+joyX*.012f));py=Math.max(.19f,Math.min(.92f,py+joyY*.012f));invalidate();return true;}
            if(e.getAction()==MotionEvent.ACTION_UP){
                if(page==0){if(y>h*.34f&&y<h*.50f)page=4;else if(y>h*.52f&&y<h*.69f)page=1;else if(y>h*.70f&&y<h*.88f)page=3;}
                else if(page==1){if(y>h*.34f&&y<h*.80f){int col=x>w*.48f?1:0,row=y>h*.58f?1:0;selected=row*2+col;page=4;action="KICK OFF";}else if(y>h*.84f)page=0;}
                else if(page==3){if(y>h*.38f&&y<h*.66f)chooseGameFile();else if(y>h*.84f){page=0;}}
                else if(page==4){
                    if(x<w*.15f&&y>h*.88f){page=0;joyX=joyY=0;}
                    else if(x>w*.82f&&y>h*.55f){float ax=w*.89f,ay=h*.69f,r=Math.min(w*.027f,h*.075f);if(y<ay-r*.55f)action="THROUGH PASS (Y)";else if(x<ax-r*.6f)action="CROSS (X)";else if(x>ax+r*.6f)action="SHOOT (B)";else action="PASS (A)";bx=Math.max(.25f,Math.min(.75f,px+.05f));by=Math.max(.19f,py-.08f);}
                    else if(x>w*.70f&&y<h*.40f){if(y<h*.27f)action=x<w*.81f?"SWITCH PLAYER (LB)":"SKILL MOVE (RB)";else action=x<w*.81f?"PROTECT BALL (LT)":"SPRINT (RT)";}
                }
                joyX=joyY=0;invalidate();
            }
            return true;
        }
    }
}