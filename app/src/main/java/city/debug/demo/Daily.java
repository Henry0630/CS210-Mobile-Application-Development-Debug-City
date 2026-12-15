package city.debug.demo;

import static city.debug.demo.City.*;

/** The three pieces of equipment on the middle part of the river walk. */
final class Daily {
    private final District d;
    private final City c;
    private boolean paused,away;
    private int lap=-1,format,shelf,opened=-1,finishSecond;
    private Field.Result reading,detail;
    private float eventTime;
    private static final int[] YEARS={2018,2012,2024};
    private static final int[] COVERS={0xff378ec1,0xffd56c37,0xff6253a4};
    private static final String[] SORT={"年份 ↑","年份 ↓","2018 年起"};
    private static final String[] EVENTS={"转屏重建","离开再回","暂停转屏"};

    Daily(District district){d=district;c=d.c;}
    void draw(){
        switch(d.id){
            case 3:watch();break;
            case 4:station();break;
            case 5:library();break;
        }
    }
    private void control(int i,String label,int color,Runnable fn){
        c.button(17+80*i,190,74,35,label,color,fn);
    }
    private void simulate(int i){
        lap=i;away=paused=false;
        eventTime=c.clock;
        reading=d.f.run(i);
        finishSecond=Integer.parseInt(reading.actual().split(" ")[0]);
        d.submit(i,reading);
    }
    private void stage(int x,String caption,String value,int color){
        c.center(caption,x,117,10,INK);
        c.dot(x,133,5,color);
        c.center(value,x,150,11,color);
    }
    private void watch(){
        // Each experiment starts at the same saved lap so different patches are comparable.
        c.rect(17,47,234,57,6,NAVY);
        boolean waiting=away||paused||lap<0;
        int restored=lap==1?(d.f.b==0?15:12):d.f.a==0?0:12;
        int end=waiting?12:finishSecond;
        float progress=waiting?0:Math.min(1,(c.clock-eventTime)*1.8f);
        int display=waiting||progress<.35f?12:progress<.7f?restored:end;
        int signal=waiting?MINT:reading.ok()?MINT:CORAL;
        c.label("河畔跑团",27,62,11,PAPER,true,false);
        c.text(away?"后台 · 3 秒":paused?"手动暂停":lap<0?"正在跑步":EVENTS[lap],27,85,10,SUB);
        c.center("00 : "+(display<10?"0":"")+display,140,75,20,signal);
        // The stopwatch hand shows the measured value, including doubled ticks.
        double t=display*Math.PI/30;
        c.rect(220,51,8,6,1,SUB);
        c.dot(224,75,19,SUB);c.dot(224,75,16,DARK);
        for(int k=0;k<12;k++){
            double a=k*Math.PI/6;
            c.dot(224+13*(float)Math.sin(a),75-13*(float)Math.cos(a),1,WHITE);
        }
        c.line(224,75,224+11*(float)Math.sin(t),75-11*(float)Math.cos(t),2,signal);
        c.dot(224,75,2,GOLD);
        c.line(53,133,215,133,2,SUB);
        if(!waiting)c.line(53,133,53+162*progress,133,2,SEA);
        stage(53,"测试起点","12 秒",SEA);
        String middle=away?"后台 3 秒":paused?"暂停":lap<0?"操作设备":lap==1?"回到前台":"恢复读数";
        stage(134,middle,waiting?(paused?"12 秒":"…"):restored+" 秒",waiting?INK:restored==12?SEA:RED);
        stage(215,"前台 +2 秒",waiting?"—":reading.actual(),waiting?INK:reading.ok()?SEA:RED);
        c.center(away?"点「回前台」观察后台是否偷跑":paused?"已暂停，点「转屏」检查暂停状态":
            "每次从 12 秒开始 · 先暂停可测暂停转屏",134,173,10,INK);
        if(away){
            c.button(17,190,153,35,"取消本次测试",BLUE,()->away=false);
            control(2,"回前台",GOLD,()->simulate(1));
        }else{
            control(0,paused?"继续":"暂停",paused?MINT:BLUE,()->paused=!paused);
            control(1,"转屏",GOLD,()->simulate(paused?2:0));
            if(paused){
                c.rect(177,190,74,35,5,0xffd7e2dd);
                c.center("离开",214,207,11,INK);
            }else control(2,"离开",BLUE,()->away=true);
        }
    }

