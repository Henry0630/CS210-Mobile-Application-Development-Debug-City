package city.debug.demo;

import static city.debug.demo.City.*;

/** Street furniture anchored in the world. All quest and touch logic lives in District. */
final class Riverside {
    private static final int INK=0xff23344e, ICE=0xffc7f4f3, SKY=0xff478ba9,
            TEAL=0xff218984, OAK=0xff97533d, WOOD=0xffe7975a, CHERRY=0xffd4424d,
            CREAM=0xffffedbc, PLUM=0xffa760b1, LIME=0xffaee15f, TOMATO=0xfff66542;
    private static final int[] DRINKS={LIME,CORAL,ICE,GOLD,PLUM,MINT};
    private final District d;
    private final City c;
    private int tick;

    Riverside(District district){d=district;c=d.c;}

    void draw(){
        tick=(int)(c.clock*8);
        if(c.camX<105)vending(d.done(1));
        if(c.camY+c.H<307)return;
        if(c.camX+c.W>452)bus(d.done(4));
        if(c.camX<244)runners(d.done(3));
    }

    private void r(int x,int y,int w,int h,int color){c.fill(x,y,w,h,color);}
    private void frame(int x,int y,int w,int h,int color){
        r(x,y,w,h,INK);r(x+1,y+1,w-2,h-2,color);
    }

    private void vending(boolean on){
        c.g.save();c.g.translate(70,193);
        r(-15,-4,35,5,0x56362840);r(-11,1,28,2,0x38362840);
        // Cast feet, shaded side panel and the lacquered front.
        for(int x=-13;x<14;x+=19)r(x,-4,5,4,INK);
        frame(-16,-44,33,42,0xff973149);
        r(-14,-46,29,2,INK);r(-14,-44,29,3,CORAL);
        r(-15,-42,28,38,CHERRY);r(-15,-41,1,36,0xffff8872);
        r(12,-41,1,37,0xff92293e);r(14,-42,1,37,0xffc3454d);
        r(-13,-42,24,4,PAPER);r(-12,-41,9,2,CHERRY);
        r(0,-41,8,2,TEAL);
        // Three separate product rows, chrome strips and selector lights.
        frame(-14,-37,26,24,BLUE);
        for(int i=0;i<3;i++){
            int y=-35+7*i;
            for(int j=0;j<5;j++){
                int x=-12+j*5;
                r(x,y,3,4,DRINKS[(j+i*2)%DRINKS.length]);
                r(x+1,y-1,1,1,WHITE);r(x,y+1,2,1,WHITE);
                r(x+1,y+5,2,1,on?MINT:GOLD);
            }
            r(-13,y+4,24,1,ICE);
        }
        r(-12,-12,8,1,PAPER);
        frame(-12,-10,16,6,DARK);
        r(-11,-9,14,1,SKY);
        if(on)r(-8,-8,6,3,DRINKS[tick/16%3]);
        frame(5,-12,6,8,NAVY);
        r(6,-11,4,2,on?MINT:tick%8<5?CORAL:0xffb64349);
        r(6,-7,4,1,WHITE);
        c.g.restore();
    }

