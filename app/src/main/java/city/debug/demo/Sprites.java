package city.debug.demo;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;

/** Small, hand-pixelled actors. Each pose is rasterized at world resolution only once. */
final class Sprites {
    private static final int INK = 0x1b2b44, TROUSER = 0x38476b, IVORY = 0xfff8dc,
            MINT = 0x69feca, GLASS = 0x275273, LIGHT = 0xaaf5ff, GOLD = 0xffc546;
    // Hair, hair glint, clothing shadow, main cloth, light, accessory
    private static final int[][] STYLES = {
            {0x344263,0x55688c,0x254bbb,0x1686ff,0x63e2ff,0xffb13d}, // engineer
            {0x734035,0xb96340,0x903d31,0xbd5037,0xf48752,0xffe2a7}, // barista
            {0x4f3732,0x885042,0xc86121,0xffb120,0xffe777,0x2875a5}, // dispatcher
            {0x313450,0x4d5377,0x295f67,0x2ab697,0x84ecb5,0xfff3c4},
            {0x8f4935,0xe58443,0xa63258,0xef5365,0xff9c82,0xffdc9f},
            {0x8a96ac,0xd3dada,0x4d4990,0x8c6ac5,0xc59aec,0x6ce4d0},
            {0x3f3048,0x6d4860,0xae7c4f,0xffdba4,0xffffd0,0x34858a},
            {0xb25f46,0xfa965b,0x33619b,0x5199be,0xace9e7,0xf3ecbe},
            {0x433d46,0x78534f,0xa75e30,0xe68533,0xffca51,0x9de4ec},
            {0x995947,0xe69862,0x67507a,0xc06aa8,0xfbafbd,0xb5f5de},
            {0x334255,0x626d79,0x146463,0x0aad82,0x6feaac,0xffcb4a} // parcel courier
    };
    private final Bitmap[] poses = new Bitmap[STYLES.length * 4 * 3];
    private final Bitmap[] cars = new Bitmap[8];
    private final Bitmap[] devices = new Bitmap[8];
    private final Paint pixel = new Paint(0);
    private final Canvas tile = new Canvas();

    private void start(Bitmap[] cache, int key, int w, int h, int top, boolean flip) {
        Bitmap image = Bitmap.createBitmap(w,h,Bitmap.Config.ARGB_8888);
        image.setDensity(Bitmap.DENSITY_NONE);
        cache[key] = image;
        tile.setBitmap(image);
        tile.translate(w / 2f,top);
        if (flip) tile.scale(-1,1);
    }

    private void r(int x,int y,int w,int h,int rgb) {
        pixel.setColor(rgb | 0xff000000);
        tile.drawRect(x,y,x+w,y+h,pixel);
    }

    private void shadow(int x,int y,int w,int h) {
        pixel.setColor(0x4135264e);
        tile.drawRect(x,y+1,x+w,y+h-1,pixel);
        tile.drawRect(x+3,y,x+w-3,y+1,pixel);
        tile.drawRect(x+3,y+h-1,x+w-3,y+h,pixel);
    }

    void person(Canvas c,float x,float y,int type,int dir,float walk) {
        int t = Math.floorMod(type,STYLES.length);
        int d = dir & 3;
        double swing = Math.sin(walk);
        int step = swing > .46 ? 1 : swing < -.46 ? -1 : 0;
        int key = (t*4+d)*3+step+1;
        if (poses[key] == null) {
            start(poses,key,32,40,35,d == 1);
            shadow(-7,-2,18,5);
            body(t,d,step);
            if (step != 0) tile.translate(0,-1);
            head(t,d);
        }
        c.drawBitmap(poses[key],Math.round(x)-16,Math.round(y)-35,null);
    }

    private static int skin(int t) {
        if (t == 3 || t == 6 || t == 10) return 0xd88a5e;
        return t == 1 || t == 4 || t == 9 ? 0xffdab1 : 0xffc28a;
    }

