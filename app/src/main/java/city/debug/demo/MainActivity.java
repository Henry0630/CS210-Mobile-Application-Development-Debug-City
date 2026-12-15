package city.debug.demo;

import android.app.Activity;
import android.content.*;
import android.graphics.*;
import android.os.*;
import android.view.*;
import android.media.AudioAttributes;
import android.media.SoundPool;
import java.util.*;
import static city.debug.demo.Jobs.*;
import static java.lang.Math.*;

public final class MainActivity extends Activity {
    City game;
    @Override public void onCreate(Bundle b){
        super.onCreate(b);
        if(Build.VERSION.SDK_INT>=28){
            WindowManager.LayoutParams p=getWindow().getAttributes();
            p.layoutInDisplayCutoutMode=WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
            getWindow().setAttributes(p);
        }
        hideBars();
        game=new City(this);
        setContentView(game);
        if(Build.VERSION.SDK_INT>=33)getOnBackInvokedDispatcher().registerOnBackInvokedCallback(0,this::back);
    }
    void hideBars(){getWindow().getDecorView().setSystemUiVisibility(5894);}
    @Override public void onWindowFocusChanged(boolean focus){super.onWindowFocusChanged(focus);if(focus)hideBars();}
    void back(){if(!game.back())finish();}
    @Override public void onBackPressed(){back();}
    @Override protected void onPause(){game.save();super.onPause();}
    @Override protected void onDestroy(){game.audio.release();super.onDestroy();}
}

final class IntentPacket implements Packet {
    final Intent intent=new Intent();
    public void put(String k,String v){intent.putExtra(k,v);}
    public String get(String k){return intent.getStringExtra(k);}
}