    private void station(){
        int width=Field.widths[format],space=d.f.available(format),used=d.f.labelWidth(format);
        int start=134-width/2,edge=start+space;
        boolean large=format==2;
        c.label("青禾公交 · 07 路",20,56,12,NAVY,true,false);
        c.text(width+" dp",197,56,11,INK);
        c.rect(start-5,73,width+10,66,5,NAVY);
        c.fill(start,82,width,33,PAPER);
        c.fill(edge,82,width-space,33,GOLD);
        c.center("2 分钟",edge+(width-space)/2f,99,large?16:11,NAVY);
        if(used>0){
            c.fill(start,82,Math.min(used,space),33,used==space?MINT:SUB);
            if(used>space)c.fill(edge,82,used-space,33,0xa8df493b);
            c.g.save();
            c.g.clipRect(start,82,start+Math.min(used,space),115);
            c.center("青禾市民中心",start+Math.min(used,space)/2f,99,large?15:12,NAVY);
            c.g.restore();
        }
        // The light marker is the actual end of the label. The dashed rail marks its limit.
        c.fill(start,122,used,4,used==space?MINT:CORAL);
        c.fill(start+used-1,118,3,12,WHITE);
        for(int i=0;i<10;i++)c.fill(edge-1,77+i*6,2,4,NAVY);
        int delta=used-space;
        c.center(delta==0?"站名与时间对齐":delta>0?"覆盖时间栏 "+delta+" dp":"空余 "+(-delta)+" dp",
            134,151,12,delta==0?SEA:RED);
        c.center("点下方设备切换尺寸并实测布局",134,173,10,INK);
        for(int i=0;i<3;i++){
            int j=i;
            control(i,Field.tests[4][i],i==format?GOLD:BLUE,()->{
                format=j;
                d.submit(j,d.f.run(j));
            });
        }
    }

    private void library(){
        for(int i=0;i<3;i++){
            int j=i;
            c.button(17+80*i,46,74,29,SORT[i],shelf==i?GOLD:BLUE,()->{
                shelf=j;opened=-1;detail=null;
            });
        }
        int[] rows=Field.shelves[shelf];
        int target=shelf==2?1:0;
        for(int i=0;i<rows.length;i++){
            int row=i,book=rows[i],y=86+i*35;
            int shade=opened==i?(detail.ok()?0xffc4f6d9:0xffffdacf):WHITE;
            c.rect(17,y,234,31,4,shade);
            c.rect(25,y+4,17,22,1,COVERS[book]);
            c.fill(27,y+4,1,22,NAVY);
            c.fill(30,y+8,9,2,PAPER);
            c.fill(30,y+12,6,1,PAPER);
            c.label(Field.books[book],51,y+15,12,NAVY,true,false);
            c.text(YEARS[book]+" 年",104,y+15,10,INK);
            c.mono("#"+Field.ids[book],170,y+15,11,SEA);
            c.center("›",235,y+14,16,INK);
            c.hit(17,y,234,31,()->{
                opened=row;
                detail=d.f.book(shelf,row);
                if(row==target)d.submit(shelf,detail);
            });
        }
        if(rows.length<3)c.center("仅显示 2018 年及以后出版的书",134,170,10,INK);
        c.rect(17,191,234,37,4,NAVY);
        c.center("读者要看《"+Field.books[rows[target]]+"》",134,201,11,GOLD);
        c.center(detail==null?"点书名打开详情":"实际打开  "+detail.actual()+(opened==target?"":" · 请点指定书目"),
            134,218,10,detail==null?WHITE:detail.ok()?MINT:CORAL);
    }
}