    private void body(int t,int dir,int step) {
        int[] s = STYLES[t];
        boolean side = dir == 1 || dir == 2, back = dir == 3;
        int hand = skin(t);
        int lift = step == 0 ? 0 : 1;
        for (int i=-1; i<=1; i+=2) {
            int x = side ? (step == 0 ? i : 3*i) : 3*i;
            int y = step*i > 0 ? -2 : 0;
            r(x-2,-6-lift,4,6+y+lift,INK);
            r(x-1,-5-lift,2,3+lift,TROUSER);
            r(x-2,y-3,5,3,INK);
            r(x-1,y-2,3,1,i < 0 ? 0xb3bfcb : IVORY);
        }
        tile.save();
        tile.translate(0,-lift);
        int width = side ? 5 : 6;
        r(-width,-15,width*2,11,INK);
        r(-width+1,-14,width*2-2,9,s[2]);
        r(-width+1,-14,width*2-3,7,s[3]);
        r(-width+1,-13,2,6,s[4]);
        r(-width+2,-6,width*2-4,1,s[3]);
        if (!side) {
            for (int i=-1;i<=1;i+=2) {
                int x = i < 0 ? -8 : 4;
                int y = -13+i*step;
                r(x,y,4,8,INK);
                r(x+1,y,2,5,t == 1 ? IVORY : s[3]);
                r(x+1,y,2,2,t == 1 ? 0xffefd2 : s[4]);
                r(x+1,y+5,2,2,hand);
            }
            if (!back) {
                r(-2,-14,4,3,IVORY);
                r(-1,-12,2,5,s[2]);
                r(-1,-11,1,4,s[4]);
            }
            if (t == 0) {
                if (back) {
                    r(-5,-14,10,9,INK); r(-4,-13,8,7,0xb35a2e);
                    r(-4,-13,7,4,0xf79636); r(-3,-13,5,1,GOLD);
                    r(-1,-10,2,2,IVORY); r(-3,-7,6,1,GOLD);
                } else {
                    r(-5,-14,2,6,INK); r(3,-14,2,6,INK);
                    r(-5,-13,1,4,s[5]); r(3,-13,1,4,s[5]);
                    r(1,-10,3,3,IVORY); r(1,-10,3,1,0x40dfc1);
                }
            } else if (t == 1) {
                r(-5,-14,10,9,0xf7d59e);
                r(-3,-14,6,5,s[3]); r(-5,-10,10,5,s[3]);
                r(-4,-6,8,1,s[2]); r(-2,-10,4,2,s[4]);
                r(-1,-13,2,2,IVORY);
            } else if (t == 2 || t == 6) {
                for (int i=0;i<7;i++) r(2-i,-14+i,2,2,INK);
                r(-7,-10,7,6,INK); r(-6,-9,5,4,s[5]); r(-5,-8,3,1,IVORY);
            } else if (t == 10 && back) {
                parcel(-6,-14);
            } else {
                r(-4,-13,8,2,s[5]); r(2,-12,2,3,s[5]);
            }
        } else {
            if (t == 0 || t == 2) {
                r(-8,-14,6,10,INK); r(-7,-13,4,8,t == 0 ? 0xc96832 : GLASS);
                r(-7,-13,4,4,s[5]); r(-6,-13,2,1,IVORY);
                r(-6,-8,2,2,s[5]);
            }
            if (t == 10) parcel(-12,-14);
            if (t == 1) r(2,-14,2,7,IVORY);
            r(-3,-14,5,6,INK); r(-2,-13,3,4,s[3]);
            int arm = -2+step*3;
            r(arm,-12,5,7,INK);
            r(arm+1,-12,3,4,t == 1 ? IVORY : s[3]);
            r(arm+1,-12,3,1,s[4]); r(arm+1,-8,3,2,hand);
        }
        tile.restore();
    }

    private void parcel(int x,int y) {
        r(x,y,11,10,INK); r(x+1,y+1,9,8,0xca7032); r(x+1,y+1,8,6,0xefa953);
        r(x+4,y+1,2,4,0xffeb9b); r(x+2,y+5,3,2,IVORY);
    }