final class City extends View {
    final District district;
    final Notebook notes;
    final Street street=new Street();
    final Sprites art=new Sprites();
    final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
    final Typeface bold=Typeface.create("sans-serif-medium",Typeface.BOLD);
    final SharedPreferences prefs;
    final SoundPool audio=new SoundPool.Builder().setMaxStreams(3)
        .setAudioAttributes(new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build()).build();
    final int tap,clear,ok,oops,horn;
    boolean sound;
    void play(int id){if(sound)audio.play(id,.45f,.45f,1,0,1);}
    static final int NAVY=0xff132d42, DARK=0xff0c2134, PAPER=0xfffff8e6, WHITE=0xfffffefd,
        MINT=0xff6bf2c5, GOLD=0xffffca55, CORAL=0xffff8065, SEA=0xff147666,
        BLUE=0xff21435a, SUB=0xffafd1db, INK=0xff425969, RED=0xffb43830;
    static final int FREE=0,TALK=1,KIOSK=2,IDE=3,MENU=4,REPORT=5,RESET=6,RECEIPT=7;
    static final float[] XS={159,236,520,600}, STATION={376,720};
    static final String[] SHOP={"晴日咖啡","风铃速递"}, PEOPLE={"店长 · 小晴","站长 · 小铃"};
    Cafe cafe=new Cafe();
    Delivery delivery=new Delivery();
    Job job(int n){return n==0?cafe:delivery;}
    Job current(){return job(active);}
    Job parked;
    void practice(){
        parked=current();
        if(active==0)cafe=new Cafe();else delivery=new Delivery();
        current().accepted=true;choice=-1;mode=KIOSK;
    }
    void endPractice(){
        if(parked==null)return;
        if(active==0)cafe=(Cafe)parked;else delivery=(Delivery)parked;
        parked=null;mode=FREE;district.resume();
    }
    int active,mode,face,auto=-1,choice=-1,selection=-1,grab=-1,tracing;
    int[] draft;
    Run sim;
    IntentPacket packet;
    String key;
    boolean hint,walk,stick,held,changed;
    float x=268,y=217,tx=x,ty=y,camX,camY,scale=1,W=480,H=270,clock,phase,
        fingerX,fingerY,startX,startY,joyX,joyY,bannerLeft,route=-1,courier,burst;
    long last;
    final float[] traffic=new float[8];
    final Traffic road=new Traffic(this);
    Canvas g;
    String banner="";
    final ArrayList<Hit> hits=new ArrayList<>();
    static final class Hit {
        float x,y,r,b;
        Runnable action;
        boolean has(float a,float d){return a>=x&&a<=r&&d>=y&&d<=b;}
    }
    void hit(float x,float y,float w,float h,Runnable a){
        Hit q=new Hit();q.x=x;q.y=y;q.r=x+w;q.b=y+h;q.action=a;hits.add(q);
    }
    City(Context c){
        super(c);
        prefs=c.getSharedPreferences("shift1",0);
        district=new District(this);
        notes=new Notebook(this);road.reset();horn=audio.load(c,R.raw.horn,1);
        sound=prefs.getBoolean("sound",true);
        tap=audio.load(c,R.raw.tap,1);clear=audio.load(c,R.raw.clear,1);
        ok=audio.load(c,R.raw.ok,1);oops=audio.load(c,R.raw.oops,1);
        restore();district.resume();
        setFocusable(true);
        setKeepScreenOn(true);
    }
    void save(){
        // While a parcel is moving retain the last completed checkpoint.
        if(route>=0||parked!=null)return;
        SharedPreferences.Editor e=prefs.edit().putFloat("x",x).putFloat("y",y).putInt("active",active);
        for(int i=0;i<2;i++){
            Job j=job(i);
            e.putBoolean("a"+i,j.accepted).putBoolean("f"+i,j.fault).putBoolean("p"+i,j.patched).putBoolean("t"+i,j.tested)
              .putInt("pass"+i,j.passed).putInt("in"+i,j.input).putString("out"+i,j.output).putInt("tries"+i,j.tries);
        }
        for(int i=0;i<3;i++)e.putInt("code"+i,cafe.order[i]);
        e.putString("item",cafe.item).putString("drink",cafe.drink).putString("bi",cafe.beforeItem)
         .putString("bd",cafe.beforeDrink).putBoolean("fresh",cafe.fresh).putString("key",delivery.key).apply();
    }
    void restore(){
        x=tx=prefs.getFloat("x",268);y=ty=prefs.getFloat("y",217);active=prefs.getInt("active",0);
        for(int i=0;i<2;i++){
            Job j=job(i);j.accepted=prefs.getBoolean("a"+i,false);j.fault=prefs.getBoolean("f"+i,false);
            j.patched=prefs.getBoolean("p"+i,false);j.tested=prefs.getBoolean("t"+i,false);j.passed=prefs.getInt("pass"+i,0);
            j.input=prefs.getInt("in"+i,-1);j.output=prefs.getString("out"+i,null);j.tries=prefs.getInt("tries"+i,0);
        }
        for(int i=0;i<3;i++)cafe.order[i]=prefs.getInt("code"+i,cafe.order[i]);
        cafe.item=prefs.getString("item","白水");cafe.drink=prefs.getString("drink","白水");
        cafe.beforeItem=prefs.getString("bi","白水");cafe.beforeDrink=prefs.getString("bd","白水");
        cafe.fresh=prefs.getBoolean("fresh",false);delivery.key=prefs.getString("key","addr");
        if(current().done())active=1-active;
    }
    void replay(){
        district.reset();road.reset();notes.reset();
        cafe=new Cafe();delivery=new Delivery();active=0;x=tx=268;y=ty=217;face=0;
        mode=FREE;auto=-1;burst=0;bannerLeft=0;clock=0;save();
    }
    float clamp(float a,float lo,float hi){return max(lo,min(a,hi));}
    int total(){return (cafe.done()?1:0)+(delivery.done()?1:0);}
    int goal(){return active*2+(current().accepted?1:0);}
    int near(){
        int best=-1;double dist=53;
        for(int i=0;i<4;i++){
            double d=hypot(x-XS[i],y-193);
            if(d<dist){best=i;dist=d;}
        }
        return best;
    }
    void go(int target){
        if(!job(target/2).done())district.track(target/2*2);
        if(target%2==1&&!job(target/2).accepted){target--;message("先找有叹号的居民聊聊");}
        auto=target;tx=XS[target]+(target%2==0?25:-25);ty=209;
    }
    void reach(int i){
        if(i>=10){district.arrive(i);return;}
        if(i>=4){
            int stop=i-4;auto=-1;face=3;
            boolean got=(delivery.passed&(1<<stop))!=0;
            message(STOPS[stop]+"  ·  "+(got?(stop==0?"新书到啦，正在上架！":"收到花种了，谢谢！"):
                stop==0?"新书还没到，快去问问速递站。":"等了一上午，花种还在路上。"));
            return;
        }
        if(i%2==1&&!job(i/2).accepted){go(i);return;}
        active=i/2;if(!current().done())district.track(2*active);auto=-1;tx=x;ty=y;face=(x<XS[i]?2:1);
        mode=i%2==0||current().done()?TALK:KIOSK;
        choice=-1;bannerLeft=0;
    }
    void message(String s){banner=s;bannerLeft=2.6f;}
    void tick(float dt){
        road.drive(dt);clock+=dt;bannerLeft-=dt;burst=max(0,burst-dt);
        walk=false;
        if(route>=0){
            route+=dt;
            int stop=delivery.stop();
            float dest=stop<0?555:STATION[stop];
            courier=574+clamp(route/1.7f,0,1)*(dest-574);
            if(route>2.25f){
                route=-1;
                delivery.arrive(abs(courier-376)<2?0:abs(courier-720)<2?1:-1);
                finishTest();
            }
        }else if(mode==FREE&&!road.stunned()){
            if(stick){tx=x+joyX*100;ty=y+joyY*100;}
            float dx=tx-x,dy=ty-y;
            float dist=(float)hypot(dx,dy);
            if(dist>0.1f){
                float k=min(1,dt*(auto>=0?min(260,115+dist*.55f):100)/dist);
                face=abs(dx)>abs(dy)?(dx<0?1:2):(dy<0?3:0);
                x=clamp(x+dx*k,32,1168);y=clamp(y+dy*k,182,345);
                walk=true;phase+=dt*14;
            }else if(auto>=0)reach(auto);
            if(stick){tx=x;ty=y;}
        }
        road.check();
        float focus=(route<0&&mode!=RECEIPT)?x:0.4f*x+0.6f*courier;
        camX=round(clamp(focus-W/2+13,0,max(0,1200-W)));
        boolean talking=mode==TALK||mode==REPORT||mode==District.CHAT||mode==District.WIN;
        camY=round(clamp(y-(talking&&y<250?144:169),0,max(0,430-H)));
    }
    void finishTest(){
        play(current().done()?clear:current().matches()?ok:oops);
        save();
        if(current().done()){mode=REPORT;burst=2.2f;}
        else mode=active==0?KIOSK:RECEIPT;
    }
    void test(){
        if(choice<0){message(active==0?"先选一杯饮品":"请点地图上的目的地");return;}
        if(active==0){
            cafe.order(choice);choice=-1;finishTest();
        }else{
            save();delivery.dispatch(new IntentPacket(),choice);route=0;courier=574;mode=FREE;
        }
    }
    void edit(){
        if(!current().fault){go(goal());return;}
        mode=IDE;hint=false;selection=-1;changed=false;
        draft=cafe.order.clone();key=delivery.key;
        resetTrace();bannerLeft=0;notes.first(2*active);
    }
    void resetTrace(){
        tracing=0;
        if(active==0)sim=cafe.replay();
        else {packet=new IntentPacket();delivery.pack(packet,delivery.input);}
    }
    void swap(int a,int b){
        int v=draft[a];draft[a]=draft[b];draft[b]=v;selection=-1;changed=true;resetTrace();
    }
    void map(int i){key=KEYS[i];changed=true;selection=-1;resetTrace();}
    void install(){
        if(active==0)cafe.install(draft);else delivery.install(key);
        if(parked!=null){choice=-1;mode=KIOSK;return;}
        save();mode=FREE;message("已部署 · 点亮起的设备，换两种输入实测");
    }
    boolean back(){
        if(notes.back())return true;
        if(route>=0)return true;
        if(parked!=null){
            if(mode==IDE){mode=KIOSK;choice=-1;}else endPractice();
            return true;
        }
        if(mode==FREE)return false;
        if(mode==District.WORK){
            if(district.help)district.help=false;
            else {mode=District.LAB;district.da=district.f.a;district.db=district.f.b;}
            return true;
        }
        if(mode==TALK && current().done() && total()<2)active=1-active;
        if(mode==RESET)mode=MENU;
        else if(mode==REPORT)nextJob();
        else mode=FREE;
        if(mode==FREE)district.resume();
        return true;
    }
    void nextJob(){district.resume();save();district.board();}


