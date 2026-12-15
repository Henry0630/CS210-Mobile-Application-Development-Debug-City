package city.debug.demo;

import static city.debug.demo.City.*;
import static city.debug.demo.Field.*;
import static java.lang.Math.*;

/** Citizens, walking destinations and the shared repair workflow. */
final class District {
    final City c;
    static final int BOARD=8, LAB=9, WIN=10, CHAT=11, WORK=12;
    static final int[] stops={1,3,4,5,6,7,8};
    static final String[] chapters={"初到青禾","街边日常","市民中心"};
    static final String[] actors={"","学生 · 可可","","领跑员 · 阿川","乘客 · 林姨","店主 · 汐汐","办事员 · 乔安","值班员 · 老周","花艺师 · 小禾"};
    static final String[] requests={"","机器就在我左边，试试三排饮料吧。","","到起跑线用我的运动表，试试转屏和离开。","去站台调一下电子站牌，别漏了大字号。","进书店试试目录，帮我找到读者想看的书。","去大厅里用自助办事机，试试不同大小的屏幕。","来电站里看看，仪表应该显示每栋楼的用电量。","到花房里试试图鉴，店里的平板也要用。"};
    static final String[] thanks={"","青柠汽水到了，谢谢你！","","秒表不偷跑了，来和我们跑一圈吧！","现在能看清还有几分钟了。","读者终于能找到想看的书了！","预约和缴费都能用了。","三栋楼的读数都对上了。","图鉴好用了，送你一束兰花！"};
    static final String[] places={"咖啡店","街角售货机","速递站","河畔起跑线","公交站台","书店","市民大厅","社区电站","花房"};
    static final String[] devices={"","买饮料","","运动表","站牌","查书","办事","电表","图鉴"};
    static final int[] npc={159,104,520,158,446,340,873,1066,683};
    static final int[] site={236,70,600,200,485,376,907,1105,720};
    static final int[] skins={1,4,2,3,8,5,6,7,9};
    final Riverside riverside;
    Daily daily;
    Civic civic;
    final Workshop workshop;
    int id,page,mask,accepted,target,sample=-1,da,db;
    Field f;
    Result result;
    boolean help,practice;
    float vendTime;
    int bottle=-1;
    District(City city){
        c=city;mask=c.prefs.getInt("district",0)&506;
        accepted=c.prefs.getInt("joined",0);
        target=c.prefs.getInt("track",-1);
        riverside=new Riverside(this);
        workshop=new Workshop(this);
    }
    boolean done(int n){return n==0?c.cafe.done():n==2?c.delivery.done():(mask&(1<<n))!=0;}
    boolean joined(int n){return n==0?c.cafe.accepted:n==2?c.delivery.accepted:(accepted&(1<<n))!=0;}
    int count(){return c.total()+Integer.bitCount(mask);}
    int next(){int i=0;while(i<9&&done(i))i++;return i;}
    boolean north(int n){return n==0||n==2;}
    boolean south(int n){return n==3||n==4;}
    void track(int n){
        target=n;
        if(north(n))c.active=n/2;
        c.prefs.edit().putInt("track",target).apply();
    }
    void resume(){
        if(target<0||target>=9||done(target))track(next());
        else if(north(target))c.active=target/2;
    }
    void board(){
        c.auto=-1;c.tx=c.x;c.ty=c.y;c.bannerLeft=0;
        resume();page=min(target/3,2);c.mode=BOARD;
    }
    void drawBoard(){
        c.head("青禾街   /   委托地图","已修复    "+count()+" / 9");
        for(int k=0;k<3;k++){
            int j=k;
            c.button(9+133*k,38,128,29,"第"+(j+1)+"章  "+chapters[j],j==page?GOLD:BLUE,()->page=j);
        }
        for(int i=0;i<3;i++){
            int n=3*page+i,y=74+i*55;
            c.rect(9,y,396,50,5,BLUE);
            c.art.person(c.g,31,y+40,skins[n],0,0);
            c.label("0"+(n+1)+"   "+names[n]+"   /   "+titles[n],53,y+15,11.5f,WHITE,true,false);
            String loc=south(n)?"滨河步道":n==1?"咖啡店西侧":n==6||n==7?"东街":"北街";
            c.text(topic[n]+"   ·   "+loc+"   ·   "+(done(n)?"已恢复":joined(n)?"已接单":"找居民"),53,y+35,10,done(n)?MINT:SUB);
            c.button(320,y+8,76,33,done(n)?"拜访":"带路",done(n)?MINT:GOLD,()->travel(n));
        }
    }
    void travel(int n){
        if(n>=9){board();return;}
        if(!done(n))track(n);
        boolean device=joined(n)&&!done(n);
        if(north(n)){c.mode=FREE;c.bannerLeft=0;c.go(n+(device?1:0));}
        else walk(n,device);
    }
    void walk(int n,boolean device){
        if(!done(n))track(n);
        device=device&&joined(n)&&!done(n);
        c.mode=FREE;c.bannerLeft=0;c.auto=(device?20:10)+n;
        c.tx=device?site[n]+(n==1?-24:22):npc[n]+(n==1?24:21);
        if(south(n))c.tx=device?(n==3?249:541):npc[n]-23;
        c.ty=south(n)?343:211;
    }
    void street(){
        riverside.draw();
        for(int n:stops){
            int x=npc[n],y=south(n)?346:n==1?205:195;
            if(x<c.camX-90||x>c.camX+c.W+90)continue;
            c.art.person(c.g,x,y,skins[n],0,0);
            if(c.mode!=FREE||c.route>=0)continue;
            boolean active=target==n, work=joined(n)&&!done(n);
            float bob=(float)sin(c.clock*3+n)*1.5f;
            if(!done(n)&&!work){
                if(active)c.pin(x,y-47+bob,"!",GOLD);
                else {
                    c.rect(x-8,y-45+bob,16,10,3,NAVY);
                    c.fill(x-2,y-36+bob,3,3,NAVY);
                    for(int k=-1;k<=1;k++)c.dot(x+k*4,y-40+bob,1.1f,PAPER);
                }
            }
            if(work){
                int yy=south(n)?299:n==1?128:145;
                c.pin(site[n],yy+bob,devices[n],MINT);
                c.hit(site[n]-23-c.camX,yy-12-c.camY,46,61,()->walk(n,true));
            }
            if(south(n))c.hit(site[n]-30-c.camX,301-c.camY,75,60,()->travel(n));
            else if(n!=1)c.hit(site[n]-66-c.camX,75-c.camY,132,90,()->travel(n));
            else c.hit(site[n]-20-c.camX,126-c.camY,47,68,()->travel(n));
            c.hit(x-18-c.camX,y-57-c.camY,36,64,()->walk(n,false));
        }
    }
    void arrive(int dest){
        int n=dest%10;
        c.auto=-1;c.face=c.x<(dest<20?npc[n]:site[n])?2:1;c.bannerLeft=0;id=n;page=n/3;
        if(dest<20||!joined(n))c.mode=CHAT;
        else open(n,false);
    }
    void chat(){
        boolean solved=done(id);
        c.plate(0,132,414,107,PAPER);
        c.rect(10,143,60,85,5,0xffbce6d5);
        c.g.save();c.g.translate(40,217);c.g.scale(2,2);
        c.art.person(c.g,0,0,skins[id],0,0);c.g.restore();
        c.label(actors[id],81,149,12,SEA,true,false);
        c.button(245,136,158,26,"学 · "+Lessons.title[id],SEA,()->c.notes.open(id));
        fit(solved?thanks[id]:story[id],82,171,311,11.4f,NAVY);
        fit(solved?"欢迎回来！可以再练习一遍，已修好的设备会保留。":Lessons.intro[id],82,189,311,10.5f,INK);
        c.button(82,201,96,28,"回街上",NAVY,c::back);
        c.button(230,201,171,28,solved?"再练习":joined(id)?"去操作设备":"接下委托",GOLD,()->{
            if(solved){open(id,true);return;}
            if(joined(id)){walk(id,true);return;}
            accepted|=1<<id;
            c.prefs.edit().putInt("joined",accepted).apply();
            track(id);c.mode=FREE;c.save();
            c.message("点「"+devices[id]+"」· "+requests[id]);
        });
    }
    void fit(String s,float x,float y,float w,float size,int color){
        c.p.setTypeface(android.graphics.Typeface.DEFAULT);c.p.setTextSize(size);
        c.text(s,x,y,min(size,size*w/max(1f,c.p.measureText(s))),color);
    }