    private void head(int t,int dir) {
        int[] s = STYLES[t];
        int hair = s[0], face = skin(t);
        boolean side = dir == 1 || dir == 2;
        boolean cap = t == 2 || t == 10 || t == 7;
        boolean longHair = t == 1 || t == 4 || t == 7 || t == 9;
        if (longHair) {
            r(-8,-22,side ? 6 : 16,9,INK);
            r(-7,-21,4,7,hair);
            if (!side) r(3,-21,4,7,hair);
        }
        if (t == 1 || t == 9) {
            r(-8,-31,7,6,INK); r(-9,-30,9,4,INK); r(-7,-32,5,2,INK);
            r(-8,-30,7,3,hair); r(-7,-31,5,2,s[1]); r(-8,-28,6,1,s[5]);
        }
        r(-5,-30,10,16,INK); r(-7,-28,14,13,INK);
        r(-8,-27,16,10,INK); r(-9,-23,18,5,INK);
        r(-5,-29,10,13,hair); r(-6,-27,12,11,hair); r(-7,-26,14,8,hair);
        if (t == 0 || t == 3 || t == 6) {
            r(-4,-31,2,3,INK); r(-5,-31,2,1,INK); r(-2,-32,3,4,INK);
            r(0,-31,2,1,INK); r(-2,-30,2,2,hair); r(-9,-26,4,2,INK);
            r(-8,-25,3,3,hair);
        }
        r(-5,-27,8,2,s[1]); r(-3,-28,5,1,s[1]); r(-6,-26,2,3,s[1]);
        if (dir != 3) {
            int blush = face == 0xd88a5e ? 0xb85c4c : 0xf2896a;
            if (side) {
                r(1,-23,6,7,face); r(0,-19,5,4,face); r(6,-22,2,4,face);
                r(-2,-21,3,4,INK); r(-2,-20,3,3,face); r(-1,-19,1,1,blush);
                r(1,-24,2,3,hair); r(2,-23,1,3,hair); r(5,-22,2,3,INK);
                r(5,-22,1,1,IVORY); r(7,-18,1,2,INK); r(5,-16,2,1,INK);
                r(3,-19,2,1,blush);
                if (t == 0) { r(-5,-23,4,2,GOLD); r(-4,-22,2,1,IVORY); }
            } else {
                r(-6,-23,12,7,face); r(-4,-18,8,3,face);
                r(-8,-21,2,3,face); r(6,-21,2,3,face);
                r(-6,-23,12,1,blush); r(-5,-24,2,3,hair);
                r(-1,-24,2,2,hair); r(0,-23,2,2,hair); r(5,-24,1,4,hair);
                r(-4,-21,2,3,INK); r(2,-21,2,3,INK);
                r(-4,-21,1,1,IVORY); r(2,-21,1,1,IVORY);
                r(-5,-18,2,1,blush); r(3,-18,2,1,blush); r(-1,-17,2,1,0xae5442);
                if (t == 5 || t == 8) {
                    r(-6,-21,12,1,INK);
                    for (int x : new int[]{-6,1}) {
                        r(x,-21,1,4,INK); r(x+4,-21,1,4,INK); r(x,-18,5,1,INK);
                    }
                }
                if (t == 0) { r(-7,-24,3,2,GOLD); r(-6,-24,1,1,IVORY); }
            }
        } else {
            r(-7,-21,14,4,hair); r(-6,-18,12,2,hair);
            r(-5,-21,2,3,s[1]); r(-3,-20,2,1,s[1]);
        }
        if (cap) {
            r(-5,-31,10,3,INK); r(-7,-29,14,5,INK); r(-8,-27,16,4,INK);
            r(-5,-30,10,6,s[3]); r(-6,-28,12,4,s[3]); r(-7,-26,14,2,s[3]);
            r(-4,-30,7,1,s[4]); r(-6,-28,3,2,s[4]); r(-7,-25,14,1,s[2]);
            if (dir != 3) {
                r(side ? 2 : -7,-25,side ? 9 : 14,3,INK);
                r(side ? 3 : -6,-25,side ? 7 : 12,2,s[2]);
                r(side ? 3 : -6,-25,side ? 7 : 12,1,s[4]);
                r(side ? 3 : -2,-29,side ? 2 : 4,3,IVORY);
            } else { r(-3,-26,6,2,INK); }
        }
        if (t == 1 || t == 4) {
            r(-7,-26,4,2,s[5]); r(-6,-27,2,4,s[5]); r(-6,-26,2,2,IVORY);
        }
    }

