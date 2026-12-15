package city.debug.demo;

import java.util.ArrayDeque;
import static city.debug.demo.City.*;
import static city.debug.demo.Field.*;

/** Interactive frontage of the three civic devices. Operates on deployed code only. */
final class Civic {
    private final District d;
    private final City c;
    private final Field f;
    private static final int PALE=0xffdbeae4, DUST=0xfff5dfb3, SKY=0xff97daeb;
    Civic(District district){
        d=district;c=d.c;f=d.f;
    }
    void draw(){
        switch(d.id){
            case 6: services(); break;
            case 7: power(); break;
            case 8: flowers(); break;
        }
    }
    private void tip(String s){
        c.center(s,135,217,10.2f,NAVY);
    }

    // The compact toolbar moves both actions to the popup. Hidden items have
    // no hit boxes, so selecting them requires actually opening the overflow.
    private boolean compact,expanded;
    private String page;
    private void resize(boolean narrow){
        compact=narrow;expanded=false;page=null;
    }
    private void choose(int item){
        expanded=false;
        Result result=f.run(item);
        page=result.actual();
        d.submit(item,result);
    }
    private void services(){
        c.label("大厅客户端",18,60,11,NAVY,true,false);
        c.button(110,45,68,29,"宽屏",compact?PALE:SEA,()->resize(false));
        c.button(184,45,68,29,"窄屏",compact?SEA:PALE,()->resize(true));
        int inset=compact?34:0;
        int x=17+inset,w=236-inset*2;
        c.rect(x,82,w,119,6,NAVY);
        c.rect(x+3,85,w-6,113,4,WHITE);
        c.rect(x+3,85,w-6,34,3,BLUE);
        c.label("市民服务",x+11,102,11,WHITE,true,false);
        int actionX=x+w-76;
        if(f.a!=1){
            c.button(actionX,87,70,29,"检查菜单",CORAL,()->choose(compact?1:0));
        }else if(compact){
            c.button(actionX,87,70,29,expanded?"收起":"更多  ⋮",GOLD,()->expanded=!expanded);
        }else c.button(actionX,87,70,29,"预约",GOLD,()->choose(0));
        // A miniature calendar / utility bill on the page actually dispatched.
        boolean pay="缴费".equals(page);
        boolean routed=pay||"预约".equals(page);
        int iconX=x+(w-122)/2;
        c.rect(iconX,140,33,32,3,NAVY);
        c.fill(iconX+3,143,27,26,pay?GOLD:PALE);
        if(pay){
            c.center("¥",iconX+16,157,17,NAVY);
        }else if(routed){
            c.fill(iconX+3,143,27,7,CORAL);
            for(int i=0;i<6;i++)c.fill(iconX+7+i%3*8,154+i/3*7,4,4,SEA);
        }else{
            for(int i=0;i<3;i++)c.fill(iconX+7,148+i*7,19,3,INK);
        }
        c.label(page==null?"服务首页":routed?page+"服务":page,iconX+44,149,12,
                page!=null&&!routed?RED:NAVY,true,false);
        c.text(f.a!=1?"菜单项  0":pay?"查询账单":routed?"选择日期":"等待操作",iconX+44,167,10,INK);
        if(expanded){
            c.plate(110,119,104,77,NAVY);
            c.button(113,122,98,34,"缴费   Pay",BLUE,()->choose(1));
            c.button(113,159,98,34,"预约   Book",BLUE,()->choose(2));
        }
        if(f.a!=1)tip("顶栏空了？点「检查菜单」查看日志");
        else if(!compact)tip((f.passed&1)==0?"点顶栏的预约，检查打开了哪项服务":"切到窄屏，在「更多」里找两项服务");
        else if(!expanded)tip("展开「更多」，分别打开缴费和预约");
        else tip((f.passed&2)==0?"点缴费，核对页面与事件":"再试试预约，观察分派结果");
    }

