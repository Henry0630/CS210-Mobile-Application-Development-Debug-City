package city.debug.demo;

import java.util.ArrayList;

// Compile only with Civic.java and Field.java. The fake canvas registers
// the actual buttons drawn by the device so this test can tap by coordinate.
final class City {
    static final int PAPER=1,NAVY=2,MINT=3,SEA=4,BLUE=5,GOLD=6,WHITE=7,
        CORAL=8,SUB=9,RED=10,INK=11;
    float clock;
    record Hit(float x,float y,float w,float h,Runnable press) {}
    final ArrayList<Hit> hits=new ArrayList<>();
    void button(float x,float y,float w,float h,String s,int color,Runnable action){
        if(x<9||y<39||x+w>261||y+h>234||h<28)throw new AssertionError(s);
        hits.add(new Hit(x,y,w,h,action));
    }
    void rect(float x,float y,float w,float h,float r,int color){}
    void plate(float x,float y,float w,float h,int color){}
    void center(String s,float x,float y,float size,int color){}
    void label(String s,float x,float y,float size,int color,boolean bold,boolean centered){}
    void text(String s,float x,float y,float size,int color){}
    void line(float x,float y,float toX,float toY,float width,int color){}
    void fill(float x,float y,float w,float h,int color){}
    void dot(float x,float y,float radius,int color){}
}
final class District {
    final City c=new City();
    final Field f;
    final int id;
    final Civic device;
    int submissions;
    District(int n,int a,int b){
        id=n;f=new Field(n);f.seen=true;f.install(a,b);
        device=new Civic(this);
    }
    void submit(int i,Field.Result result){
        submissions++;
        f.recordTest(i,result);
    }
    void tap(int x,int y){
        c.hits.clear();c.clock+=0.25f;
        device.draw();
        for(City.Hit h:c.hits){
            if(x>=h.x()&&y>=h.y()&&x<h.x()+h.w()&&y<h.y()+h.h()){
                h.press().run();return;
            }
        }
        throw new AssertionError(id+" cannot tap "+x+","+y);
    }
}
public class CivicCheck {
    static void check(boolean condition){
        if(!condition)throw new AssertionError();
    }
    public static void main(String[] args){
        for(int n=6;n<=8;n++){
            int solutions=0;
            for(int a=0;a<3;a++)for(int b=0;b<3;b++){
                District d=new District(n,a,b);
                if(n==6){
                    d.tap(211,101); d.tap(218,60);
                    d.tap(180,101);
                    if(a==1){
                        check(d.submissions==1);
                        d.tap(164,139);d.tap(180,101);d.tap(164,176);
                    }
                }else if(n==7){
                    d.tap(46,94);d.tap(46,94);check(d.f.passed<=1);
                    d.tap(46,136); d.tap(46,178);
                }else{
                    d.tap(80,166);
                    if(a!=2){
                        check(d.submissions==0);
                        d.tap(80,99);
                    }
                    d.tap(151,60);d.tap(80,166);
                    d.tap(84,60);d.tap(80,132);
                    if(a!=2){
                        d.tap(80,178);d.tap(80,99);
                    }
                }
                check(d.submissions>=2);
                boolean expected=d.f.run(0).ok()&&d.f.run(1).ok()&&d.f.run(2).ok();
                check((d.f.passed==7)==expected);
                if(d.f.passed==7)solutions++;
            }
            check(solutions==1);
        }
        District rose=new District(8,1,2);
        rose.tap(151,60);rose.tap(80,132);check(rose.f.passed==2);
        rose.tap(80,166);check(rose.f.passed==2);
        rose.tap(84,60);rose.tap(80,132);rose.tap(80,178);
        rose.tap(80,99);check(rose.f.passed==6);
        rose.tap(80,99);check(rose.f.passed==7);
        System.out.println("PASS: 27 civic device configurations, actual touch handlers, two back pops");
    }
}
