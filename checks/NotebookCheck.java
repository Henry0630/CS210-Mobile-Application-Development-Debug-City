package city.debug.demo;
import java.util.*;
import static city.debug.demo.Notebook.*;

// A minimal drawing surface for the real Notebook callbacks. Compile in isolation.
class IntentPacket extends HashMap<String,String> {}
class District {
    static final int WORK=6;
    static final int[] skins=new int[9];
    int count(){return 0;}
    boolean done(int n){return false;}
    final ArrayList<String> captions=new ArrayList<>();
    void fit(String s,Object... rest){captions.add(s);}
}
class City {
    static final int IDE=5,PAPER=0,WHITE=1,MINT=2,NAVY=3,SEA=4,INK=5,DARK=6,GOLD=7,BLUE=8;
    int mode=IDE,auto,mask;
    float clock,bannerLeft,x,y,tx,ty;
    City prefs=this,art=this,g=this;
    District district=new District();
    Notebook notes=new Notebook(this);
    int getInt(String k,int d){return mask;}
    City edit(){return this;}
    City putInt(String k,int value){mask=value;return this;}
    City remove(String k){mask=0;return this;}
    void apply(){}
    String value(String v){return v==null?"null":v;}
    final List<String> values=new ArrayList<>();
    final Map<String,Runnable> buttons=new LinkedHashMap<>();
    String code;
    void button(int x,int y,int w,int h,String s,int col,Runnable tap){
        if(x<0||y<0||x+w>414||y+h>244||h<25)throw new AssertionError(s);
        buttons.put(s,tap);
    }
    void hit(int x,int y,int w,int h,Runnable tap){buttons.put("open"+(x/133+y/58*3-3),tap);}
    void mono(String s,Object... rest){code=s;}
    void center(String s,float x,float y,float size,int color){if(y==126||y==87)values.add(s);}
    void paint(){values.clear();buttons.clear();district.captions.clear();code=null;notes.draw();}
    void tap(String name){
        paint();
        Runnable button=buttons.get(name);
        if(button==null)throw new AssertionError(name+" missing: "+buttons.keySet());
        button.run();
    }
    void head(Object... args){} void plate(Object... args){} void label(Object... args){}
    void dot(Object... args){} void rect(Object... args){} void line(Object... args){}
    void person(Object... args){} void text(Object... args){} void cup(Object... args){}
}
public class NotebookCheck {
    static void eq(Object a,Object b){if(!Objects.equals(a,b))throw new AssertionError(a+" expected "+b);}
    static final String[] toggle={"换饮品","换按键","换地址","切换暂停","换屏宽","换排序","换屏宽","换楼栋","换设备"};
    static final String[][] old={{"拿铁","桃汁","null","2 秒","被遮住","查无此书","预约","无更新","兰花"},
                                {"拿铁","桃汁","null","2 秒","留了空隙","查无此书","缴费","无更新","只剩兰花"}};
    static final String[][] fixed={{"抹茶","桃汁","岛屿书店","14 秒","刚好对齐","飞鸟","预约","74 kW","玫瑰"},
                                  {"可可","苏打","春日花房","12 秒","刚好对齐","月光","预约","48 kW","目录＋兰花"}};
    public static void main(String[] args){
        City c=new City();Notebook n=c.notes;
        n.archive();c.tap("零基础入门");
        c.tap("发给厨房");c.paint();eq(c.values,List.of("抹茶","拿铁","拿铁"));
        c.tap("读取菜单");c.paint();eq(c.values,List.of("抹茶","抹茶","拿铁"));
        c.tap("发给厨房");c.paint();eq(c.values,List.of("抹茶","抹茶","抹茶"));
        n.back();eq(c.mode,INDEX);
        for(int id=0;id<9;id++){
            c.tap("open"+id);eq(c.mode,LESSON);
            for(int k=0;k<2;k++){
                if(k==1)c.tap(toggle[id]);
                c.tap("1   认识概念");c.paint();String src=c.code;
                c.tap("看看生活应用");c.paint();eq(c.district.captions.get(2).contains(Lessons.transfer[id]),true);
                c.tap("回到代码");c.paint();eq(c.code,src);
                c.tap("运行旧程序  ›");c.paint();eq(c.values.get(2),old[k][id]);
                c.tap("看看修复后  ›");c.paint();eq(c.values.get(2),fixed[k][id]);
                if(id==7)eq(c.district.captions.get(1).contains(c.values.get(0)),true);
            }
            c.tap("回图鉴");eq(c.mode,INDEX);
        }
        n.back();eq(c.mode,City.IDE);eq(c.mask,0);
        int lines=0;
        for(int id=0;id<9;id++){
            c.mode=id==0||id==2?City.IDE:District.WORK;
            int origin=c.mode;
            n.first(id);eq(c.mode,LESSON);c.tap("直接调试");eq(c.mode,origin);
            n.first(id);eq(c.mode,origin);
            int count=id==0?Jobs.LINES.length:id==2?Jobs.KEYS.length+1:Field.code[id].length;
            eq(Lessons.lines[id].length,count);
            for(int token=0;token<count;token++){
                n.explain(id,token);c.paint();
                eq(c.district.captions.get(0),Lessons.lines[id][token]);
                eq(c.code.isEmpty(),false);
                c.tap("看原理和例子");c.tap("零基础入门");n.back();eq(c.mode,LESSON);
                n.back();eq(c.mode,LINE);c.tap("回到刚才的代码");eq(c.mode,origin);
                lines++;
            }
        }
        eq(lines,49);eq(c.mask,511);c.notes=new Notebook(c);
        c.notes.first(0);eq(c.mode,District.WORK);
        c.notes.reset();eq(c.mask,0);c.notes.first(0);eq(c.mode,LESSON);
        System.out.println("PASS: 36 old/fixed outputs, 49 code explanations, basics, example toggles, return paths, first visits and reset");
    }
}
