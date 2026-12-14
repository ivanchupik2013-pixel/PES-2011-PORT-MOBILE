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
    String importedName = "Файл не выбран", importStatus = "Выберите файл PES для импорта";
    Game gameView;
    public void onCreate(Bundle b) {
        super.onCreate(b);
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE);
        getWindow().getDecorView().setSystemUiVisibility(5894 | 1024 | 512);
        gameView = new Game();
        setContentView(gameView);
    }
    void chooseGameFile() {
        Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        i.addCategory(Intent.CATEGORY_OPENABLE); i.setType("*/*");
        i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
        startActivityForResult(i, PICK_GAME);
    }
    String displayName(Uri uri) {
        Cursor c=getContentResolver().query(uri,null,null,null,null);
        if(c!=null){try{if(c.moveToFirst()){int n=c.getColumnIndex(OpenableColumns.DISPLAY_NAME);if(n>=0)return c.getString(n);}}finally{c.close();}}
        return "selected_game_file";
    }
    @Override protected void onActivityResult(int requestCode,int resultCode,Intent data){
        super.onActivityResult(requestCode,resultCode,data);
        if(requestCode==PICK_GAME&&resultCode==RESULT_OK&&data!=null&&data.getData()!=null){
            Uri uri=data.getData();String name=displayName(uri);
            try{
                File dir=new File(getFilesDir(),"imported_games");if(!dir.exists())dir.mkdirs();
                File out=new File(dir,name.replaceAll("[^a-zA-Z0-9._-]","_"));
                InputStream in=getContentResolver().openInputStream(uri);FileOutputStream os=new FileOutputStream(out);
                byte[] buf=new byte[65536];int n;while((n=in.read(buf))>0)os.write(buf,0,n);
                in.close();os.close();importedName=name;importStatus="Импортировано • "+(out.length()/1048576)+" МБ";
                Toast.makeText(this,"Импортирован: "+name,Toast.LENGTH_LONG).show();
            }catch(Exception ex){importStatus="Ошибка импорта: "+ex.getClass().getSimpleName();Toast.makeText(this,importStatus,Toast.LENGTH_LONG).show();}
            gameView.invalidate();
        }
    }
    class Game extends View {
        Paint p=new Paint(3); int page=0,selected=0;
        float px=.48f,py=.67f,bx=.50f,by=.59f,joyX=0,joyY=0;
        String action="ГОТОВ";
        final String[] clubs={"REAL MADRID","BARCELONA","MAN UNITED","AC MILAN"};
        Game(){super(MainActivity.this);setLayerType(View.LAYER_TYPE_SOFTWARE,null);}
        void text(Canvas c,String s,float x,float y,float size,int color){
            p.setShader(null);p.setColor(color);p.setTextSize(size);p.setTypeface(Typeface.create("sans-serif-condensed",Typeface.BOLD));p.setStyle(Paint.Style.FILL);c.drawText(s,x,y,p);
        }
        void panel(Canvas c,float l,float t,float r,float b,int color,float rad){
            p.setShader(null);p.setStyle(Paint.Style.FILL);p.setColor(0x66000000);c.drawRoundRect(l+4,t+5,r+4,b+5,rad,rad,p);
            p.setColor(color);c.drawRoundRect(l,t,r,b,rad,rad,p);
            p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(1.5f);p.setColor(0x667bdcff);c.drawRoundRect(l,t,r,b,rad,rad,p);p.setStyle(Paint.Style.FILL);
        }
        void pill(Canvas c,String label,float l,float t,float r,float b,boolean active){
            panel(c,l,t,r,b,active?0xff087da8:0xff142b40,12);
            text(c,label,l+22,(t+b)*.5f+(b-t)*.20f,(b-t)*.40f,Color.WHITE);
        }
        void xbox(Canvas c,String letter,float x,float y,float radius,int color){
            p.setShader(null);p.setStyle(Paint.Style.FILL);p.setColor(0xff020914);c.drawCircle(x,y,radius+6,p);
            p.setColor(0xff33485d);c.drawCircle(x,y,radius+3,p);p.setColor(color);c.drawCircle(x,y,radius,p);
            p.setColor(0x66ffffff);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(2);c.drawArc(x-radius+4,y-radius+4,x+radius-4,y+radius-4,205,115,false,p);p.setStyle(Paint.Style.FILL);
            p.setTextAlign(Paint.Align.CENTER);text(c,letter,x,y+radius*.34f,radius*.92f,Color.WHITE);p.setTextAlign(Paint.Align.LEFT);
        }
        void player(Canvas c,float x,float y,float radius,int shirt){
            p.setShader(null);p.setStyle(Paint.Style.FILL);p.setColor(0x55000000);c.drawOval(x-radius*.8f,y+radius*.7f,x+radius*.8f,y+radius*1.25f,p);
            p.setColor(0xfff0c7a2);c.drawCircle(x,y-radius*.55f,radius*.43f,p);
            p.setColor(shirt);Path body=new Path();body.moveTo(x-radius*.52f,y-radius*.15f);body.quadTo(x,y-radius*.48f,x+radius*.52f,y-radius*.15f);body.lineTo(x+radius*.38f,y+radius*.8f);body.lineTo(x-radius*.38f,y+radius*.8f);body.close();c.drawPath(body,p);
            p.setColor(0xff101820);c.drawLine(x-radius*.18f,y+radius*.75f,x-radius*.28f,y+radius*1.3f,p);c.drawLine(x+radius*.18f,y+radius*.75f,x+radius*.28f,y+radius*1.3f,p);
        }
        void avatar(Canvas c,float x,float y,float r){
            p.setColor(0xff0a1a2b);c.drawCircle(x,y,r+5,p);p.setColor(0xff16a4d5);c.drawCircle(x,y,r,p);
            p.setColor(0xfff0c7a2);c.drawCircle(x,y-r*.22f,r*.34f,p);
            p.setColor(0xff142538);c.drawArc(x-r*.36f,y-r*.62f,x+r*.36f,y-r*.02f,180,180,true,p);
            p.setColor(0xfff4f7fa);RectF shirt=new RectF(x-r*.48f,y+r*.08f,x+r*.48f,y+r*.88f);c.drawRoundRect(shirt,r*.22f,r*.22f,p);
            p.setColor(0xff16a4d5);c.drawRect(x-r*.10f,y+r*.08f,x+r*.10f,y+r*.85f,p);
        }
        protected void onDraw(Canvas c){
            float w=getWidth(),h=getHeight();c.drawColor(0xff07111c);
            if(page==0){
                p.setShader(new LinearGradient(0,0,w,h,0xff0b2035,0xff07111c,Shader.TileMode.CLAMP));c.drawRect(0,0,w,h,p);p.setShader(null);
                avatar(c,w*.77f,h*.40f,h*.20f);\n                text(c,"ЛИОНЕЛЬ МЕССИ",w*.66f,h*.64f,h*.045f,Color.WHITE);\n                text(c,"№10",w*.735f,h*.70f,h*.04f,0xffffd45a);
                text(c,"PES 2011",w*.075f,h*.22f,h*.16f,Color.WHITE);
                text(c,"МОБИЛЬНАЯ ВЕРСИЯ • ДЕМО",w*.08f,h*.30f,h*.035f,0xff61d8ff);
                pill(c,"НАЧАТЬ МАТЧ",w*.08f,h*.39f,w*.46f,h*.52f,true);
                pill(c,"ВЫБОР КОМАНД",w*.08f,h*.56f,w*.46f,h*.69f,false);
                pill(c,"НАСТРОЙКИ / ИМПОРТ",w*.08f,h*.73f,w*.46f,h*.86f,false);
                text(c,"СЕНСОРНОЕ УПРАВЛЕНИЕ",w*.62f,h*.72f,h*.035f,0xffa9c5d8);
                text(c,"РАСКЛАДКА XBOX",w*.62f,h*.78f,h*.045f,0xff61d8ff);
            }else if(page==1){
                text(c,"ВЫБЕРИ КОМАНДУ",w*.08f,h*.20f,h*.085f,Color.WHITE);
                for(int i=0;i<clubs.length;i++){float x=w*.08f+(i%2)*w*.43f,y=h*.32f+(i/2)*h*.25f;pill(c,clubs[i],x,y,x+w*.35f,y+h*.16f,i==selected);}
                text(c,"НАЖМИ НА КОМАНДУ, ЧТОБЫ НАЧАТЬ",w*.08f,h*.90f,h*.04f,0xff61d8ff);text(c,"НАЗАД",w*.84f,h*.90f,h*.04f,Color.WHITE);
            }else if(page==3){
                text(c,"НАСТРОЙКИ",w*.08f,h*.18f,h*.10f,Color.WHITE);text(c,"ИМПОРТ ФАЙЛА ИГРЫ",w*.08f,h*.32f,h*.045f,0xff61d8ff);
                pill(c,"ВЫБРАТЬ ФАЙЛ PES",w*.08f,h*.40f,w*.48f,h*.56f,true);
                text(c,"FILE: "+fit(importedName,38),w*.08f,h*.69f,h*.04f,Color.WHITE);
                text(c,fit(importStatus,58),w*.08f,h*.78f,h*.035f,0xff9fc4dc);
                text(c,"ISO • CSO • BIN • IMG • ZIP • ДРУГОЕ",w*.08f,h*.88f,h*.03f,0xff7897ad);text(c,"НАЗАД",w*.84f,h*.91f,h*.04f,Color.WHITE);
            }else{
                panel(c,w*.36f,h*.025f,w*.64f,h*.12f,0xee0a1a2b,12);text(c,"ХОЗЯЕВА  0 : 0  ГОСТИ",w*.405f,h*.095f,h*.045f,Color.WHITE);
                p.setShader(new LinearGradient(0,h*.15f,0,h,0xff258b50,0xff105b37,Shader.TileMode.CLAMP));c.drawRoundRect(w*.20f,h*.15f,w*.80f,h*.96f,10,10,p);p.setShader(null);
                p.setColor(0xffd5f1df);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(3);c.drawRect(w*.22f,h*.17f,w*.78f,h*.94f,p);c.drawLine(w*.22f,h*.55f,w*.78f,h*.55f,p);c.drawCircle(w*.5f,h*.55f,h*.09f,p);c.drawRect(w*.37f,h*.17f,w*.63f,h*.31f,p);c.drawRect(w*.37f,h*.80f,w*.63f,h*.94f,p);p.setStyle(Paint.Style.FILL);
                player(c,w*px,h*py,14,0xfff5f7fb);player(c,w*.43f,h*.38f,13,0xffe6c342);player(c,w*.57f,h*.42f,13,0xffe6c342);player(c,w*.48f,h*.29f,13,0xffd64b4b);player(c,w*.61f,h*.32f,13,0xffd64b4b);
                p.setColor(Color.WHITE);c.drawCircle(w*bx,h*by,7,p);text(c,action,w*.025f,h*.20f,h*.04f,0xff8ee5ff);
                p.setColor(0x99506070);c.drawCircle(w*.105f,h*.72f,62,p);p.setColor(0xffd8e5ee);c.drawCircle(w*(.105f+joyX*.045f),h*(.72f+joyY*.045f),25,p);
                float ax=w*.89f,ay=h*.70f,r=Math.min(w*.031f,h*.083f);
                xbox(c,"Y",ax,ay-r*1.45f,r,0xffd6b52e);xbox(c,"X",ax-r*1.45f,ay,r,0xff2879c7);xbox(c,"B",ax+r*1.45f,ay,r,0xffbd3d45);xbox(c,"A",ax,ay+r*1.45f,r,0xff31965a);
                pill(c,"LB",w*.70f,h*.16f,w*.79f,h*.25f,false);pill(c,"RB",w*.81f,h*.16f,w*.90f,h*.25f,false);
                pill(c,"LT",w*.70f,h*.28f,w*.79f,h*.37f,false);pill(c,"RT",w*.81f,h*.28f,w*.90f,h*.37f,false);
                text(c,"НАЗАД",w*.025f,h*.95f,h*.04f,Color.WHITE);
            }
        }
        String fit(String s,int max){return s.length()>max?s.substring(0,max-3)+"...":s;}
        public boolean onTouchEvent(MotionEvent e){
            float x=e.getX(),y=e.getY(),w=getWidth(),h=getHeight();
            if(page==4&&(e.getAction()==MotionEvent.ACTION_MOVE||e.getAction()==MotionEvent.ACTION_DOWN)&&x<w*.23f&&y>h*.48f){joyX=Math.max(-1,Math.min(1,(x/w-.105f)*8));joyY=Math.max(-1,Math.min(1,(y/h-.72f)*6));px=Math.max(.25f,Math.min(.75f,px+joyX*.012f));py=Math.max(.19f,Math.min(.92f,py+joyY*.012f));invalidate();return true;}
            if(e.getAction()==MotionEvent.ACTION_UP){
                if(page==0){if(y>h*.37f&&y<h*.54f)page=4;else if(y>h*.55f&&y<h*.70f)page=1;else if(y>h*.72f&&y<h*.88f)page=3;}
                else if(page==1){if(y>h*.30f&&y<h*.83f){int col=x>w*.48f?1:0,row=y>h*.57f?1:0;selected=row*2+col;page=4;action="НАЧАТЬ МАТЧ";}else if(y>h*.85f)page=0;}
                else if(page==3){if(y>h*.38f&&y<h*.60f)chooseGameFile();else if(y>h*.85f)page=0;}
                else if(page==4){
                    if(x<w*.15f&&y>h*.88f){page=0;joyX=joyY=0;}
                    else if(x>w*.80f&&y>h*.52f){float ax=w*.89f,ay=h*.70f,r=Math.min(w*.031f,h*.083f);if(y<ay-r*.55f)action="ПАС В РАЗРЕЗ (Y)";else if(x<ax-r*.6f)action="НАВЕС (X)";else if(x>ax+r*.6f)action="УДАР (B)";else action="ПАС (A)";bx=Math.max(.25f,Math.min(.75f,px+.05f));by=Math.max(.19f,py-.08f);}
                    else if(x>w*.68f&&y<h*.40f){if(y<h*.26f)action=x<w*.80f?"СМЕНА ИГРОКА (LB)":"ФИНТ (RB)";else action=x<w*.80f?"ПРИКРЫТЬ МЯЧ (LT)":"УСКОРЕНИЕ (RT)";}
                }
                joyX=joyY=0;invalidate();
            }return true;
        }
    }
}