    void open(int n,boolean repeat){
        id=n;practice=repeat;f=new Field(n);
        if(!practice){
            f.decode(c.prefs.getInt("lab"+n,0));
            f.last=c.prefs.getInt("last"+n,0);
        }
        da=f.a;db=f.b;sample=-1;result=null;help=false;
        resetDevice();
    }
    void resetDevice(){
        c.mode=LAB;c.bannerLeft=0;daily=new Daily(this);civic=new Civic(this);bottle=-1;
    }
    void save(){
        if(!practice)c.prefs.edit().putInt("lab"+id,f.encode()).putInt("last"+id,f.last)
          .putInt("district",mask).apply();
    }
    void reset(){
        mask=0;accepted=0;target=0;
        android.content.SharedPreferences.Editor e=c.prefs.edit().remove("district").remove("joined").remove("track");
        for(int n:stops)e.remove("lab"+n).remove("last"+n);
        e.apply();
    }
    void submit(int i,Result r){
        sample=i;result=f.recordTest(i,r);
        if(f.passed==7){
            if(!practice)mask|=1<<id;
            c.mode=WIN;c.play(c.clear);
            if(target==id)track(next());
        }else c.play(r.ok()?c.ok:c.oops);
        save();
    }
    void deploy(){
        if(da==f.a&&db==f.b){workshop.tip("程序未变，返回现场即可继续测试");return;}
        f.install(da,db);
        save();sample=-1;result=null;help=false;resetDevice();
    }
    void drawLab(){
        c.head(names[id]+"   /   "+topic[id],(practice?"练习":"现场")+"   ·   "+(f.deployed?"已部署":"原程序")+"    "+Integer.bitCount(f.passed)+" / 3");
        c.rect(9,39,252,195,6,PAPER);
        if(id==1)vend();else if(id<=5)daily.draw();else civic.draw();
        c.rect(267,39,138,195,6,BLUE);
        c.label("验收记录",277,52,10.5f,GOLD,true,false);
        for(int i=0;i<3;i++){
            boolean ok=(f.passed&(1<<i))!=0;
            int y=69+i*15;
            c.dot(281,y,3,ok?MINT:sample==i?CORAL:SUB);
            c.text(tests[id][i],291,y,10,ok?MINT:WHITE);
            if(ok)c.center("✓",389,y,10,MINT);
        }
        c.rect(273,111,126,78,4,DARK);
        if(result==null){
            c.center(f.deployed?"用新版本逐项实测":f.seen?"上次故障已记录":"请先复现居民的故障",336,133,10,WHITE);
            c.center(f.seen?"可随时查看终端":"观察设备实际反应",336,163,10,MINT);
        }else{
            fit(result.trace(),278,123,116,9.6f,SUB);fit(result.note(),278,139,116,9.6f,SUB);
            fit("预期   "+result.expected(),278,157,116,10,WHITE);
            fit("实际   "+result.actual(),278,175,116,10.5f,result.ok()?MINT:CORAL);
        }
        if(f.seen)c.button(274,195,124,32,"打开调试终端",MINT,workshop::enter);
        else c.center("捕获异常后解锁终端",336,211,10,SUB);
    }
    final int[] colors={0xff6dbb5b,0xffed7958,0xff36a6cc};
    void can(float x,float y,int k){
        c.rect(x-10,y-16,20,32,3,NAVY);
        c.rect(x-8,y-14,16,28,2,colors[k]);
        c.fill(x-7,y-14,14,2,PAPER);c.fill(x-7,y+12,14,2,PAPER);
        c.dot(x,y,6,WHITE);c.dot(x,y,4,colors[k]);
        c.fill(x-6,y-10,2,5,0xaaffffff);
    }
    void vend(){
        c.rect(17,48,236,179,6,0xffdb5843);
        c.rect(23,54,224,18,3,NAVY);c.center("星  泉     ·     冰 镇 汽 水",135,63,11,GOLD);
        c.rect(23,77,224,47,3,0xfffbdeb2);
        for(int k=0;k<3;k++){
            int i=k,x=60+75*k;
            can(x-12,100,k);can(x+12,100,k);
            c.button(x-33,129,66,29,tests[1][i],sample==k?GOLD:WHITE,()->{
                Result r=f.run(i);
                for(int j=0;j<3;j++)if(r.actual().startsWith(tests[1][j]))bottle=j;
                vendTime=c.clock;submit(i,r);
            });
        }
        c.rect(23,166,224,55,4,DARK);
        if(bottle>=0){
            float t=min(1,(c.clock-vendTime)*4);
            c.g.save();c.g.clipRect(23,166,247,221);
            can(70,154+40*t,bottle);c.g.restore();
            c.text("出货  ·  "+tests[1][bottle],106,194,12,WHITE);
        }else c.center("按下饮料键，观察出货口",135,194,11,WHITE);
    }
    void win(){
        c.plate(12,134,390,104,PAPER);
        c.art.person(c.g,43,181,skins[id],0,c.clock*6);
        c.label(practice?"练习完成":count()==9?"三章完成 · 青禾街全线恢复！":names[id]+"恢复服务！",69,150,13,SEA,true,false);
        fit(Lessons.takeaway[id],69,174,318,11,NAVY);
        c.button(25,194,99,31,"回街上",BLUE,()->c.mode=FREE);
        c.button(133,194,99,31,"复习原理",SEA,()->c.notes.open(id));
        c.button(241,194,148,31,next()==9?"再次练习":"下一站 · "+names[next()],GOLD,()->{
            if(next()==9)open(id,true);else travel(next());
        });
    }
}
