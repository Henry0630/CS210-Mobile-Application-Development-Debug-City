package city.debug.demo;

/** Compile in isolation with Traffic.java. No platform SDK required. */
class City {
    static final int FREE=0,NAVY=1,GOLD=2,MINT=3,CORAL=4,WHITE=5;
    final int horn=1,ok=2;
    float x,y,tx,ty,camX,camY,W=606,route=-1,bannerLeft;
    float[] traffic=new float[8];
    int face,mode,auto=-1,horns,cheers;
    boolean walk;
    final Delivery delivery=new Delivery();
    static class Delivery { boolean open; boolean done(){return open;} }
    void play(int sound){if(sound==horn)horns++;else if(sound==ok)cheers++;}
    void fill(float x,float y,float w,float h,int color){}
    void rect(float x,float y,float w,float h,float r,int color){}
    void plate(float x,float y,float w,float h,int color){}
    void center(String s,float x,float y,float size,int color){}
}

public class TrafficCheck {
    static void expect(boolean b,String msg){if(!b)throw new AssertionError(msg);}
    public static void main(String[] args){
        City c=new City();Traffic t=new Traffic(c);
        for(int lane=0;lane<2;lane++){
            t.reset();c.horns=0;
            c.delivery.open=lane==1;
            c.y=lane==0?300:259;c.x=268;
            c.traffic[lane]=lane==0?388:1052;
            c.auto=11;t.check();c.auto=-1;
            c.route=1;t.check();c.route=-1;
            c.mode=6;t.check();c.mode=City.FREE;
            expect(c.horns==0,"UI, delivery and guided walking should never trigger a collision");
            t.check();t.draw();
            expect(t.stunned()&&c.horns==1,"impact triggers one horn and recovery");
            for(int i=0;i<10;i++){t.drive(.02f);t.check();t.draw();}
            expect(t.lift()>12,"bounce height");
            c.auto=15;c.tx=520;c.ty=336;
            for(int i=0;i<10;i++){t.drive(.06f);t.check();t.draw();}
            expect(!t.stunned()&&c.horns==1&&t.lift()==0,"recovers");
            expect(c.tx==520&&c.ty==336,"preserve new route");c.auto=-1;
            expect(lane==0?c.y>=323:c.y<=233,"lands safely on pavement");
            c.x=lane==0?c.traffic[0]-120:1320-c.traffic[1];c.y=lane==0?300:259;
            t.check();expect(c.horns==1,"brief immunity");
            for(int i=0;i<20;i++)t.drive(.06f);
            c.x=268;c.traffic[lane]=lane==0?388:1052;
            t.check();expect(c.horns==2,"immunity expires");
        }
        for(int crossing:new int[]{376,907}){
            t.reset();c.horns=c.cheers=0;
            c.x=crossing;c.y=223;t.check();
            c.traffic[0]=crossing+120-83;
            c.traffic[1]=1320-crossing-83;
            for(int i=0;i<55;i++){t.drive(.02f);c.y+=2;t.check();t.draw();}
            expect(c.horns==0&&c.cheers==1,"crossing protected, chime once");
            expect(c.traffic[0]-120<=crossing-67&&1320-c.traffic[1]>=crossing+67,"stop line");
        }
        t.reset();c.x=268;c.y=217;c.horns=0;
        for(int i=0;i<40;i++){
            t.drive(.02f);if(i>=10&&!t.stunned())c.y+=2;
            t.check();t.draw();
        }
        expect(c.horns==1,"spawn route road hit");
        System.out.println("PASS: both lanes, safe recovery, immunity, guided walk, inactive UI, two crossings, horn and crossing reward");
    }
}