    private static final int[][] BODYWORK = {
            {0xc46432,0xffb427,0xffdf70}, // taxi
            {0x923749,0xf35b54,0xff9977},
            {0x22898f,0x46c9c2,0x96f2dc},
            {0x8197ab,0xe5ebdf,0xffffe9}
    };

    void car(Canvas c,float x,float y,int type,boolean right) {
        int t = type & 3, key = t*2 + (right ? 1 : 0);
        if (cars[key] == null) {
            start(cars,key,68,42,21,!right);
            vehicle(t);
        }
        c.drawBitmap(cars[key],Math.round(x)-34,Math.round(y)-21,null);
    }

    private void vehicle(int t) {
        int low = BODYWORK[t][0], body = BODYWORK[t][1], light = BODYWORK[t][2];
        boolean van = t == 3;
        shadow(-26,8,57,8);
        // Tyres and bumpers
        r(-26,1,53,10,INK); r(-28,3,57,6,INK);
        r(-27,3,55,5,body); r(-26,7,53,2,low); r(-26,9,53,1,GLASS);
        // Roof and cabin
        int back = t == 2 ? -24 : -20;
        r(back,-8,6-back,14,INK); r(back+3,-11,2-back,3,INK);
        r(back+5,-13,-back,6,INK); r(back+7,-14,-3-back,1,INK);
        r(back+1,-7,4-back,12,body); r(back+4,-10,-back,7,body);
        r(back+6,-12,-back,5,light); r(back+8,-13,-4-back,2,light);
        r(back+6,-9,-back,2,body);
        // Slanted windshield, side reflections
        for (int i=0;i<12;i++) {
            int edge = 4+i;
            r(edge,-13+i,4,6,INK);
            r(edge-1,-12+i,4,5,light);
            r(edge-1,-11+i,3,4,i < 4 ? GLASS : 0x5494b0);
            r(edge-2,-9+i,4,2,INK);
        }
        r(back+3,-7,-back,8,INK); r(back+4,-6,-10-back,6,GLASS);
        r(back+5,-6,-11-back,3,0x5494b0); r(back+6,-6,4,1,LIGHT);
        r(-4,-7,9,8,INK); r(-3,-6,8,6,GLASS);
        for (int i=0;i<6;i++) {
            r(3,-6+i,3+i,1,INK);
            r(2,-6+i,3+i,1,i < 3 ? 0x5191ad : GLASS);
            r(-2+i,-6+i,2,1,0x8acacf);
        }
        r(back+3,1,28,1,light); r(-6,2,1,6,low);
        r(-4,3,3,1,INK); r(10,3,1,4,low);
        // Bonnet, front and tail lights
        r(14,-2,10,7,INK); r(16,-1,10,5,INK); r(15,0,12,7,body);
        r(17,0,7,1,light); r(15,1,11,1,light);
        r(-27,-2,9,7,INK); r(-26,-1,8,5,body); r(-26,-1,6,1,light);
        r(-27,2,4,3,0xe9434b); r(-27,2,3,1,0xff9975);
        r(22,3,6,3,INK); r(23,3,4,2,IVORY); r(26,7,2,1,IVORY);
        r(8,0,5,3,INK); r(9,0,3,2,light);
        if (t == 0) {
            r(-10,-17,10,4,INK); r(-9,-16,8,3,IVORY); r(-7,-15,4,1,low);
            for(int i=0;i<8;i++) r(-9+2*i,5+i%2,2,1,INK);
        }
        if (van) {
            r(-28,-13,29,22,INK); r(-26,-16,27,4,INK);
            r(-27,-12,27,20,body); r(-25,-15,25,4,light);
            r(-27,-11,27,1,low); r(-27,4,27,4,0x139385);
            r(-27,4,27,1,MINT); r(-27,3,2,3,0xe9434b);
            r(-18,-9,11,11,0x137674); r(-16,-8,8,8,GOLD);
            r(-13,-8,2,4,IVORY); r(-23,-6,5,2,0x139385); r(-21,-3,3,1,0x139385);
        }
        for(int x : new int[]{-17,16}) {
            r(x-6,7,12,4,INK); r(x-5,6,10,7,INK); r(x-3,5,6,9,INK);
            r(x-3,8,6,4,0x91a5b3); r(x-2,7,4,6,0x91a5b3);
            r(x-2,7,4,2,IVORY); r(x-1,9,2,2,TROUSER);
        }
    }

