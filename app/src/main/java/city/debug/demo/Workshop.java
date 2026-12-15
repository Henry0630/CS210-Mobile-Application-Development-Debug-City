package city.debug.demo;

import static city.debug.demo.City.*;
import static city.debug.demo.Field.*;
import static java.lang.Math.*;

/** Patches run on a private snapshot until deployment. */
final class Workshop {
    final City c;
    final District d;
    final int[][] order=new int[2][3];
    int slot=-1,row;
    String info;
    float until;
    Result probe;
    Workshop(District district){d=district;c=d.c;}
    void enter(){
        c.mode=District.WORK;
        d.help=false;probe=null;until=0;slot=-1;
        c.notes.first(d.id);
        // Each source bank has a different wiring order. Keep it stable while editing.
        for(int k=0;k<2;k++){
            int shift=(d.id*(k+1)+k+d.id/3)%3;
            for(int j=0;j<3;j++)order[k][j]=(shift+j*(1+(d.id+k)%2))%3;
        }
    }
    void tip(String s){info=s;until=c.clock+4;}
    void play(){
        until=0;
        if(d.sample<0){tip("请先在设备上操作一次，再回放");return;}
        Field preview=new Field(d.id);
        preview.install(d.da,d.db);preview.last=d.f.prior;
        probe=preview.run(d.sample);
    }
    void down(float x,float y){
        slot=-1;
        if(d.help||x<243||x>405||y<71||y>190)return;
        slot=x<325?0:1;
        row=min(2,(int)(y-71)/40);
    }
    boolean up(float x,float y){
        if(d.help){d.help=false;return true;}
        if(slot<0)return false;
        int bank=slot;slot=-1;
        if(hypot(c.startX-x,c.startY-y)<8 || x>=8&&x<240&&y>=70+bank*60&&y<=128+bank*60){
            if(bank==0)d.da=order[bank][row];else d.db=order[bank][row];
            c.play(c.tap);probe=null;tip(Lessons.lines[d.id][bank*3+order[bank][row]]);
        }else tip("把积木拖到左侧同号代码行");
        return true;
    }
    void draw(){
        int n=d.id;
        boolean dirty=d.da!=d.f.a||d.db!=d.f.b;
        c.head("随身终端   /   "+topic[n],dirty?"未部署草稿  ·  实测不变":"正在运行的版本");
        c.rect(9,37,396,26,4,DARK);
        if(c.clock<until)c.center(info,207,50,10,GOLD);
        else if(probe!=null)d.fit("草稿回放   "+tests[n][d.sample]+"    /    "+probe.trace()+"    →    "+probe.actual(),16,50,380,10.5f,probe.ok()?MINT:CORAL);
        else if(d.result!=null)d.fit("现场    "+tests[n][d.sample]+"    /    "+d.result.trace()+"    ·    "+d.result.note(),16,50,380,10.5f,SUB);
        else c.center("点积木或拖到同号代码行，再部署到设备",207,50,10,WHITE);
        for(int k=0;k<2;k++){
            int y=71+k*60,v=k==0?d.da:d.db;
            int color=k==0?MINT:GOLD;
            c.rect(9,y,228,55,4,BLUE);
            c.rect(15,y+6,16,16,3,color);c.center(""+(k+1),23,y+14,10,NAVY);
            c.text(parts[n][k*4],37,y+14,10,WHITE);
            c.text("←  "+parts[n][k*4+v+1],95,y+14,10,color);
            int token=k*3+v;
            c.center("讲解 ›",212,y+14,10,MINT);
            c.hit(9,y,228,55,()->c.notes.explain(n,token));
            String src=code[n][k*3+v];
            c.mono(src,16,y+38,min(10.5f,345f/src.length()),WHITE);
            for(int j=0;j<3;j++){
                int x=243+82*k,sy=71+40*j;
                boolean on=order[k][j]==v;
                c.rect(x,sy,79,35,4,on?color:BLUE);
                c.center((k+1)+"  "+parts[n][4*k+order[k][j]+1],x+39,sy+17,9.6f,on?NAVY:WHITE);
            }
        }
        c.button(9,200,56,34,"提示",BLUE,()->d.help=true);
        c.button(71,200,57,34,"撤回",BLUE,()->{d.da=d.f.a;d.db=d.f.b;probe=null;tip("已还原到正在运行的代码");});
        c.button(134,200,103,34,"回放草稿",GOLD,this::play);
        c.button(243,200,161,34,dirty?"部署并返回设备":"返回现场",MINT,()->{
            if(dirty)d.deploy();else c.mode=District.LAB;
        });
        if(slot>=0&&hypot(c.startX-c.fingerX,c.startY-c.fingerY)>5){
            float x=max(1,min(304,c.fingerX-55)),y=c.fingerY-23;
            c.rect(x,y,108,26,4,slot==0?MINT:GOLD);
            c.center(parts[n][4*slot+order[slot][row]+1],x+54,y+13,11,NAVY);
        }
        if(d.help){
            c.fill(0,0,414,244,0xc0001220);
            c.plate(25,46,364,154,PAPER);
            c.label("工程师手册  /  "+topic[n],43,67,12,SEA,true,false);
            c.text("点右侧积木替换同号代码。回放不计入现场验收。",43,93,11,INK);
            String h=hints[n];int cut=min(26,h.length());
            c.text(h.substring(0,cut),43,118,11,NAVY);
            c.text(h.substring(cut),43,136,11,NAVY);
            c.center("点任意位置继续",207,176,11,SEA);
        }
    }
}
