package city.debug.demo;

import static city.debug.demo.City.*;
import static city.debug.demo.Lessons.*;
import static java.lang.Math.*;

/** A safe sandbox. None of the lessons writes to the live equipment. */
final class Notebook {
    static final int INDEX=13, LESSON=14, LINE=15, BASICS=16;
    private final City c;
    private int origin,id,step,line,returnTo;
    private boolean alternate,fromIndex,fromLine,example;
    private float anim;
    private int seen;
    private final String[] values=new String[3];
    private String caption,snippet;

    private static final String[][] LABELS={
        {"当前菜单","饮品变量","厨房收到"},{"点击","读取","出货口"},{"包里的键","查找的键","读到的值"},
        {"离开前","重建后","再过 2 秒"},{"站牌总宽","站名占用","时间栏"},
        {"当前首行","传入编号","打开详情"},{"入口","分派依据","打开页面"},
        {"选择楼栋","宿主收到","仪表显示"},{"操作前","选兰花","操作后"}
    };
    private static final String[] TOGGLE={"换饮品","换按键","换地址","切换暂停","换屏宽","换排序","换屏宽","换楼栋","换设备"};
    Notebook(City city){c=city;seen=c.prefs.getInt("lessonsShown",0);}
    void reset(){seen=0;c.prefs.edit().remove("lessonsShown").apply();}
    void first(int n){
        if((seen&(1<<n))==0)open(n);
    }
    void archive(){
        origin=c.mode;c.mode=INDEX;c.bannerLeft=0;
        c.tx=c.x;c.ty=c.y;c.auto=-1;
    }
    void open(int n){
        fromIndex=c.mode==INDEX;
        fromLine=c.mode==LINE;
        if(!fromIndex&&!fromLine)origin=c.mode;
        id=n;step=0;alternate=example=false;c.mode=LESSON;c.bannerLeft=0;
        update();
    }
    void explain(int n,int token){
        origin=c.mode;id=n;line=token;c.mode=LINE;c.bannerLeft=0;
    }
    boolean back(){
        if(c.mode==BASICS){c.mode=returnTo;return true;}
        if(c.mode==LESSON){
            if(!fromIndex&&!fromLine){seen|=1<<id;c.prefs.edit().putInt("lessonsShown",seen).apply();}
            c.mode=fromIndex?INDEX:fromLine?LINE:origin;
        }else if(c.mode==INDEX||c.mode==LINE)c.mode=origin;
        else return false;
        return true;
    }
    private void leave(){
        back();
    }
    private void stage(int page){
        step=page;example=false;update();
    }
    private void trace(String a,String b,String out,String summary,String src){
        values[0]=a;values[1]=b;values[2]=out;caption=summary;snippet=src;
    }
    private void update(){
        anim=c.clock;
        int s=alternate?1:0;
        boolean fixed=step==2;
        // The two experiments use independent, deterministic data.
        switch(id){
            case 0:{
                Jobs.Cafe cafe=new Jobs.Cafe();
                cafe.order(0);
                if(fixed)cafe.install(new int[]{0,1,2});
                Jobs.Run r=new Jobs.Run(Jobs.DRINKS[1+s],cafe.item,cafe.drink);
                if(step!=0)while(r.step<3&&r.sent==null)r.next(cafe.order);
                trace(r.selected,r.drink,r.sent==null?"等发单":r.sent,
                    step==0?"上一次点的是拿铁。猜猜先发单会收到什么？":
                    fixed?"先读新选择，发送时变量已经更新。":"发单那一刻，变量里仍是拿铁。",
                    step==0?"drink = \"拿铁\";":fixed?"read();  name();  send(drink);":"send(drink);  read();  name();");
                break;
            }
            case 1:{
                Field f=new Field(1);if(fixed)f.install(1,2);
                int key=alternate?2:1;
                Field.Result r=f.run(key);
                trace(r.expected(),step==0?"哪个键？":fixed?r.expected():"青柠",step==0?"等待":Field.tests[1][fixed?key:1],
                    step==0?"上次按过青柠。换一个键，编号也该跟着换。":fixed?"按钮编号一路传到对应的出货槽。":
                    alternate?"读到青柠，下一格是桃汁。":"结果碰巧是桃汁。点「换按键」再看一次。",
                    step==0?"onClick(View v)":fixed?"id = v.getId();  vend(id);":"id = lastId;  vend(next(id));");
                break;
            }
            case 2:{
                IntentPacket p=new IntentPacket();
                p.put("address",Jobs.STOPS[s]);String key=fixed?"address":"addr";
                trace("address",step==0?"待查询":key,step==0?"等待":c.value(p.get(key)),
                    step==0?"把「"+Jobs.STOPS[s]+"」装进一个名叫 address 的格子。":fixed?"查找同名格子，就能取出这次的地址。":"找不到这个键，null 表示没有取到值。",
                    step==0?"intent.putExtra(\"address\", dest);":"intent.getStringExtra(\""+key+"\");");
                break;
            }
            case 3:{
                Field f=new Field(3);if(fixed)f.install(2,1);
                trace(alternate?"12 秒 · 暂停":"12 秒 · 跑步",step==0?"即将转屏":fixed?"12 秒":"0 秒",step==0?"会是多少？":f.run(2*s).actual(),
                    step==0?"换个方向显示，旧页面可能会被重新创建。":fixed?alternate?"恢复了暂停开关，过两秒也不会加时。":"恢复 12 秒，前台只有一个计时任务。":"秒数归零，暂停开关也丢了。再试试切换暂停。",
                    step==0?"onPause()  →  ...  →  onCreate()":fixed?"restoreState(bundle);  syncTimer(running);":"sec = 0;  postAgain();");
                break;
            }
            case 4:{
                Field f=new Field(4);if(fixed)f.install(1,2);
                int space=f.available(s),used=f.labelWidth(s);
                trace(Field.widths[s]+" dp",step==0?"剩 "+space+" dp":used+" dp",step==0?"留 44 dp":used==space?"刚好对齐":used>space?"被遮住":"留了空隙",
                    step==0?"总宽减掉时间栏，剩下的才是站名可用的宽度。":fixed?"0dp 让宽度跟着两侧边界走。留给站名的正好是 "+space+" dp。":"可用 "+space+" dp，固定宽度"+(used>space?"超出 ":"还差 ")+abs(used-space)+" dp。",
                    step==0?"space = total - time;":fixed?"width = 0dp  |  endToStart = time":"width = 144dp");
                break;
            }
            case 5:{
                Field f=new Field(5);if(fixed)f.install(2,1);
                Field.Result r=f.book(s,0);
                trace(r.expected(),step==0?"第 0 行":fixed?"#"+Field.ids[Field.shelves[s][0]]:"#0",step==0?"等待点击":r.actual(),
                    step==0?"试着换排序，第一行的位置不变，书却换了。":fixed?"先按位置取出《"+r.expected()+"》，再按书号打开详情。":"《"+r.expected()+"》的书号是 "+Field.ids[Field.shelves[s][0]]+"，传入的 0 却是行号。",
                    step==0?"position = 0;":fixed?"open(adapter.getItem(pos).id);":"open(pos);");
                break;
            }
            case 6:{
                Field f=new Field(6);f.install(1,fixed?2:0);
                trace(alternate?"更多 · 预约":"顶栏 · 预约",step==0?"能找到吗？":fixed?"ID · book":"所在位置",step==0?"菜单为空":f.run(2*s).actual(),
                    step==0?"加载菜单后才有按钮。换窄屏，预约会被收进更多。":fixed?"入口移动了，但预约的编号没有变。":alternate?"同一个位置变成了缴费，结果进错页面。":"按位置分派，看起来正常。换窄屏再试。",
                    step==0?"inflate(R.menu.services, menu);":fixed?"route(item.getItemId());":"route(slot);");
                break;
            }
            case 7:{
                Field f=new Field(7);if(fixed)f.install(2,1);
                String building=Field.tests[7][s+1];
                trace(building,step==0?"等通知":fixed?building:"空",step==0?"等数据":f.run(s+1).actual(),
                    step==0?"把列表看作发信人，详情看作收信人。":fixed?"宿主把"+building+"交给详情，详情找到仪表并显示 "+f.run(s+1).actual()+"。":"信号停在列表这里。宿主没收到消息。",
                    step==0?"List → Activity → Detail":fixed?"host.select(buildingId);":"// no listener");
                break;
            }
            case 8:{
                Field f=new Field(8);if(fixed)f.install(1,2);
                trace(alternate?"平板 · 目录":"手机 · 玫瑰",step==0?"打开花卡":alternate?(fixed?"只换右栏":"覆盖左栏"):(fixed?"已记上页":"没记上页"),
                    step==0?(alternate?"左栏还在吗":"点返回"):f.run(alternate?1:2).actual(),
                    step==0?"手机需要退回上一页，平板有位置同时显示两栏。":alternate?(fixed?"左边的目录还在，右边显示兰花。":"左栏被占用，目录消失了。"):(fixed?"撤销最后一次切换，回到玫瑰。":"没记录切换，按返回仍然停在兰花。"),
                    step==0?"screen = phone | tablet":alternate?(fixed?"target = right;":"target = main;"):(fixed?"tx.addToBackStack(null).commit();":"tx.commit();"));
                break;
            }
        }
    }