    // Coordinates are in logical pixels. Text is rendered at native screen resolution.
    void fill(float x,float y,float w,float h,int color){
        p.setColor(color);g.drawRect(x,y,x+w,y+h,p);
    }
    void rect(float x,float y,float w,float h,float radius,int color){
        p.setColor(color);g.drawRoundRect(x,y,x+w,y+h,radius,radius,p);
    }
    void dot(float x,float y,float r,int color){p.setColor(color);g.drawCircle(x,y,r,p);}
    void line(float a,float b,float c,float d,float width,int color){
        p.setColor(color);p.setStrokeWidth(width);g.drawLine(a,b,c,d,p);
    }
    void text(String s,float x,float y,float size,int color){label(s,x,y,size,color,false,false);}
    void center(String s,float x,float y,float size,int color){label(s,x,y,size,color,true,true);}
    void label(String s,float x,float y,float size,int color,boolean heavy,boolean centered){
        p.setTypeface(heavy?bold:Typeface.DEFAULT);p.setTextSize(size);
        p.setColor(color);p.setFakeBoldText(false);
        g.drawText(s,centered?x-p.measureText(s)/2:x,y-(p.ascent()+p.descent())/2,p);
        p.setFakeBoldText(false);
    }
    void mono(String s,float x,float y,float size,int color){
        p.setTypeface(Typeface.MONOSPACE);p.setTextSize(size);p.setColor(color);
        g.drawText(s,x,y-(p.ascent()+p.descent())/2,p);
    }
    void plate(float x,float y,float w,float h,int color){
        rect(x,y+2,w,h,6,0x55071a2e);rect(x,y,w,h,6,color);
    }
    void button(float x,float y,float w,float h,String s,int color,Runnable a){
        rect(x,y+2,w,h,5,0x60091522);rect(x,y,w,h,5,color);
        center(s,x+w/2,y+h/2,min(11,(w-5)/max(1,s.length())),color==BLUE||color==NAVY||color==SEA?WHITE:NAVY);
        hit(x,y,w,h,a);
    }
    void world(){
        g.save();g.translate(-camX,-camY);
        boolean coffeeOpen=cafe.done()||parked instanceof Cafe;
        boolean depotOpen=delivery.done()||parked instanceof Delivery;
        street.draw(g,clock,coffeeOpen,depotOpen,district.mask);
        for(int i=0;i<(delivery.done()?8:5);i++){
            boolean right=i%2==0;
            float xx=traffic[i]-120;
            if(!right)xx=1200-xx;
            float yy=right?300:259;
            if(xx>camX-45&&xx<camX+W+45)
                art.car(g,xx,yy,i%4,right);
        }
        if(!stick&&walk&&auto<0){
            dot(tx,ty,6,0x99132d42);dot(tx,ty,4,MINT);dot(tx,ty,2,NAVY);
        }
        art.machine(g,236,191,false,coffeeOpen,clock);
        art.machine(g,600,191,true,depotOpen,clock);
        art.person(g,159,195,1,0,0);
        art.person(g,520,195,2,0,0);
        if(coffeeOpen){
            art.person(g,263,201,4,1,0);art.person(g,286,205,6,1,0);
        }
        if(depotOpen){
            art.person(g,628,202,10,1,0);art.person(g,652,200,5,1,0);
        }
        for(int i=0;i<(9+district.count());i++){
            boolean right=i%2==0;
            float xx=(clock*(15+i%4*3)+i*137+55)%1280-40;
            if(!right)xx=1200-xx;
            float yy=i%3==0||i==5?227+i%4*2:329+i%3*2;

            if(xx>camX-14&&xx<camX+W+14&&hypot(xx-x,yy-y)>22)
                art.person(g,xx,yy,3+i%7,right?2:1,clock*9+i);
        }
        district.street();street.foreground(g);
        if(route>=0||mode==RECEIPT){
            float progress=mode==RECEIPT?2.25f:route;
            float yy=221-(delivery.stop()<0?8:clamp((progress-1.55f)*60,0,34));
            art.person(g,courier,yy,10,progress>=1.7f?3:courier<574?1:2,progress>=1.7f?0:clock*13);
            if(delivery.stop()<0)pin(courier,yy-43,"?",GOLD);
            else if(progress>=1.7f){
                boolean ok=delivery.stop()==delivery.input;
                pin(courier,yy-43,ok?"签收":"错送",ok?MINT:CORAL);
            }else{
                rect(courier-9,yy-52,18,15,2,NAVY);
                fill(courier-7,yy-50,14,11,GOLD);fill(courier-2,yy-50,4,5,PAPER);
            }
        }
        dot(x,y-1,10,0x8834daff);
        g.save();g.translate(0,-road.lift());
        art.person(g,x,y,0,face,walk?phase:0);
        float tip=y-40+(float)sin(clock*4)*1.5f;
        for(int i=0;i<5;i++)fill(x-5+i,tip+i,10-i*2,1.2f,NAVY);
        for(int i=0;i<3;i++)fill(x-3+i,tip+i,6-i*2,1.1f,MINT);
        g.restore();
        if(mode==FREE&&route<0)for(int i=0;i<4;i++){
            Job j=job(i/2);
            if(j.done())continue;
            if(i%2==0&&!j.accepted&&district.target!=i){
                rect(XS[i]-8,149,16,10,3,NAVY);
                for(int k=-1;k<=1;k++)dot(XS[i]+k*4,154,1,PAPER);
            }else if((i%2==1)==j.accepted)pin(XS[i],149+(float)sin(4*clock+i)*2,i%2==0?"!":i==1?"点单":"寄件",i%2==0?GOLD:MINT);
        }
        road.draw();
        for(int i=0;i<14;i++){
            float u=(i*179+clock*11)%1200,v=75+(i*47+clock*8)%285;
            fill(u+(float)sin(v/6)*3,v,2,1,0xbaffffa3);
        }
        g.restore();
    }
    void pin(float x,float y,String s,int color){
        float w=s.length()>1?31:18;
        rect(x-w/2-1,y-10,w+2,20,5,NAVY);rect(x-w/2,y-9,w,18,4,color);
        fill(x-2,y+9,4,3,NAVY);center(s,x,y,s.length()>1?9:13,NAVY);
    }
    String objective(){
        Job j=current();
        int goal=district.target;
        if(goal==9)return "三章完成 · 自由探索";
        if(!district.north(goal))return district.joined(goal)?"点此操作 · "+District.devices[goal]:"找"+District.actors[goal]+"接单";
        if(!j.accepted)return active==0?"找咖啡店长了解故障":"找速递站长了解故障";
        if(!j.fault)return active==0?"操作点单机，检查厨房小票":"操作寄件柜，观察配送员";
        if(!j.patched || j.tested&&!j.matches())return "打开终端排查故障";
        return (active==0?"换饮品实测":"换地址实测")+"  "+j.count()+" / 2";
    }
    void hud(){
        float a=12,b=H-40;
        plate(a,9,116,35,NAVY);
        rect(a+6,15,24,23,4,GOLD);
        center("图鉴",a+18,26,9,NAVY);
        hit(a,9,116,35,notes::archive);
        label("DEBUG CITY",a+36,19,9,MINT,true,false);
        text("青禾街  ·  "+district.count()+" / 9",a+36,33,9.5f,WHITE);
        if(route<0)button(133,9,66,35,"章节地图",GOLD,district::board);
        button(W-57,9,45,34,"街区",NAVY,()->mode=MENU);
        if(route>=0){
            plate(W/2-120,b-1,240,31,NAVY);
            center("发往 "+STOPS[delivery.input]+"   /   读取 "+value(delivery.output),W/2,b+14,11,MINT);
            return;
        }
        float r=W-235;
        plate(r,9,173,35,NAVY);
        label(district.target==9?"青禾街   /   全线恢复":"第"+(district.target/3+1)+"章   /   "+District.places[district.target],r+9,19,9,GOLD,true,false);
        text(objective(),r+9,33,9.4f,WHITE);
        center("›",r+161,26,17,MINT);
        hit(r,9,173,35,()->{
            if(!district.north(district.target))district.travel(district.target);
            else if(current().fault&&(!current().patched||current().tested&&!current().matches()))edit();
            else go(goal());
        });
        float cx=53,cy=H-49;
        dot(cx,cy,36,0x55172c41);dot(cx,cy,33,0x80ffffff);dot(cx,cy,31,0x64172c41);
        for(int i=0;i<4;i++){
            g.save();g.rotate(i*90,cx,cy);
            line(cx-4,cy-22,cx,cy-26,1.7f,PAPER);line(cx,cy-26,cx+4,cy-22,1.7f,PAPER);g.restore();
        }
        dot(cx+joyX*18,cy+joyY*18,14,NAVY);dot(cx+joyX*18,cy+joyY*18,12,MINT);
        int n=near();
        if(district.target!=9&&!district.north(district.target)){
            int t=district.target;
            button(W-105,H-49,92,35,district.joined(t)?District.devices[t]:"找居民",GOLD,()->district.travel(t));
        }else if(district.target!=9){
            if(current().accepted){
                button(W-105,H-49,92,35,active==0?"点单机":"寄件柜",GOLD,()->go(goal()));
            }else if(n>=0&&!job(n/2).done()&&(n%2==0||job(n/2).accepted)){
                String s=n%2==0?"对话":n==1?"点单机":"寄件柜";
                button(W-105,H-49,92,35,s,GOLD,()->reach(n));
            }else button(W-105,H-49,92,35,XS[goal()]<x?"‹  前往目标":"前往目标  ›",GOLD,()->go(goal()));
            button(W-175,H-49,64,35,"终端",NAVY,()->{
                if(!current().fault)message("还没有故障日志 · 请先接单并操作设备");
                else edit();
            });
        }
        if(!cafe.accepted&&!delivery.accepted&&district.target==0&&clock<18){
            float mid=(W-82)/2;
            float width=min(184,W-272);
            plate(mid-width/2,H-38,width,24,0xed132d42);
            center("点地面移动 · 点「!」找居民接单",mid,H-26,10,WHITE);
        }
    }

