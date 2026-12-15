package city.debug.demo;

import static city.debug.demo.City.*;
import static java.lang.Math.*;

/** Lane progress starts 120 pixels off the edge on either side. */
final class Traffic {
    private final City c;
    private static final int[] CROSSINGS={376,907};
    private static final String[] QUIPS={
            "滴滴！走斑马线呀！","哎哟，差点洒了咖啡！","过街也得看路呀！","先看车，再看代码！"
    };
    private static final float FLIGHT=.45f, STUN=.65f, SAFE=1.8f;
    private float age=SAFE, fromX,fromY, toX,toY;
    private int bumps, crossing=-1, entryBank;
    private float cheer;

    Traffic(City city){c=city;}

    void reset(){
        bumps=0;age=SAFE;cheer=0;crossing=-1;entryBank=0;
        float[] start={181,1010,460,680,741,352,1003,120};
        System.arraycopy(start,0,c.traffic,0,start.length);
    }

    private static int crossing(float x){
        for(int i:CROSSINGS)if(abs(x-i)<=24)return i;
        return -1;
    }
    private boolean free(){return c.mode==FREE && c.route<0;}
    boolean stunned(){return age<STUN;}
    float lift(){
        if(age>=FLIGHT)return 0;
        float t=age/FLIGHT;
        return round(4*t*(1-t)*17);
    }

    void drive(float dt){
        age=min(SAFE,age+dt);
        cheer=max(0,cheer-dt);
        if(age<STUN){
            float t=min(1,age/FLIGHT);
            float u=1-(1-t)*(1-t);
            c.x=fromX+(toX-fromX)*u;
            c.y=fromY+(toY-fromY)*u;
            // A new request for directions during recovery must not be discarded.
            if(c.auto<0){c.tx=c.x;c.ty=c.y;}
        }
        int n=c.delivery.done()?8:5;
        int stripe=crossing(c.x);
        boolean crossingNow=stripe>=0 && c.y>=218 && c.y<=338;
        for(int i=0;i<n;i++){
            boolean right=i%2==0;
            float travel=c.traffic[i],delta=dt*(right?58:65);
            float x=right?travel-120:1320-travel;
            int dir=right?1:-1;
            // A car already beyond the stop line clears the junction. The
            // following ones wait with their front bumpers behind that line.
            if(crossingNow){
                float room=(stripe-x)*dir-67;
                if(room>=0)delta=min(delta,room);
            }else if(c.auto>=0 && abs(c.y-(right?300:259))<46){
                float room=(c.x-x)*dir-43;
                if(room>=0)delta=min(delta,room);
            }
            for(int k=i%2;k<n;k+=2)if(k!=i){
                float gap=(c.traffic[k]-travel+1440)%1440;
                delta=min(delta,max(0,gap-76));
            }
            c.traffic[i]=(travel+delta)%1440;
        }
    }

    void check(){
        if(!free() || c.auto>=0 || age<SAFE){crossing=-1;return;}
        int stripe=crossing(c.x);
        if(stripe>=0){
            int bank=c.y<=233?-1:c.y>=323?1:0;
            if(crossing!=stripe){crossing=stripe;entryBank=bank;}
            else if(bank!=0 && entryBank!=bank){
                if(entryBank!=0){c.play(c.ok);cheer=1;}
                entryBank=bank;
            }
            return;
        }
        crossing=-1;
        if(c.y<=237||c.y>=321)return;
        int n=c.delivery.done()?8:5;
        for(int i=0;i<n;i++){
            boolean right=i%2==0;
            float x=right?c.traffic[i]-120:1320-c.traffic[i];
            // The player's feet and lower body overlap the car's bodywork.
            // Frame cap is 70 ms, so a single step cannot skip these bounds.
            if(abs(x-c.x)>32 || abs(c.y-(right?304:263))>16)continue;
            age=0;bumps++;cheer=0;
            fromX=c.x;fromY=c.y;
            toX=max(32,min(1168,c.x+(right?21:-21)));
            toY=right?336:223;
            c.tx=c.x;c.ty=c.y;c.walk=false;c.face=right?1:2;
            c.bannerLeft=0;c.play(c.horn);
            break;
        }
    }

    private void spark(float x,float y,int color){
        x=round(x);y=round(y);
        c.fill(x-2,y-5,4,10,NAVY);c.fill(x-5,y-2,10,4,NAVY);
        c.fill(x-3,y-3,6,6,NAVY);c.fill(x-1,y-4,2,8,color);
        c.fill(x-4,y-1,8,2,color);c.fill(x-2,y-2,4,4,color);
        c.fill(x-1,y-1,2,2,WHITE);
    }
    void draw(){
        if(!free())return;
        int stripe=crossing(c.x);
        if(stripe>=0 && c.y>=218 && c.y<=338){
            for(int y=243;y<=317;y+=9){
                c.fill(stripe-22,y-2,4,4,MINT);
                c.fill(stripe+19,y-2,4,4,MINT);
            }
        }
        if(age>=SAFE&&cheer<=0)return;
        boolean safe=cheer>0;
        float top=c.y-lift();
        if(!safe&&age<.32f){
            for(int i=0;i<8;i++){
                double a=i*PI/4;
                float r=12+age*85;
                c.fill(round(fromX+r*cos(a)),round(fromY-11+r*sin(a)),4,4,i%2==0?GOLD:WHITE);
            }
        }
        if(!safe&&age<1.35f){
            for(int i=0;i<3;i++){
                double a=age*8+i*2*PI/3;
                spark(c.x+(float)cos(a)*16,top-36+(float)sin(a)*5,i==0?CORAL:GOLD);
            }
        }
        float w=safe?88:132;
        float x=max(c.camX+8,min(c.camX+c.W-w-8,c.x-w/2));
        float y=round(top-75);
        c.plate(x,y,w,23,NAVY);
        c.rect(x+3,y+3,17,17,3,safe?MINT:CORAL);
        c.center(safe?"✓":"!",x+11.5f,y+11.5f,12,NAVY);
        c.center(safe?"安全过街":QUIPS[(bumps-1)%QUIPS.length],x+w/2+10,y+11.5f,10,WHITE);
    }
}