    void draw(){
        if(c.mode==BASICS)basics();
        else if(c.mode==INDEX)index();
        else if(c.mode==LINE)explanation();
        else lesson();
    }
    private int picked,stored,sent,lastAction;
    private void startBasics(){
        returnTo=c.mode;c.mode=BASICS;picked=1;stored=0;sent=-1;lastAction=-1;
    }
    private void basics(){
        c.head("入门   /   读懂一行代码","自由实验  ·  不影响进度");
        c.rect(9,38,396,82,5,PAPER);
        String[] names={"菜单","变量 drink","厨房的小票"};
        String[] items={Jobs.DRINKS[picked],Jobs.DRINKS[stored],sent<0?"还没下单":Jobs.DRINKS[sent]};
        for(int i=0;i<3;i++){
            int x=18+i*131;
            c.rect(x,47,113,62,4,i==lastAction?0xffa1f1cd:WHITE);
            c.center(names[i],x+56,59,10,INK);
            if(i==2&&sent<0)c.center(items[i],x+56,87,11,INK);
            else{
                c.cup(x+27,88,i==0?picked:i==1?stored:sent);
                c.center(items[i],x+75,87,13,NAVY);
            }
            if(i!=2)c.center("›",x+122,79,19,SEA);
        }
        c.rect(9,126,396,65,4,DARK);
        String java=lastAction==0?"menu.select(...)":lastAction==1?"drink = menu.getSelectedItem().toString();":
            lastAction==2?"kitchen.send(drink);":"String drink = \"拿铁\";";
        c.mono(java,18,140,11.5f,GOLD);
        String a=lastAction==0?"菜单变了，变量和厨房里的内容都没动。":lastAction==1?
                "从右往左读这次赋值。右边取出选项，再转成文字。":lastAction==2?
                "send 是一项操作。括号里的 drink 是交给它的数据。":"String 表示文字。变量 drink 目前保存着「拿铁」。";
        String b=lastAction==0?"先试试直接发送，再读取菜单并重新发送。":lastAction==1?
                "等号把结果存到左边的 drink。末尾的分号表示这句话结束。":lastAction==2?
                (sent==picked?"这次小票和菜单一致！换个饮品，再试一次。":"菜单和变量不一样。先读取菜单，再发送看看。"):"菜单已选抹茶。如果现在点「发给厨房」，会收到哪杯？";
        c.district.fit(a,18,160,378,11,WHITE);c.district.fit(b,18,178,378,11,MINT);
        c.button(9,199,127,35,"换个饮品",BLUE,()->{picked=(picked+1)%3;lastAction=0;});
        c.button(143,199,127,35,"读取菜单",MINT,()->{stored=picked;lastAction=1;});
        c.button(277,199,127,35,"发给厨房",GOLD,()->{sent=stored;lastAction=2;});
    }

