package com.zudix.pes2012demo;
import android.app.Activity;import android.os.Bundle;import android.view.*;import android.graphics.*;
public class MainActivity extends Activity {
 public void onCreate(Bundle b){super.onCreate(b);getWindow().getDecorView().setSystemUiVisibility(5894|1024|512);setContentView(new Game());}
 class Game extends View{
 Paint p=new Paint(3);int page=0;float dx=0,dy=0;
 Game(){super(MainActivity.this);}
 void t(Canvas c,String s,float x,float y,float z,int color){p.setColor(color);p.setTextSize(z);p.setTypeface(Typeface.create("sans-serif-condensed",1));c.drawText(s,x,y,p);}
 void btn(Canvas c,String s,float x,float y,float w,float h,int color){p.setColor(color);c.drawRoundRect(x,y,x+w,y+h,16,16,p);t(c,s,x+18,y+h*.63f,h*.3f,Color.WHITE);}
 protected void onDraw(Canvas c){float w=getWidth(),h=getHeight();c.drawColor(0xff07101e);p.setShader(new LinearGradient(0,0,w,h,0xff183c60,0xff060b15,Shader.TileMode.CLAMP));c.drawRect(0,0,w,h,p);p.setShader(null);t(c,"PES 2012",w*.06f,h*.17f,h*.12f,Color.WHITE);t(c,"MOBILE DEMO 0.1",w*.065f,h*.24f,h*.035f,0xff55dfff);
 if(page==0){btn(c,"QUICK MATCH",w*.07f,h*.37f,w*.37f,h*.13f,0xff087da8);btn(c,"TEAM SELECT",w*.07f,h*.54f,w*.37f,h*.13f,0xff173957);btn(c,"SETTINGS",w*.07f,h*.71f,w*.37f,h*.13f,0xff173957);t(c,"TOUCH CONTROL PROTOTYPE",w*.62f,h*.84f,h*.035f,0xffb7cde0);}
 if(page==1){t(c,"CHOOSE YOUR CLUB",w*.07f,h*.34f,h*.06f,Color.WHITE);String[] a={"REAL MADRID","BARCELONA","MAN UNITED","AC MILAN"};for(int i=0;i<4;i++)btn(c,a[i],w*.07f+(i%2)*w*.42f,h*.43f+(i/2)*h*.2f,w*.36f,h*.13f,0xff17466a);btn(c,"BACK",w*.07f,h*.85f,w*.2f,h*.1f,0xff39485c);}
 if(page==2){p.setColor(0xff176c43);c.drawRect(w*.23f,h*.13f,w*.77f,h*.95f,p);p.setColor(0xffe6f4e9);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(3);c.drawRect(w*.26f,h*.17f,w*.74f,h*.91f,p);c.drawLine(w*.26f,h*.54f,w*.74f,h*.54f,p);c.drawCircle(w*.5f,h*.54f,h*.09f,p);c.drawCircle(w*(.34f+dx*.2f),h*(.35f+dy*.3f),13,p);p.setStyle(Paint.Style.FILL);t(c,"DEMO MATCH",w*.03f,h*.09f,h*.04f,Color.WHITE);p.setColor(0x887dbbe5);c.drawCircle(w*.11f,h*.73f,55,p);p.setColor(Color.WHITE);c.drawCircle(w*.11f+dx*18,h*.73f+dy*18,18,p);String[] a={"PASS","SHOOT","CROSS","SPRINT"};for(int i=0;i<4;i++){float x=w*(.83f+(i%2)*.09f),y=h*(.62f+(i/2)*.18f);p.setColor(i==1?0xffb83d43:0xff15537b);c.drawCircle(x,y,34,p);t(c,a[i],x-22,y+5,13,Color.WHITE);}t(c,"BACK",w*.03f,h*.94f,22,Color.WHITE);}
 if(page==3){t(c,"SETTINGS",w*.07f,h*.38f,h*.07f,Color.WHITE);t(c,"Landscape • Touch controls enabled",w*.07f,h*.5f,h*.04f,0xffc5d8e9);btn(c,"BACK",w*.07f,h*.7f,w*.2f,h*.12f,0xff39485c);}
 }
 public boolean onTouchEvent(android.view.MotionEvent e){float x=e.getX(),y=e.getY(),w=getWidth(),h=getHeight();if(page==2&&e.getAction()!=1&&x<w*.22f){dx=Math.max(-1,Math.min(1,(x/w-.11f)*5));dy=Math.max(-1,Math.min(1,(y/h-.73f)*4));invalidate();return true;}if(e.getAction()==1){if(page==0){if(y>h*.35f&&y<h*.52f)page=2;else if(y<h*.7f&&y>h*.52f)page=1;else if(y>h*.7f)page=3;}else if(page==1){if(y>h*.84f)page=0;else page=2;}else if(page==3)page=0;else if(page==2&&x<w*.12f&&y>h*.88f)page=0;invalidate();}return true;}
 }
}