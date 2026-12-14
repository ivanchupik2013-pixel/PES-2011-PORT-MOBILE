package com.zudix.pes2012demo;

import android.app.Activity;
import android.os.Bundle;
import android.content.pm.ActivityInfo;
import android.graphics.*;
import android.view.*;

public class MainActivity extends Activity {
    public void onCreate(Bundle b) {
        super.onCreate(b);
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE);
        getWindow().getDecorView().setSystemUiVisibility(5894 | 1024 | 512);
        setContentView(new Game());
    }

    class Game extends View {
        Paint p = new Paint(3);
        int page = 0, selected = 0;
        float px = .48f, py = .67f, bx = .50f, by = .59f;
        float joyX = 0, joyY = 0;
        String action = "READY", club = "REAL MADRID";
        final String[] clubs = {"REAL MADRID", "BARCELONA", "MAN UNITED", "AC MILAN"};
        Game() { super(MainActivity.this); setLayerType(View.LAYER_TYPE_SOFTWARE, null); }

        void text(Canvas c, String s, float x, float y, float size, int color) {
            p.setColor(color); p.setTextSize(size);
            p.setTypeface(Typeface.create("sans-serif-condensed", Typeface.BOLD));
            p.setStyle(Paint.Style.FILL); c.drawText(s, x, y, p);
        }
        void rect(Canvas c, float l,float t,float r,float b,int color,float rad) {
            p.setColor(color); p.setStyle(Paint.Style.FILL); c.drawRoundRect(l,t,r,b,rad,rad,p);
        }
        void xbox(Canvas c, String letter, float x,float y,float radius,int color) {
            p.setColor(0xff07111c); c.drawCircle(x,y,radius+4,p);
            p.setColor(color); c.drawCircle(x,y,radius,p);
            text(c,letter,x-radius*.34f,y+radius*.36f,radius*.95f,Color.WHITE);
        }
        protected void onDraw(Canvas c) {
            float w=getWidth(), h=getHeight();
            c.drawColor(0xff07111c);
            if(page==0) {
                text(c,"PES 2012",w*.07f,h*.23f,h*.15f,Color.WHITE);
                text(c,"MOBILE • FAN DEMO",w*.075f,h*.30f,h*.045f,0xff55dfff);
                rect(c,w*.08f,h*.40f,w*.43f,h*.56f,0xff12618a,14); text(c,"MATCH",w*.16f,h*.50f,h*.07f,Color.WHITE);
                rect(c,w*.08f,h*.61f,w*.43f,h*.77f,0xff173957,14); text(c,"TEAMS",w*.16f,h*.71f,h*.07f,Color.WHITE);
                text(c,"XBOX CONTROLLER LAYOUT",w*.57f,h*.65f,h*.045f,0xffc7d9e8);
                text(c,"A  B  X  Y   •   LB  RB  LT  RT",w*.57f,h*.73f,h*.04f,0xff55dfff);
            } else if(page==1) {
                text(c,"SELECT TEAM",w*.08f,h*.22f,h*.09f,Color.WHITE);
                for(int i=0;i<clubs.length;i++){float x=w*.08f+(i%2)*w*.43f,y=h*.35f+(i/2)*h*.23f;rect(c,x,y,x+w*.35f,y+h*.15f,i==selected?0xff087da8:0xff18334d,12);text(c,clubs[i],x+15,y+h*.095f,h*.045f,Color.WHITE);}
                text(c,"TAP A CLUB  •  START MATCH",w*.08f,h*.88f,h*.04f,0xff9fc4dc);
            } else {
                // Top scoreboard
                rect(c,w*.37f,h*.025f,w*.63f,h*.12f,0xdd07111c,10);
                text(c,"HOME  0  -  0  AWAY",w*.405f,h*.095f,h*.045f,Color.WHITE);
                // Pitch
                p.setShader(new LinearGradient(0,h*.15f,0,h,0xff218451,0xff12623d,Shader.TileMode.CLAMP));
                c.drawRoundRect(w*.20f,h*.15f,w*.80f,h*.96f,8,8,p); p.setShader(null);
                p.setColor(0xffd5f1df);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(3);
                c.drawRect(w*.22f,h*.17f,w*.78f,h*.94f,p);c.drawLine(w*.22f,h*.55f,w*.78f,h*.55f,p);
                c.drawCircle(w*.5f,h*.55f,h*.09f,p);c.drawRect(w*.37f,h*.17f,w*.63f,h*.31f,p);c.drawRect(w*.37f,h*.80f,w*.63f,h*.94f,p);p.setStyle(Paint.Style.FILL);
                // players and ball
                p.setColor(0xfff5f7fb);c.drawCircle(w*px,h*py,14,p);
                p.setColor(0xffe6c342);c.drawCircle(w*.43f,h*.38f,13,p);c.drawCircle(w*.57f,h*.42f,13,p);
                p.setColor(0xffd64b4b);c.drawCircle(w*.48f,h*.29f,13,p);c.drawCircle(w*.61f,h*.32f,13,p);
                p.setColor(Color.WHITE);c.drawCircle(w*bx,h*by,7,p);
                text(c,action,w*.025f,h*.20f,h*.045f,0xff8ee5ff);
                // left analogue stick
                p.setColor(0x99506070);c.drawCircle(w*.105f,h*.72f,58,p);
                p.setColor(0xffd8e5ee);c.drawCircle(w*(.105f+joyX*.045f),h*(.72f+joyY*.045f),23,p);
                // Xbox face buttons
                float ax=w*.89f, ay=h*.69f, r=Math.min(w*.027f,h*.075f);
                xbox(c,"Y",ax,ay-r*1.35f,r,0xffd6b52e);
                xbox(c,"X",ax-r*1.35f,ay,r,0xff2879c7);
                xbox(c,"B",ax+r*1.35f,ay,r,0xffbd3d45);
                xbox(c,"A",ax,ay+r*1.35f,r,0xff31965a);
                // shoulder buttons
                rect(c,w*.72f,h*.17f,w*.80f,h*.26f,0xff263e55,9);text(c,"LB",w*.745f,h*.235f,h*.045f,Color.WHITE);
                rect(c,w*.82f,h*.17f,w*.90f,h*.26f,0xff263e55,9);text(c,"RB",w*.845f,h*.235f,h*.045f,Color.WHITE);
                rect(c,w*.72f,h*.29f,w*.80f,h*.37f,0xff263e55,9);text(c,"LT",w*.745f,h*.345f,h*.04f,Color.WHITE);
                rect(c,w*.82f,h*.29f,w*.90f,h*.37f,0xff263e55,9);text(c,"RT",w*.845f,h*.345f,h*.04f,Color.WHITE);
                text(c,"BACK",w*.025f,h*.95f,h*.04f,Color.WHITE);
            }
        }
        public boolean onTouchEvent(MotionEvent e) {
            float x=e.getX(),y=e.getY(),w=getWidth(),h=getHeight();
            if(page==2 && (e.getAction()==MotionEvent.ACTION_MOVE || e.getAction()==MotionEvent.ACTION_DOWN) && x<w*.23f && y>h*.48f) {
                joyX=Math.max(-1,Math.min(1,(x/w-.105f)*8));
                joyY=Math.max(-1,Math.min(1,(y/h-.72f)*6));
                px=Math.max(.25f,Math.min(.75f,px+joyX*.012f));
                py=Math.max(.19f,Math.min(.92f,py+joyY*.012f));
                invalidate(); return true;
            }
            if(e.getAction()==MotionEvent.ACTION_UP) {
                if(page==0){if(y>h*.38f&&y<h*.58f)page=2;else if(y>h*.59f&&y<h*.80f)page=1;}
                else if(page==1){if(y>h*.34f&&y<h*.80f){int col=x>w*.48f?1:0,row=y>h*.58f?1:0;selected=row*2+col;club=clubs[selected];page=2;action="KICK OFF";}}
                else {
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