    String value(String x){return x==null?"null":x;}
    void talk(){
        int n=active;
        Job j=current();
        plate(0,133,414,106,PAPER);
        rect(10,144,61,84,6,n==0?0xffffda92:0xffabe2cd);
        g.save();g.translate(41,218);g.scale(2,2);art.person(g,0,0,n+1,0,0);g.restore();
        label(PEOPLE[n],82,151,12,SEA,true,false);
        text(SHOP[n],193,151,9,INK);
        button(267,136,139,26,"学 · "+Lessons.title[n*2],SEA,()->notes.open(n*2));
        String a=n==0?"升级后我明明点了拿铁，厨房却看见上一杯。":"客人写了地址，配送员却收不到，站里都堆满了。";
        String b=n==0?"帮我在右边的点单机试试，看看厨房收到了什么。":"能在右边寄件柜发一单，看看地址在哪丢了吗？";
        if(j.done()){a="谢谢你，今天终于能正常营业了！";b=n==0?"下次来，我请你喝一杯。":"看，配送员已经出发啦。";}
        label(a,82,172,11.5f,NAVY,true,false);text(j.done()?b:Lessons.intro[n*2],82,189,11,INK);
        button(82,201,97,28,"回街上",NAVY,this::back);
        if(j.done())button(235,201,166,28,"再练习 · 保留进度",GOLD,this::practice);
        else button(235,201,166,28,j.accepted?"带我去设备":"接下委托",GOLD,()->{
            boolean old=j.accepted;
            j.accepted=true;mode=FREE;save();
            if(old)go(goal());else message(n==0?"已接单 · 点「点单」操作机器":"已接单 · 点「寄件」操作寄件柜");
        });
    }
    void head(String title,String caption){
        plate(0,0,414,244,NAVY);
        dot(15,19,4,MINT);label(title,26,19,12,WHITE,true,false);
        district.fit(parked!=null?"练习模式 · 不影响进度":caption,mode==Notebook.LINE?228:190,19,112,9.5f,SUB);
        button(367,5,41,26,"返回",BLUE,this::back);
        if(mode==KIOSK||mode==IDE||mode==District.LAB||mode==District.WORK){
            int n=mode==KIOSK||mode==IDE?active*2:district.id;
            button(306,5,55,26,"学原理",SEA,()->notes.open(n));
        }
    }
    void cup(float x,float y,int i){
        int coffee=new int[]{0xffbe7346,0xff72ab58,0xff914f41}[i];
        fill(x-10,y-11,20,20,NAVY);fill(x-8,y+9,16,3,NAVY);
        fill(x-8,y-10,16,18,WHITE);fill(x-7,y+8,14,2,WHITE);
        fill(x-8,y-6,16,12,coffee);fill(x-12,y-12,24,5,NAVY);
        fill(x-10,y-11,20,2,WHITE);fill(x-7,y-14,14,2,NAVY);
        dot(x,y,3.8f,PAPER);fill(x-1,y-2,2,4,coffee);
    }
    void building(float x,float y,int i){
        int roof=i==0?0xff248c92:0xffd16868;
        fill(x-18,y-10,36,24,NAVY);fill(x-16,y-8,32,20,WHITE);
        fill(x-20,y-12,40,7,roof);fill(x-17,y-15,34,3,roof);
        for(int k=-18;k<18;k+=7)fill(x+k,y-12,3,7,PAPER);
        fill(x-13,y-2,10,10,BLUE);fill(x+3,y-2,10,14,roof);
        if(i==1){dot(x-11,y+7,5,0xff6aba66);dot(x-14,y+4,3,CORAL);dot(x-8,y+2,3,GOLD);}
        else for(int k=0;k<3;k++)fill(x-12+k*3,y,2,6,k==0?GOLD:MINT);
    }
    void kiosk(){
        boolean coffee=active==0;
        Job j=current();
        head(SHOP[active]+(coffee?"   /   点单机":"   /   寄件柜"),coffee?"现场  ·  选择饮品":"现场  ·  点选目的地");
        rect(8,38,233,197,6,PAPER);
        label(coffee?"今天想喝什么？":"这一单要送到哪里？",19,56,12,NAVY,true,false);
        if(coffee){
            for(int i=0;i<3;i++){
                int k=i;float a=17+73*i;
                rect(a,74,67,79,5,choice==i?SEA:0xffe8dbc3);
                rect(a+2,76,63,75,4,choice==i?0xffacf3d7:WHITE);
                cup(a+33,105,i);center(DRINKS[i],a+33,135,11,NAVY);
                if((cafe.passed&(1<<i))!=0)center("✓",a+55,85,11,SEA);
                hit(a,74,67,79,()->choice=k);
            }
        }else{
            rect(17,71,215,86,5,0xffabe1c3);
            fill(17,127,215,8,WHITE);fill(115,71,10,86,WHITE);
            for(int i=0;i<2;i++){
                float a=67+i*115;int k=i;
                if(choice==i)dot(a,102,26,GOLD);
                building(a,101,i);
                rect(a-35,126,70,22,4,choice==i?SEA:NAVY);
                center(STOPS[i]+((j.passed&(1<<i))==0?"":" ✓"),a,137,10,WHITE);
                hit(a-47,72,94,85,()->choice=k);
            }
        }
        text(choice<0?"等待选择…":"已选择   /   "+j.options()[choice],20,173,11,INK);
        button(17,190,215,35,coffee?"下单，发送到厨房":"发件，查看实际路线",choice<0?0xffcfddda:GOLD,this::test);
        rect(249,38,157,197,5,BLUE);
        label(coffee?"厨房小票":"寄件记录",260,55,12,WHITE,true,false);
        text("＃"+j.tries,366,55,9,SUB);
        if(j.input<0){
            center(coffee?"厨房还没收到订单":"等待首次发件",327,107,11,SUB);
            center("先复现居民遇到的故障",327,133,10,MINT);
        }else{
            rect(257,70,141,92,3,WHITE);
            for(int i=0;i<14;i++)dot(263+i*10,162,2,BLUE);
            text(coffee?"顾客选择":"填写地址",265,85,10,INK);
            label(j.options()[j.input],325,85,11,NAVY,true,false);
            text(coffee?"厨房收到":"实际读到",265,108,10,INK);
            label(value(j.output),325,108,11,j.matches()?SEA:RED,true,false);
            line(265,122,390,122,1,0xffcbdcd9);
            center(j.matches()?"一致 · 已送达":coffee&&j.options()[j.input].equals(j.output)?"同名，仍是旧值":"不一致 · 追踪日志",327,140,10,j.matches()?SEA:RED);
        }
        center(j.patched?(coffee?"不同饮品":"不同地址")+"   "+j.count()+" / 2":"现场验收 · 两种输入",327,179,10,j.count()>0?MINT:WHITE);
        if(j.fault)button(257,193,141,31,"打开调试终端",MINT,this::edit);
        else center("故障复现后可调试",327,208,10,SUB);
    }
    void receipt(){
        plate(0,155,414,84,NAVY);
        label(delivery.matches()?"包裹已送达":"配送异常",14,172,12,delivery.matches()?MINT:CORAL,true,false);
        text("目标   "+STOPS[delivery.input]+"     /     "+(delivery.stop()<0?"无法识别 "+value(delivery.output):"送到 "+delivery.output),112,172,10,WHITE);
        text("地址验收  "+delivery.count()+" / 2",14,210,11,SUB);
        button(104,193,71,32,"回街上",BLUE,this::back);
        button(181,193,105,32,"再寄一单",GOLD,()->{choice=-1;mode=KIOSK;});
        button(292,193,108,32,"打开终端",MINT,this::edit);
    }
    void report(){
        plate(0,147,414,93,PAPER);
        rect(9,156,57,74,6,GOLD);
        g.save();g.translate(37,224);g.scale(1.9f,1.9f);art.person(g,0,0,active+1,0,0);g.restore();
        label(SHOP[active]+(parked==null?"恢复营业！":"练习通过！"),77,164,13,SEA,true,false);
        district.fit(Lessons.takeaway[active*2],77,184,324,11,NAVY);
        button(75,198,155,32,"图鉴 · "+Lessons.title[active*2],SEA,()->notes.open(active*2));
        if(parked!=null)button(247,198,156,32,"结束练习",GOLD,this::endPractice);
        else button(247,198,156,32,district.count()==9?"三章全部完成":"下一站 · "+Field.names[district.next()],GOLD,()->{
            district.resume();save();district.travel(district.next());
        });
        for(int i=0;i<48&&burst>0;i++)
            fill((i*73)%414,(i*53+clock*60)%145,4,2,i%3==0?MINT:i%3==1?GOLD:CORAL);
    }

