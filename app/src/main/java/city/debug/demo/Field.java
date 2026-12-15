package city.debug.demo;

/** Small executable models of the street devices. No Android dependencies. */
final class Field {
    static final String[] names={"晴日咖啡","星泉售货机","风铃速递","河畔跑团","青禾公交","岛屿书店","市民大厅","社区电站","春日花房"};
    static final String[] titles={"总慢一杯","错接的按键","失踪的地址","停不下的秒表","挤掉的站名","错架的书","失踪的菜单","沉默的仪表","迷路的返回键"};
    static final String[] topic={"执行顺序","点击事件","Intent","生命周期","约束布局","Adapter","应用栏","Fragment","双屏与返回栈"};
    static final String[] story={"","我按了青柠键，掉下来的却是桃汁。能把三个按键都试一下吗？","",
        "我跑了 12 秒。转屏后秒表清零，离开再回来还会越走越快。",
        "换了窄屏后，站名把到站时间挤出去了。站名要贴齐时间栏。",
        "读者点了书名却打开另一本。排序和筛选后，位置也会变化。",
        "大厅的菜单没加载。换到小屏后，同一个入口也要打开同一项服务。",
        "我点了不同的楼栋，右边的用电仪表一直没跟着变。",
        "手机看完花卡，要能返回目录。平板上请保留左栏，右边显示详情。"};
    static final String[] hints={"","从被点击的 View 取 ID，再把它交给出货器。不要读上次的键。","",
        "重建时从 Bundle 恢复秒数和运行意图。离开时移除回调，手动暂停后不要自启。",
        "让站名宽度跟随两侧约束，末端连到时间栏的起点。",
        "从当前显示的适配器取出书，再传书的稳定 ID。行号会随排序改变。",
        "先加载服务菜单，再按 itemId 分派。屏幕宽度会改变按钮位置。",
        "列表通过宿主传递选中楼号，详情从自己的根视图查找仪表。",
        "按详情容器是否存在选择单栏或双栏。手机替换页面时把事务记入返回栈。"};
    static final String[][] tests={{},{"青柠","桃汁","苏打"},{},{"旋转重建","离开再回","暂停转屏"},
        {"窄屏","横屏","大字号"},{"出版年升序","降序","筛选后"},{"顶栏预约","更多缴费","更多预约"},
        {"东楼","西楼","南楼"},{"手机返回","平板选花","手机连选"}};
    // A selection changes an instruction, not the outcome of a quiz.
    static final String[][] parts={{},{"读取按键","上次的 ID","事件源 ID","固定青柠","出货操作","下一格","上一格","原编号"},{},
        {"重建状态","清零","仅秒数","秒数和开关","计时回调","叠加","按需启停","总是启动"},
        {"站名宽度","固定","0dp","包内容","右侧约束","父布局","无约束","时间左侧"},
        {"取书来源","原书架","固定首项","适配器","详情参数","行号","书籍 ID","固定 ID"},
        {"创建菜单","跳过","加载","空菜单","分派依据","位置","标题","菜单 ID"},
        {"传递楼号","未连接","固定东楼","宿主回调","查找仪表","列表根","详情根","旧视图"},
        {"目标容器","总用主栏","按屏适配","总用右栏","手机事务","直接替换","清空栈","入返回栈"}};
    static final String[][] code={{},{"id = lastId;","id = v.getId();","id = LIME;","vend(next(id));","vend(prev(id));","vend(id);"},{},
        {"sec = 0;","restoreSeconds(b);","restoreState(bundle);","postAgain();","syncTimer(running);","startTimer();"},
        {"width = 144dp","width = 0dp","width = wrap_content","endToEnd = parent","endToStart = unset","endToStart = time"},
        {"book = all[pos];","book = all[0];","book = adapter.getItem(pos);","open(pos);","open(book.id);","open(41);"},
        {"return false;","inflate(R.menu.services, m);","m.clear();","route(slot);","route(title);","route(item.getItemId());"},
        {"// no listener","host.select(EAST);","host.select(buildingId);","list.findViewById(meter);","root.findViewById(meter);","old.findViewById(meter);"},
        {"target = main;","target = dual ? right : main;","target = right;","tx.commit();","clearStack(); tx.commit();","tx.addToBackStack(null).commit();"}};
    final int id;
    int a,b,passed;
    boolean seen,deployed;
    int last, prior;
    // Keep compatibility with saved lab values from the chapter prototype.
    int encode(){return a+3*b+(seen?9:0)+18*passed;}
    void decode(int state){
        a=state%3;b=(state/3)%3;seen=state>=9;passed=state/18;
        deployed=seen&&(a!=0||b!=0||passed!=0);
    }
    void install(int left,int right){
        if(a!=left||b!=right)passed=0;
        a=left;b=right;deployed=true;
    }
    Field(int id){this.id=id;}
    void change(int slot,int value){
        install(slot==0?value:a,slot==1?value:b);
    }
    record Result(String expected,String actual,String trace,String note){
        boolean ok(){return expected.equals(actual);}
    }
    Result test(int i){
        return recordTest(i,run(i));
    }
    Result recordTest(int i,Result r){
        if(!r.ok()){seen=true;passed=0;}
        else if(seen&&deployed)passed|=1<<i;
        return r;
    }
    static final String[] books={"潮汐","飞鸟","月光"};
    static final int[] ids={41,73,92};
    static final int[][] shelves={{1,0,2},{2,0,1},{2,0}};
    static final int[] widths={146,204,171};
    int available(int i){return widths[i]-(i==2?68:44);}
    int labelWidth(int i){
        if(a==0)return 144;
        if(a==2)return i==2?160:112;
        return b==2?available(i):b==0?widths[i]:0;
    }
    Result book(int i,int pos){
        int selected=shelves[i][pos];
        int book=a==2?selected:a==0?pos:0;
        int key=b==1?ids[book]:b==0?pos:41;
        String found="查无此书";
        for(int k=0;k<3;k++)if(ids[k]==key)found=books[k];
        return new Result(books[selected],found,"位置 "+pos+" → "+books[book],"传入 ID  "+key);
    }
    Result run(int i){
        String input=tests[id][i];
        switch(id){
            case 1:{
                prior=last;
                int key=a==1?i:a==0?prior:0;
                last=i;
                int out=(key+(b==0?1:b==1?2:0))%3;
                String drink=tests[id][out];
                if(a==0 && out==i)drink+=" · 旧事件";
                return new Result(input,drink,"按 "+input+" → 读 "+tests[id][key],"槽 "+(out+1)+" · "+(a==0?"上次按键":a==2?"常量":"本次事件"));
            }
            case 3:{
                boolean paused=i==2,rotate=i!=1;
                int sec=rotate&&a==0?0:12;
                boolean wanted=!rotate||a!=2||!paused;
                int callbacks=b==2?1:!wanted?0:b==0&&!rotate?2:1;
                int background=!rotate&&b==0?3:0;
                int end=sec+background+callbacks*2;
                return new Result(paused?"12 秒":"14 秒",end+" 秒",rotate?"重建 → 恢复 "+sec+" 秒":"后台 3 秒 → 增加 "+background+" 秒",
                    "回调 × "+callbacks+"  ·  前台再过 2 秒");
            }
            case 4:{
                int w=labelWidth(i),space=available(i);
                return new Result(space+" dp",w+" dp","站名可用宽度 "+space+" dp",w>space?"越过时间栏":w==space?"两端对齐":"末端有空隙");
            }
            case 5:return book(i,i==2?1:0);
            case 6:{
                String target=i==1?"缴费":"预约";
                String out=a!=1?"无入口":b==2?target:b==0?(i==0?"预约":"缴费"):i==0?"预约":"未匹配";
                return new Result(target,out,a!=1?"菜单项 0 个":i==0?"顶栏  ·  预约":"更多  ·  "+(i==1?"Pay":"Book"),
                    a!=1?"尚未分发点击":"itemId  "+(i==1?"pay":"book"));
            }
            case 7:{
                int n=a==0?-1:a==1?0:i;
                int[] power={26,74,48};
                return new Result(power[i]+" kW",n<0||b!=1?"无更新":power[n]+" kW",
                    "宿主收到  "+(n<0?"空":tests[id][n]),b==1?"详情视图已绑定":b==0?"列表中没有仪表":"视图已销毁");
            }
            case 8:{
                boolean dual=i==1,right=a==2||a==1&&dual;
                String expect=dual?"目录＋兰花":i==0?"目录":"玫瑰";
                String actual=dual?(right?expect:"只剩兰花"):right?"缺少右栏":b==2?expect:"兰花";
                return new Result(expect,actual,dual?"平板 → 选兰花":i==0?"目录 → 兰花 → 返回":"玫瑰 → 兰花 → 返回",
                    right?"替换右栏":"替换主栏  ·  栈深 "+(b==2?i==2?2:1:0));
            }
            default:throw new IllegalArgumentException();
        }
    }
}