    private void index(){
        c.head("工程师的知识图鉴","已修复   "+c.district.count()+" / 9");
        c.button(266,5,93,26,"零基础入门",GOLD,this::startBasics);
        c.text("点任意条目做实验。绿色对勾表示已在街上完成实测。",12,49,10.5f,WHITE);
        for(int n=0;n<9;n++){
            int i=n,x=9+n%3*133,y=64+n/3*58;
            boolean won=c.district.done(n);
            c.rect(x,y,128,53,5,won?0xffbbf4dc:PAPER);
            c.art.person(c.g,x+16,y+41,District.skins[n],0,0);
            c.label(Field.names[n],x+31,y+15,10,SEA,true,false);
            c.district.fit(title[n],x+31,y+36,94,10,NAVY);
            if(won)c.center("✓",x+115,y+15,11,SEA);
            else c.center("›",x+116,y+15,15,INK);
            c.hit(x,y,128,53,()->open(i));
        }
    }
    private void explanation(){
        String code=id==0?Jobs.LINES[line]:id==2?"intent.getStringExtra(\""+(line==0?"addr":Jobs.KEYS[line-1])+"\");":Field.code[id][line];
        c.head("读代码   /   "+title[id],"随身终端");
        c.rect(9,40,396,40,5,DARK);
        c.mono(code,20,60,12,MINT);
        c.rect(9,86,396,101,5,PAPER);
        c.art.person(c.g,31,132,District.skins[id],0,0);
        c.label("这行做了什么？",52,101,11,SEA,true,false);
        c.district.fit(lines[id][line],52,122,342,11.6f,NAVY);
        c.line(22,140,392,140,1,0xffcbdad5);
        c.label("试着观察",21,164,10.5f,SEA,true,false);
        c.district.fit(intro[id],81,164,310,10.8f,NAVY);
        c.button(10,197,189,36,"看原理和例子",GOLD,()->open(id));
        c.button(205,197,199,36,"回到刚才的代码",MINT,this::back);
    }
    private void lesson(){
        c.plate(0,0,414,244,NAVY);
        c.label("随手实验  /  "+title[id],12,17,12,WHITE,true,false);
        c.button(212,4,92,27,"零基础入门",BLUE,this::startBasics);
        c.button(311,4,94,27,fromIndex?"返回图鉴":fromLine?"返回讲解":
            origin==IDE||origin==District.WORK?"直接调试":"返回现场",BLUE,this::leave);
        for(int i=0;i<3;i++){
            int n=i;
            c.button(9+i*133,36,128,27,new String[]{"1   认识概念","2   找出问题","3   对比修复"}[i],step==i?GOLD:BLUE,()->stage(n));
        }
        c.rect(9,70,396,99,5,PAPER);
        c.district.fit(steps[id][step],19,83,374,11.5f,NAVY);
        float pulse=min(1,(c.clock-anim)*1.8f);
        for(int k=0;k<3;k++){
            int x=18+k*131;
            int bg=k==2&&step==2?0xff9ae7c7:k==2&&step==1?0xffffd2b4:WHITE;
            c.rect(x,98,113,40,4,bg);
            c.center(LABELS[id][k],x+56,108,9.5f,INK);
            c.center(values[k],x+56,126,12,NAVY);
            if(k<2){
                c.line(x+114,118,x+129,118,2,SEA);
                c.center("›",x+126,117,14,SEA);
                if(pulse<1)c.dot(x+114+15*pulse,118,3,0xffe98739);
            }
        }
        c.district.fit(caption,19,153,376,10.5f,INK);
        if(example)c.district.fit("举一反三   ·   "+transfer[id],15,184,384,10.3f,MINT);
        else c.mono(snippet,15,184,10.5f,MINT);
        c.button(9,201,101,33,TOGGLE[id],BLUE,()->{alternate=!alternate;update();});
        if(step<2){
            c.button(116,201,127,33,step==0?(example?"回到代码":"看看生活应用"):"回到概念",BLUE,()->{if(step==0)example=!example;else stage(0);});
            c.button(249,201,156,33,step==0?"运行旧程序  ›":"看看修复后  ›",GOLD,()->stage(step+1));
        }else{
            c.button(116,201,127,33,example?"回到代码":"看看生活应用",BLUE,()->example=!example);
            c.button(249,201,156,33,fromIndex?"回图鉴":fromLine?"回代码讲解":origin==IDE||origin==District.WORK?"我来动手修":"回到现场",MINT,this::leave);

        }
    }
}