    void terminal(){
        boolean cf=active==0;
        head("随身终端   /   "+(cf?"点单机":"寄件柜"),"CS210   L0"+(active+2)+"   /   Java");
        rect(8,36,398,24,4,DARK);
        Job j=current();
        text("日志 #"+j.tries,15,48,9.6f,SUB);
        text((cf?"点单  ":"目标  ")+j.options()[j.input]+(cf?"    →    厨房  ":"    →    读到  ")+value(j.output),77,48,10.5f,j.matches()?MINT:CORAL);
        center(changed?"草稿":"现场版本",368,48,9,GOLD);
        if(cf)coffeeCode();else intentCode();
        button(9,204,53,31,hint?"收起":"提示",BLUE,()->hint=!hint);
        button(67,204,68,31,"还原",BLUE,()->{
            draft=cafe.order.clone();key=delivery.key;changed=false;selection=-1;resetTrace();
        });
        button(140,204,111,31,cf?(sim.step==3?"重新回放":"单步  "+sim.step+" / 3"):(tracing==2?"重新追踪":tracing==0?"追踪发送":"追踪接收"),GOLD,()->{
            if(cf){
                if(sim.step==3)resetTrace();
                else sim.next(draft);
            }else if(++tracing>2)resetTrace();
        });
        button(256,204,149,31,"部署并回到街上",MINT,this::install);
        if(grab>=0 && hypot(fingerX-startX,fingerY-startY)>5){
            float xx=clamp(fingerX-56,0,300);
            rect(xx,fingerY-22,110,23,4,GOLD);
            center(cf?VERBS[draft[grab]]:KEYS[grab],xx+55,fingerY-11,11,NAVY);
        }
    }
    void coffeeCode(){
        text("拖动排序或点两行互换   ·   点 ？ 读代码",11,73,10,WHITE);
        for(int i=0;i<3;i++){
            float a=86+i*36;
            int fg=selection==i?GOLD:sim.step==i+1?MINT:WHITE;
            rect(8,a,253,32,4,selection==i?0xff3b5362:BLUE);
            if(sim.step==i+1||selection==i)rect(8,a,3,32,1,fg);
            for(int k=0;k<3;k++)fill(16,a+11+k*4,9,1.3f,fg);
            mono(""+(i+1),32,a+16,10,SUB);
            mono(LINES[draft[i]],42,a+16,9.9f,fg);
            int token=draft[i];
            button(233,a+1,27,29,"?",SEA,()->notes.explain(0,token));
        }
        rect(268,67,138,125,5,DARK);
        label(hint?"调试提示":"回放 · 变量",278,80,10,GOLD,true,false);
        if(hint){
            String[] s={"先从菜单读取选项，","再把它转换成文本。","send 会立刻发出当时","的 drink，之后再改","变量也来不及了。"};
            for(int i=0;i<s.length;i++)text(s[i],278,100+18*i,10,WHITE);
        }else{
            String[] a={"menu","item","drink","厨房"},v={sim.selected,sim.item,sim.drink,sim.sent==null?"—":sim.sent};
            for(int i=0;i<4;i++){
                text(a[i],278,100+i*19,10.5f,SUB);
                label(v[i],340,100+i*19,11,i==3&&sim.sent!=null&&!sim.freshSent?CORAL:WHITE,true,false);
            }
            center(sim.step==0?"等待单步执行":"已执行 · "+VERBS[draft[sim.step-1]],337,179,9.5f,MINT);
        }
    }
    void intentCode(){
        text("发出数据包   /   Intent",10,74,10.5f,tracing==1?GOLD:WHITE);
        text("接收端   /   CourierActivity",214,74,10.5f,tracing==2?GOLD:WHITE);
        int match=-1;
        for(int i=0;i<3;i++){
            float a=86+i*36;
            boolean picked=selection==i||key.equals(KEYS[i]);
            if(key.equals(KEYS[i]))match=i;
            rect(8,a,157,32,4,picked?SEA:BLUE);
            mono(KEYS[i],16,a+16,11,picked?WHITE:MINT);
            text(packet.get(KEYS[i]),90,a+16,10,WHITE);
            dot(165,a+16,4,picked?GOLD:SUB);
        }
        if(match>=0){
            line(165,102+match*36,208,139,2.5f,MINT);
            float t=clock*1.4f%1;
            dot(165+t*43,(1-t)*(102+match*36)+139*t,3,GOLD);
        }else for(int i=0;i<4;i++)fill(182+i*7,138,4,2,CORAL);
        rect(209,86,197,106,4,DARK);
        mono("intent.getStringExtra(",218,100,11,WHITE);
        rect(216,118,181,39,4,match<0?0xff703e44:SEA);
        dot(209,139,5,GOLD);mono("\""+key+"\" );",227,138,13,WHITE);
        String read=packet.get(key);
        text(tracing==2?"收到  →  "+value(read):tracing==1?"已发送   ·   3 个字段":"拖左侧键到这里",219,175,10.5f,tracing==2&&read==null?CORAL:MINT);
        button(355,157,45,30,"讲解",BLUE,()->notes.explain(2,Arrays.asList(KEYS).indexOf(key)+1));
        if(hint){
            rect(7,35,400,26,4,GOLD);
            center("把存放本次地址的键拖到接收端。两端键名要完全一致。",207,48,10,NAVY);
        }else if(tracing==1){
            rect(7,35,400,26,4,BLUE);
            mono("intent.putExtra(\"address\", dest);",16,48,11,MINT);
            text("dest = "+STOPS[delivery.input],283,48,10,WHITE);
        }
    }
    void menu(){
        head("青禾街   /   工程师手册","DEBUG CITY    ·    01");
        button(286,5,73,26,sound?"音效 开":"音效 关",sound?MINT:BLUE,()->{
            sound=!sound;prefs.edit().putBoolean("sound",sound).apply();
            if(sound)play(tap);
        });
        if(mode==RESET){
            center("重新开始今天的工作？",207,86,15,WHITE);
            center("三章九份委托的修复记录都会清空。",207,119,11,SUB);
            button(56,161,140,38,"继续当前进度",BLUE,()->mode=MENU);
            button(218,161,140,38,"确认重玩",GOLD,this::replay);
            return;
        }
        text("点击居民对话，或从地图步行前往。修好后记得换输入实测。",14,52,10.6f,WHITE);
        for(int i=0;i<3;i++){
            int chapter=i;float yy=69+i*40;int repaired=0;
            for(int k=0;k<3;k++)if(district.done(i*3+k))repaired++;
            rect(9,yy,396,35,5,BLUE);
            label("第"+(i+1)+"章   "+District.chapters[i],20,yy+17,11,WHITE,true,false);
            text("已恢复   "+repaired+" / 3",148,yy+17,11,MINT);
            button(309,yy+2,90,30,"查看委托",GOLD,()->{district.board();district.page=chapter;});
        }
        button(10,196,148,33,"章节地图  ·  全部委托",MINT,district::board);
        button(165,196,149,33,"知识图鉴",GOLD,notes::archive);
        button(322,196,82,33,"重玩",BLUE,()->mode=RESET);
    }
    float ox,oy;
    @Override protected void onDraw(Canvas c){
        super.onDraw(c);g=c;
        long now=System.nanoTime();
        float dt=last==0?0:min(.07f,(now-last)*1e-9f);last=now;
        scale=min(getHeight()/270f,getWidth()/446f);
        W=getWidth()/scale;H=getHeight()/scale;
        ox=(W-414)/2;oy=(H-244)/2;
        tick(dt);hits.clear();
        // Keep the speaker and the object visible on either side of the road.
        if((mode==District.CHAT||mode==District.WIN)&&district.south(district.id))oy= -118;
        g.save();g.scale(scale,scale);g.drawColor(NAVY);
        world();
        if(mode==FREE)hud();
        else {
            if(mode!=REPORT&&mode!=RECEIPT)fill(0,0,W,H,mode==TALK||mode==District.CHAT||mode==District.WIN?0x35102030:0x88102030);
            g.save();g.translate(ox,oy);
            switch(mode){
                case Notebook.BASICS:case Notebook.INDEX:case Notebook.LESSON:case Notebook.LINE:notes.draw();break;
                case District.CHAT:district.chat();break;
                case District.WORK:district.workshop.draw();break;
                case District.BOARD:district.drawBoard();break;
                case District.LAB:district.drawLab();break;
                case District.WIN:district.win();break;
                case TALK:talk();break;
                case KIOSK:kiosk();break;
                case IDE:terminal();break;
                case REPORT:report();break;
                case RECEIPT:receipt();break;
                case MENU:case RESET:menu();break;
            }
            g.restore();
        }
        if(bannerLeft>0){
            float v=mode==FREE?52:108;
            plate(W/2-134,v,268,26,NAVY);center(banner,W/2,v+13,min(10.5f,254f/max(1,banner.length())),MINT);
        }
        g.restore();
        postInvalidateOnAnimation();
    }
    void steer(float px,float py){
        float dx=px-53,dy=py-(H-49),len=(float)max(18,hypot(dx,dy));
        joyX=dx/len;joyY=dy/len;
    }
    int row(float u,float v){
        return u>=8&&u<=(active==0?231:172)&&v>=85&&v<193?(int)((v-85)/36):-1;
    }
    int downMode;
    @Override public boolean onTouchEvent(MotionEvent e){
        if(route>=0)return true;
        float u=e.getX()/scale,v=e.getY()/scale;
        if(mode!=FREE){u-=ox;v-=oy;}
        fingerX=u;fingerY=v;
        switch(e.getActionMasked()){
            case MotionEvent.ACTION_DOWN:
                held=true;downMode=mode;startX=u;startY=v;grab=-1;
                if(mode==FREE&&hypot(u-53,v-H+49)<45){
                    stick=true;auto=-1;steer(u,v);
                }else if(mode==IDE)grab=row(u,v);
                else if(mode==District.WORK)district.workshop.down(u,v);
                return true;
            case MotionEvent.ACTION_MOVE:
                if(stick)steer(u,v);return true;
            case MotionEvent.ACTION_CANCEL:
                stick=held=false;grab=-1;joyX=joyY=0;return true;
            case MotionEvent.ACTION_UP:
                if(stick){stick=held=false;joyX=joyY=0;return true;}
                if(!held||mode!=downMode)return true;
                held=false;
                if(mode==District.WORK&&district.workshop.up(u,v))return true;
                if(mode==IDE&&grab>=0){
                    play(tap);int a=grab,b=row(u,v);grab=-1;
                    if(active==0){
                        if(b>=0&&a!=b){
                            int delta=b>a?1:-1;
                            for(int k=a;k!=b;k+=delta)swap(k,k+delta);
                        }
                        else if(a==b){
                            if(selection>=0)swap(selection,a);else selection=a;
                        }
                    }else if(u>=194&&v>=80&&v<196||b==a)map(a);
                    return true;
                }
                for(int i=hits.size()-1;i>=0;i--){
                    Hit h=hits.get(i);
                    if(h.has(u,v)&&h.has(startX,startY)){
                        play(tap);h.action.run();return true;
                    }
                }
                if(mode==FREE){
                    float xx=u+camX,yy=v+camY;
                    for(int i=0;i<4;i++)if(abs(xx-XS[i])<=23&&yy>130&&yy<202){
                        go(i);return true;
                    }
                    if(yy>70&&yy<168){
                        for(int i=0;i<2;i++){
                            if(abs(xx-STATION[i])<68){
                                auto=4+i;tx=STATION[i];ty=202;return true;
                            }
                            if(abs(xx-(i==0?190:552))<77){go(i*2);return true;}
                        }
                    }
                    auto=-1;tx=clamp(xx,32,1168);ty=clamp(yy,182,345);
                }
                return true;
            default:return true;
        }
    }
}