    // The needle eases towards the value actually written by the detail pane.
    private int selected=-1,host=-1;
    private float from,to,moved;
    private boolean bound;
    private float needle(){
        float t=Math.max(0,1-(c.clock-moved)/.48f);
        return to+(from-to)*t*t*t;
    }
    private void select(int building){
        selected=building;
        Result result=f.run(building);
        host=f.a==0?-1:f.a==1?0:building;
        bound=result.actual().endsWith(" kW");
        from=needle();
        moved=c.clock;
        if(bound)to=Integer.parseInt(result.actual().split(" ")[0]);
        d.submit(building,result);
    }
    private void power(){
        c.center("楼栋列表",46,60,11,NAVY);
        c.center("宿主",118,60,11,NAVY);
        c.center("详情面板",204,60,11,NAVY);
        for(int i=0;i<3;i++){
            int n=i,y=94+i*42;
            int wire=selected==i?(host<0?CORAL:SEA):0xffbfd4cf;
            c.line(74,y,87,y,2,wire);
            if(selected==i){
                c.line(87,y,87,136,2,wire);c.line(87,136,98,136,2,wire);
            }
            c.button(16,y-17,60,34,tests[7][i],selected==i?GOLD:BLUE,()->select(n));
        }
        int link=selected<0?SUB:bound?SEA:CORAL;
        c.line(137,136,158,136,3,link);
        c.rect(96,112,44,48,5,NAVY);
        c.center("收到",118,124,10,SUB);
        c.center(host<0?(selected<0?"—":"空"):tests[7][host],118,144,11,host<0?CORAL:MINT);
        if(host>=0)c.dot(143+c.clock*18%10,136,3,bound?GOLD:RED);
        c.rect(156,77,96,118,6,BLUE);
        c.center("用电功率",204,91,10,WHITE);
        for(int i=0;i<=20;i++){
            double t=Math.PI*(1+i/20.0);
            float dx=(float)Math.cos(t),dy=(float)Math.sin(t);
            c.line(204+dx*32,146+dy*32,204+dx*39,146+dy*39,
                    i%5==0?3:1.5f,i<15?MINT:i<18?GOLD:CORAL);
        }
        float value=needle();
        double a=Math.PI*(1+value/100);
        c.line(204,146,204+30*(float)Math.cos(a),146+30*(float)Math.sin(a),2.5f,WHITE);
        c.dot(204,146,4,GOLD);
        c.center(bound?Math.round(value)+" kW":"— kW",204,165,13,WHITE);
        c.center(selected<0?"待选楼栋":bound?"已写入":"未更新",204,184,10,selected<0?SUB:bound?MINT:CORAL);
        tip(selected<0?"点楼栋，沿信号线检查用电仪表":host<0?"宿主没收到楼号，信号停在了列表":
            !bound?"宿主收到信号，详情的仪表仍未更新":host!=selected?"楼号在传递途中变了":"切换楼栋，确认指针与读数同步");
    }