    private void bus(boolean on){
        c.g.save();c.g.translate(485,357);
        r(-26,-4,68,7,0x49362840);r(-20,3,58,1,0x38362840);
        // Glass enclosure, mullions and diagonal reflections.
        frame(-23,-34,52,33,SKY);
        for(int i=0;i<3;i++){
            int x=-21+16*i;
            r(x,-31,15,28,0xff8ad1d5);
            r(x+1,-30,13,19,0xffafe7df);
            for(int k=0;k<9;k++)r(x+10-k,-28+k,3,2,0xffd6f3e6);
            r(x,-14,15,2,PAPER);r(x+1,-7,13,4,TEAL);
        }
        // Route poster and colored stations.
        frame(-18,-27,12,15,PAPER);
        r(-16,-25,8,2,TEAL);r(-15,-22,1,8,SKY);
        for(int i=0;i<3;i++){
            r(-16,-22+i*3,3,2,i==1?TOMATO:TEAL);
            r(-12,-22+i*3,4,1,SKY);
        }
        // Slatted bench.
        for(int i=0;i<2;i++){
            r(-12+i*23,-8,3,8,INK);
            frame(-16,-12+i*5,35,5,OAK);
            r(-15,-11+i*5,33,2,WOOD);
        }
        for(int x=-24;x<=25;x+=49){
            frame(x,-34,5,34,SKY);
            r(x+1,-29,1,23,ICE);r(x-1,-4,7,4,INK);
        }
        // Projecting glazed canopy, warm fascia and bus pictogram.
        for(int j=0;j<4;j++){
            r(-23-j,-43+2*j,52+2*j,4,INK);
            r(-22-j,-42+2*j,50+2*j,2,TEAL);
            for(int i=0;i<4;i++)r(-18-j+13*i,-42+2*j,9,2,0xff61c4b5);
        }
        frame(-27,-36,60,7,GOLD);r(-25,-35,56,1,PAPER);
        frame(-22,-42,18,12,TEAL);
        r(-19,-40,12,7,PAPER);r(-18,-39,10,3,TEAL);
        r(-17,-35,2,1,GOLD);r(-11,-35,2,1,GOLD);
        r(-17,-33,2,2,INK);r(-11,-33,2,2,INK);
        // Electronic timetable mounted on a post along the outer edge.
        frame(35,-33,4,33,SKY);r(33,-3,8,3,INK);
        frame(7,-31,36,19,TEAL);r(9,-29,32,15,DARK);
        c.center("青禾公交",25,-25,6.4f,CREAM);
        c.center(on?"3 分钟":"-- 分钟",25,-18,6.4f,on?MINT:CORAL);
        if(on)r(9+tick%28,-14,4,1,MINT);
        c.g.restore();
    }

    private void cone(int x,int y){
        r(x-5,y-1,11,2,INK);
        r(x-4,y-3,9,2,TOMATO);
        r(x-3,y-5,7,2,PAPER);
        r(x-2,y-8,5,3,TOMATO);
        r(x-1,y-10,3,2,PAPER);
        r(x-1,y-11,3,1,TOMATO);
    }

    private void runners(boolean on){
        // Two painted lanes along the water, tapering to unpainted paving.
        r(169,327,66,29,0xffc5674b);
        for(int i=0;i<2;i++){
            int y=328+i*14;
            r(170,y,64,13,0xffea825d);
            r(171,y,62,1,0xfff89972);
            for(int x=206;x<=218;x+=12)for(int k=0;k<5;k++){
                r(x+k,y+2+k,3,1,CREAM);r(x+k,y+10-k,3,1,CREAM);
            }
        }
        for(int i=0;i<3;i++)r(169,327+14*i,66,1,PAPER);
        for(int i=0;i<2;i++)for(int j=0;j<10;j++)
            r(182+3*i,327+j*3,3,3,(j+i)%2==0?INK:PAPER);
        r(181,327,1,30,PAPER);r(188,327,1,30,PAPER);
        // A starter's flag and cones mark the crossing point.
        frame(172,304,3,24,SKY);
        r(174,305,15,10,INK);
        for(int i=0;i<5;i++)for(int j=0;j<3;j++)if((i+j)%2==0)
            r(174+i*3,305+j*3,3,3,PAPER);
        r(171,302,5,3,GOLD);
        cone(173,329);cone(173,357);cone(232,357);
        float phase=c.clock*11;
        int stride=(int)(c.clock*23)%94;
        int pos=on?189+Math.min(stride,94-stride):194;
        c.art.person(c.g,pos,339,6,on&&stride>47?1:2,on?phase:0);
        c.art.person(c.g,216,353+(int)Math.round(Math.sin(phase*.58)),4,1,0);
        // The spectator waves two tiny pennants.
        int lift=(int)Math.round(Math.sin(phase*.58)*2);
        for(int side=-1;side<=1;side+=2){
            int x=216+side*10;
            r(x,331+lift,1,11,INK);
            r(x+(side<0?-5:0),330+lift,6,5,on?MINT:GOLD);
            r(x+(side<0?-3:1),331+lift,3,1,WHITE);
        }
    }
}