    void machine(Canvas c,float x,float y,boolean delivery,boolean fixed,float time) {
        int key = (delivery ? 4 : 0)+(fixed ? 2 : 0)+((int)(time*2.5f)&1);
        if (devices[key] == null) {
            start(devices,key,36,40,35,false);
            kiosk(delivery,fixed,(key&1)!=0);
        }
        c.drawBitmap(devices[key],Math.round(x)-18,Math.round(y)-35,null);
    }

    private void kiosk(boolean delivery,boolean fixed,boolean on) {
        shadow(-11,-3,28,6);
        int trim = delivery ? 0xffb226 : 0xed754b;
        int signal = fixed ? MINT : 0xff685e;
        int led = on ? signal : (fixed ? 0x278c81 : 0x982f49);
        r(-11,-5,22,5,INK); r(-9,-6,18,4,0x647b96);
        r(-10,-3,20,1,0xacc7d3);
        if (!delivery) {
            r(-7,-14,14,11,INK); r(-6,-13,12,9,0x6a8296);
            r(-5,-11,9,6,0xb6cdd1); r(-5,-8,9,3,IVORY);
        }
        int bottom = delivery ? -3 : -10;
        r(-10,-32,20,32+bottom,INK); r(-12,-30,24,29+bottom,INK);
        r(-9,-31,18,30+bottom,IVORY); r(-11,-29,22,28+bottom,0xa4bdc8);
        r(-11,-29,19,27+bottom,IVORY); r(-10,-30,20,1,0xfffdf4);
        r(-11,-29,22,3,trim); r(-11,-29,19,1,0xffd966);
        r(7,-29,4,3,INK); r(8,-29,2,2,led);
        r(-10,-25,18,delivery ? 11 : 13,INK);
        r(-9,-24,16,delivery ? 9 : 11,delivery ? 0x19405b : 0x234b60);
        r(-9,-24,16,1,0x487288);
        if (!fixed) {
            for(int i=0;i<7;i++) r(-1-i/2,-23+i,1+i/2*2,1,signal);
            r(-1,-21,1,2,INK); r(-1,-18,1,1,INK);
            if (on) { r(-8,-22,2,1,GOLD); r(4,-22,2,1,GOLD); }
        } else {
            for(int i=0;i<3;i++) r(-6+i,-20+i,2,2,MINT);
            for(int i=0;i<6;i++) r(-3+i,-18-i,2,2,MINT);
        }
        if (delivery) {
            for (int i=0;i<2;i++) {
                int x = -10+i*9;
                r(x,-13,9,9,INK); r(x+1,-12,7,7,trim);
                r(x+1,-12,7,1,GOLD); r(x+5,-9,2,1,INK);
            }
        } else {
            r(-5,-12,8,1,0x567080); r(5,-12,2,1,led);
        }
    }
}