    // Store actual screen history separately from the expected user journey.
    // The latter cannot make an unrecorded transaction pop successfully.
    private static final String[] PLANTS={"目录","玫瑰","兰花"};
    private final ArrayDeque<Integer> history=new ArrayDeque<>();
    private int main,right,previous;
    private boolean tablet,missing,blocked;
    private void reset(boolean two){
        tablet=two;main=right=previous=0;history.clear();missing=blocked=false;
    }
    private void show(int plant){
        boolean useRight=f.a==2||(f.a==1&&tablet);
        previous=main;
        if(useRight){
            if(!tablet){
                missing=true;
                d.submit(0,new Result("目录","缺少右栏","手机只有主栏","事务未提交"));
                return;
            }
            right=plant;
        }else{
            if(!tablet && f.b==2)history.push(main);
            else if(f.b==1)history.clear();
            main=plant;
        }
        if(tablet){
            boolean dual=main==0&&right!=0;
            String next=PLANTS[plant];
            d.submit(1,new Result("目录＋"+next,dual?"目录＋"+PLANTS[right]:"只剩"+PLANTS[main],
                    "平板 → "+next,useRight?"右栏已更新":"目录被替换"));
        }
    }
    private void pop(){
        int before=main,depth=history.size(),target=previous;
        if(!history.isEmpty())main=history.pop();
        else blocked=true;
        previous=history.isEmpty()?0:history.peek();
        d.submit(target==0?0:2,new Result(PLANTS[target],PLANTS[main],
                PLANTS[target]+" → "+PLANTS[before]+" → 返回","栈深 "+depth+" → "+history.size()));
    }
    private void flower(int x,int y,int plant){
        int petal=plant==1?0xffef6071:0xff9d78df;
        c.fill(x-1,y,3,11,SEA);c.fill(x-5,y+4,5,3,0xff55aa61);
        c.fill(x+1,y+7,5,3,0xff55aa61);
        c.fill(x-4,y-10,8,15,petal);c.fill(x-8,y-6,16,8,petal);
        c.fill(x-2,y-4,5,5,GOLD);
    }
    private void flowers(){
        c.label("花卡",18,60,11,NAVY,true,false);
        c.button(54,45,60,29,"手机",tablet?PALE:SEA,()->reset(false));
        c.button(119,45,62,29,"平板",tablet?SEA:PALE,()->reset(true));
        c.button(187,45,65,29,"重置",BLUE,()->reset(tablet));
        c.rect(17,81,tablet?236:126,121,7,NAVY);
        if(main==0){
            c.center("花匠目录",80,99,11,PAPER);
            for(int i=1;i<=2;i++){
                int plant=i,cy=98+i*34;
                c.button(24,cy-15,112,29,PLANTS[i],right==i?GOLD:PALE,()->show(plant));
                flower(42,cy,i);
            }
        }else{
            if(!tablet&&!blocked)c.button(24,85,112,28,"‹  返回",BLUE,this::pop);
            else c.center(tablet?"目录已消失":"返回无效",80,99,11,CORAL);
            flower(52,138,main);c.center(PLANTS[main],93,138,13,WHITE);
            if(!tablet&&!blocked)c.button(24,163,112,29,"下一朵 · "+PLANTS[3-main],GOLD,()->show(3-main));
            else c.button(24,163,112,29,"重开目录",GOLD,()->reset(tablet));
        }
        if(tablet){
            c.rect(144,87,103,109,4,PALE);
            if(right==0)c.center("等待选花",195,141,11,INK);
            else{
                flower(195,112,right);
                c.center(PLANTS[right],195,141,12,NAVY);
                c.center(right==1?"喜光 · 通风":"半阴 · 湿润",195,167,10,SEA);
            }
        }else{
            c.rect(150,81,103,121,6,PALE);
            c.center("返回栈  "+history.size(),201,98,11,NAVY);
            if(history.isEmpty())c.center("空",201,152,11,INK);
            int i=0;
            for(int screen:history){
                if(i==3)break;
                c.rect(157,114+27*i,89,23,4,i==0?SEA:BLUE);
                c.center((i==0?"栈顶  ":"")+PLANTS[screen],201,125+27*i,10,WHITE);i++;
            }
        }
        if(missing)tip("右栏不存在，打开失败。查看终端日志");
        else if(blocked)tip("返回栈为空，花卡没有回到上一页");
        else if(tablet)tip(main!=0?"选花后目录消失了，检查替换的容器":
                right!=0?"切回手机，连选两朵花再返回":"选择花卡，确认目录和详情同时可见");
        else if(main!=0)tip(previous==0&&main==1&&(f.passed&1)!=0?
                "点下一朵，再点花卡上的返回":"点花卡上的返回，观察页面和栈深");
        else if((f.passed&1)==0)tip("点兰花，再点花卡上的返回");
        else if((f.passed&2)==0)tip("切到平板，打开兰花详情");
        else tip("手机连选 · 玫瑰 → 下一朵 → 返回");
    }
}
