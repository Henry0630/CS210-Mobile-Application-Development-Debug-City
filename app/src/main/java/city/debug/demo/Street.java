package city.debug.demo;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Typeface;

import java.util.Random;

/** Scenery is baked once per shop state. Only the breeze, lights and water tick. */
final class Street {
    private static final int INK = 0x283954, TILE = 0xffe3b9, MILK = 0xfff5d9;
    private static final int GOLD = 0xffc456, DARK = 0x293144;
    private static final int W = 1200, H = 430, SCALE = 2;
    private static final int BOOKS = 1<<5, OFFICE = 1<<6, POWER = 1<<7, FLOWERS = 1<<8;
    private final Paint px = new Paint();
    private final Paint font = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Random dice = new Random();
    private Canvas c;
    private Bitmap block, foreground;
    private int state = -1;

    Street() {
        font.setTypeface(Typeface.DEFAULT_BOLD);
        font.setFakeBoldText(true);
        font.setTextAlign(Paint.Align.CENTER);
        px.setFilterBitmap(false);
    }

    void draw(Canvas canvas, float time, boolean cafeOpen, boolean deliveryOpen, int mask) {
        int next = (cafeOpen ? 1 : 0) | (deliveryOpen ? 2 : 0) | (mask & (BOOKS|OFFICE|POWER|FLOWERS));
        if (next != state) {
            dice.setSeed(210);
            block = Bitmap.createBitmap(W*SCALE, H*SCALE, Bitmap.Config.ARGB_8888);
            block.setDensity(Bitmap.DENSITY_NONE);
            c = new Canvas(block);
            c.scale(SCALE, SCALE);
            ground();
            skyline();
            corner();
            cafe(cafeOpen);
            books((mask&BOOKS)!=0);
            depot(deliveryOpen);
            flowers((mask&FLOWERS)!=0);
            hall((mask&OFFICE)!=0);
            station((mask&POWER)!=0);
            furniture();
            if(foreground==null)bakePromenade();
            state = next;
        }
        c = canvas;
        c.save();
        c.scale(1f/SCALE, 1f/SCALE);
        px.setColor(0xffffffff);
        c.drawBitmap(block, 0f, 0f, px);
        c.restore();
        animate(time, cafeOpen, deliveryOpen);
        c = null;
    }

    private void b(int x, int y, int w, int h, int color) {
        px.setColor(color | 0xff000000);
        c.drawRect(x, y, x+w, y+h, px);
    }

    private void shade(int x, int y, int w, int h, int alpha) {
        px.setColor((alpha << 24) | 0x293359);
        c.drawRect(x, y, x+w, y+h, px);
    }

    private void plate(int x, int y, int w, int h, int color) {
        b(x+1,y,w-2,h,INK); b(x,y+1,w,h-2,INK);
        b(x+2,y+2,w-4,h-4,color);
    }

    private void text(String s, int x, int y, float size, int color) {
        font.setTextSize(size);
        font.setColor(0xff000000 | color);
        c.drawText(s, x, y, font);
    }

    private void ground() {
        b(0,0,W,H,0xf2cda0);
        // Limestone paving. Subtle joints leave the play area quiet.
        for (int row=0; row<2; row++) {
            int start = row==0 ? 157 : 324;
            for (int y=start; y<(row==0 ? 228 : 375); y+=12) {
                for (int x=-24; x<W; x+=24) {
                    int i=x+((y/12)%2)*12;
                    b(i,y,23,11, dice.nextInt(4)==0 ? 0xf9deb2 : TILE);
                    b(i,y,23,1,0xffeec8);
                    if (dice.nextBoolean()) b(i+2+dice.nextInt(15), y+3+dice.nextInt(5), 3,1,0xf1cea0);
                }
            }
        }
        // Warm shadow at upper shopfronts and steps.
        shade(0,157,W,15,38);
        for (int i=0; i<8; i++) shade(0,172+i*2,W-3*i,2,25-i*3);
        for (int x=0;x<W;x+=12) {
            if ((x>345 && x<406)||(x>876 && x<937)) continue;
            b(x,223,11,5,0xeeb773);
            b(x,224,10,1,0xffd683); b(x,226,10,1,0xffd683);
        }
        b(0,229,W,8,0x86756e);
        b(0,235,W,2,0x515263);
        b(0,321,W,3,0x988877);
        for (int x=0; x<W; x+=20) {
            b(x,229,19,4,0xf5e3c6); b(x,229,19,1,MILK);
            b(x,233,19,2,0xb2947b); b(x,322,19,3,0xf8e4c3);
        }
        b(0,237,W,84,0x566581);
        b(0,239,W,78,0x61738b);
        b(0,244,W,70,0x677893);
        for (int i=0;i<705;i++) {
            b(dice.nextInt(W), 239+dice.nextInt(80), 1+dice.nextInt(4), 1,
                dice.nextBoolean()?0x63738d:0x6e809a);
        }
        for (int x=6; x<W; x+=41)
            if ((x<316 || x>412)&&(x<847 || x>943)) b(x,278,22,2,0xffda89);
        for (int y: new int[]{243,313}) {
            b(0,y,342,2,0xdce7e4); b(410,y,463,2,0xdce7e4); b(941,y,W-941,2,0xdce7e4);
        }
        for (int x: new int[]{38,224,477,706,831,983,1150}) {
            b(x,237,15,5,0x39455d);
            for (int i=0; i<6; i++) b(x+2+i*2,238,1,3,0x8390a5);
        }
        for(int mid:new int[]{376,907}) {
            for(int y=241;y<320;y+=9) {
                b(mid-22,y,45,5,0xdee8e5);
                b(mid-22,y+4,45,1,0xc8d6dc);
            }
            b(mid-40,284,3,31,0xe6e9df); b(mid+38,244,3,31,0xe6e9df);
            for (int y: new int[]{224,325}) for(int x=mid-24;x<mid+24;x+=8) {
                b(x,y,7,5,0xedb673);
                for (int i=1;i<7;i+=2) b(x+i,y+1,1,3,0xffda7a);
            }
        }
        for(int x: new int[]{110,596,1034}) {
            b(x,258,22,3,0xcfdedc); b(x+53,297,22,3,0xcfdedc);
            for(int i=0;i<6;i++){
                b(x+i*2,259-i,4,1+i*2,0xcfdedc);
                b(x+72-i*2,298-i,4,1+i*2,0xcfdedc);
            }
        }
        // Canal bank, varied masonry, railings.
        b(0,375,W,55,0x339aa7); b(0,394,W,36,0x48c3c3);
        for(int i=0;i<203;i++)
            b(dice.nextInt(W),394+dice.nextInt(36),3+dice.nextInt(17),2,
                dice.nextBoolean()?0x67d5ca:0x3db8be);
        b(0,374,W,16,INK);
        for(int x=0;x<W;x+=24) {
            b(x,374,23,10,0x8e8e8b); b(x,374,23,4,0xffeecd);
            b(x,379,23,2,0xbeb09b);
            b(x,361,24,3,INK); b(x,361,24,1,0x7ebfbd);
            b(x,367,24,2,INK); b(x,359,4,17,INK);
            b(x,359,3,2,0xb1e0ca);
        }
    }

    private void skyline() {
        b(0,0,W,157,0xa8d7db);
        for (int i=0;i*88-30<W;i++) {
            int x=i*88-30, y= -20+dice.nextInt(40);
            b(x,y,87,146-y,0x86aeaf); b(x+1,y+2,73,144-y,0xe4d6bc);
            b(x-2,y,88,4,0x608b98); b(x-2,y,88,2,0xffeccd);
            for (int j=y+9; j<124; j+=27) {
                for (int k=x+6;k<x+73;k+=23) {
                    b(k,j,16,16,0x698496); b(k+1,j+2,14,14,0x90b9c5);
                    b(k+8,j,1,16,0xc6dcce);
                    b(k,j+16,18,2,0xffefd2);
                }
                if(i%2==0) {
                    b(x-2,j+11,73,2,0x739399);
                    b(x-2,j+18,73,4,0xc0b5a2);
                    for(int k=x+2;k<x+73;k+=7)b(k,j+13,1,5,0x739399);
                }
            }
        }
        for(int i=0;i*139-20<W;i++) {
            int x=i*139-20, y=22+dice.nextInt(25);
            b(x,y,139,121,0x5a7e83);
            b(x+3,y+3,118,117,i%2==1?0xffe4c2:0xf1c49e);
            b(x+121,y+3,16,117,0x91b0a4);
            b(x+1,y+5,118,4,0xae9990);
            b(x,y+1,138,3,0xfff1d6);
            for (int j=y+14;j<128;j+=33) {
                for(int k=x+10;k<x+116;k+=36) {
                    b(k,j,26,21,0x607487); b(k+2,j+2,22,18,0x80a6ae);
                    b(k+2,j+2,22,4,0x648b9d); b(k+12,j+1,2,19,0xffdfb0);
                    b(k-1,j+21,28,3,0xfef5d7);
                }
            }
            b(x+25,y-10,52,10,0x738a94);
            b(x+26,y-9,50,7,0xffecd3);
            for(int j=x+29;j<x+75;j+=4)b(j,y-8,2,5,0x92a5a4);
            b(x+86,y-37,2,37,0x5e7181);
            b(x+74,y-31,27,1,0x5e7181); b(x+81,y-25,12,1,0x5e7181);
            b(x+85,y-38,4,3,0xeb6e59);
        }
        // A leafy second plane, visible in the alleys.
        for(int x=0;x<W;x+=7) {
            int y=75+dice.nextInt(15);
            b(x,y,9,75,0x438e74); b(x,y,9,6,0x89c277);
            b(x+3,y-4,5,5,0x89c277);
        }
        b(0,125,W,34,0x4e7776);
        b(0,136,W,22,0x80a69c);
        for(int i=0;i<W;i+=8)b(i,128,1,11,0x9aceb1);
        b(0,128,W,2,0xdff1c1);
    }

    private void corner() {
        plate(-15,68,104,98,0xecc69f);
        plate(-11,61,104,12,0x4a7877);
        b(83,73,4,90,0xa27468);
        for (int i=0;i<2;i++) for(int j=0;j<2;j++) {
            int x=5+i*38, y=84+j*41;
            plate(x,y,29,30,0x4b7889);
            b(x+2,y+9,25,18,0x75aeb0); b(x+14,y+2,2,25,0xefccac);
            b(x,y+18,29,2,INK);
            for (int k=x+3;k<x+27;k+=5)b(k,y+20,1,8,INK);
            b(x-2,y+30,33,2,0x885f51);
            b(x-2,y+28,33,2,MILK);
        }
        plate(78,85,16,47,0x405577);
        text("云",86,99,10,MILK); text("栖",86,112,10,MILK); text("里",86,125,10,MILK);
    }

    private void building(int x,int y,int w,int wall,int side) {
        for(int i=0;i<7;i++) shade(x+2+i*2,166+i,w-2,1,60);
        plate(x,y,w,166-y,wall);
        b(x+w-9,y+2,7,162-y,side);
        b(x+2,158,w-4,6,side); b(x+2,158,w-4,1,MILK);
        b(x+3,y+2,2,155-y,MILK);
    }

    private void door(int mid,int color) {
        plate(mid-14,121,28,45,DARK);
        b(mid-11,126,22,36,color);
        b(mid-9,129,18,24,0x305568); b(mid-9,137,18,16,0x558993);
        for(int i=0;i<6;i++)b(mid+6-i*2,137+i*2,3,3,0x82b3b4);
        b(mid-7,140,14,6,INK); b(mid-5,142,10,2,MILK);
        b(mid+7,146,2,7,GOLD);
        b(mid-7,156,14,4,INK);
        b(mid-16,164,32,3,0x9e7b62); b(mid-15,164,30,1,MILK);
        b(mid-12,167,24,4,0x8a6558); b(mid-10,168,20,2,0xd09566);
    }

    private void awning(int x,int y,int n,int light,int color,int hem) {
        int w=n*10;
        shade(x+3,y+6,w+2,11,78);
        b(x-1,y-1,w+2,13,INK);
        for(int i=0;i<n;i++) {
            int k=x+i*10;
            boolean stripe=i%2==0;
            b(k,y,10,8,stripe?color:light);
            b(k,y,10,2,stripe?0xffad7c:MILK);
            b(k,y+7,10,4,stripe?hem:0xe2be91);
            b(k+1,y+11,8,2,INK);
            b(k+1,y+10,8,2,stripe?hem:0xe2be91);
        }
    }

    private void cafe(boolean open) {
        building(110,86,160,0xf7c691,0xb6624c);
        plate(115,76,147,20,0x91514b);
        // Terra cotta tiled roof.
        for(int j=0;j<5;j++) {
            int x=114-j*2,y=79+j*4;
            b(x-2,y,152+4*j,6,INK);
            b(x,y,148+4*j,4,0xd35643);
            for (int i=0;i<148+4*j;i+=8) {
                b(x+i,y,4,3,0xf08051); b(x+i+1,y,2,2,0xffac62);
                b(x+i+6,y,2,4,0xa1453d);
            }
        }
        plate(106,97,168,6,0x844443);
        b(112,103,156,17,0xa35343);
        for(int i=0;i<3;i++) for(int x=113+i%2*7; x<256; x+=14)
            b(x,104+i*5,12,4,0xc3644a);
        // A hand painted sign and oversize porcelain cup.
        plate(134,93,112,26,0xffd58b);
        b(138,96,104,20,0x713d39);
        text("晴日咖啡",190,112,15,MILK);
        for(int x:new int[]{148,232}) {
            b(x-4,105,9,2,GOLD); b(x-1,102,3,8,GOLD); b(x-2,104,5,4,GOLD);
        }
        plate(119,64,31,21,0xffe0ae);
        plate(144,65,12,15,MILK); b(147,69,5,6,INK);
        b(119,66,29,13,MILK); b(118,64,31,3,INK);
        b(122,66,23,2,0x734335); b(122,68,3,10,0xffffff);
        b(124,81,21,5,INK); b(126,80,17,4,0xffdc9b);
        b(116,85,37,5,INK); b(117,86,35,2,MILK);
        b(130,71,3,5,0xe26948); b(135,71,3,5,0xe26948);
        b(131,73,6,4,0xe26948); b(133,77,2,2,0xe26948);
        door(190,0xb86745);
        for(int x:new int[]{119,210}) {
            plate(x,124,51,35,0x894734);
            b(x+3,127,45,28,open?0xffbd5d:0x5a747b);
            b(x+3,127,45,10,open?0xce7247:0x3d525f);
            for(int k=x+12;k<x+48;k+=25) {
                b(k,128,1,10,INK);
                b(k-3,136,7,3,0x794239); b(k-5,138,11,2,0xb05c42);
                b(k-3,140,7,2,open?MILK:0xffc16a);
            }
            b(x+3,150,45,6,0x623c39);
            b(x+3,150,45,2,0xf7ad63);
            b(x+24,130,3,25,0x6d3c39);
            b(x-2,158,55,2,INK); b(x-2,157,55,2,0xffcd8a);
            for(int i=0;i<4;i++)b(x+6+i*7,145,5,5,(i%2==0)?0xc7693c:MILK);
            for(int i=0;i<3;i++)b(x+7+i*7,144,3,1,0x5a372c);
            for(int i=0;i<6;i++)b(x+12-i,135+i,2,2,open?MILK:0x86aaac);
        }
        awning(115,119,15,MILK,0xf26145,0xb54340);
        status(190,143,open);
        planter(121,167,17,false);
    }

    private void status(int x,int y,boolean on) {
        plate(x-16,y-6,32,13,DARK);
        text(on?"营业中":"待维修",x,y+3,7,on?0x8dffd8:0xffaf83);
    }

    private void books(boolean open) {
        building(306,82,141,0xe6b178,0x99594a);
        plate(316,71,121,17,0x3f6b74);
        for(int j=0;j<8;j++) {
            int x=315-2*j,y=74+4*j;
            b(x-2,y,127+4*j,6,INK); b(x,y,123+4*j,4,0x397179);
            for(int i=0;i<119+4*j;i+=8) {
                b(x+i,y,6,2,0x58a29a); b(x+i,y,2,3,0x73bfaa);
            }
        }
        plate(299,104,154,7,0x407a7b);
        // Open book marquee.
        plate(324,94,104,27,0xffedbc);
        b(328,98,96,19,0x285562);
        text("岛屿书店",386,113,14,MILK);
        for(int i=0;i<2;i++) {
            b(332+i*9,103,8,10,0xf4a951);
            b(332+i*9,102,8,9,MILK);
            b(332+i*12,101,5,2,MILK);
            for(int j=104;j<110;j+=2)b(334+i*9,j,4,1,0xb59c78);
        }
        door(376,0x3d8c87);
        int[] covers={0x569e98,0xf66e4c,0xffc762,0xe1e4be,0x74aeba,0x9e4a45};
        for(int x:new int[]{314,396}) {
            plate(x,121,42,38,0x76443d);
            b(x+3,124,36,32,0x432f39);
            for(int j=0; j<3; j++) {
                int y=134+j*10;
                for(int i=0;i<9;i++) {
                    int h=5+dice.nextInt(4),k=x+4+i*4;
                    b(k,y-h,3,h,covers[dice.nextInt(covers.length)]);
                    b(k,y-h+1,3,1,0xffdfa3);
                }
                b(x+2,y,38,2,0xd28a52); b(x+2,y,38,1,0xffc78d);
            }
            b(x+20,123,2,33,0x783c34);
            b(x-1,155,44,4,INK); b(x-1,155,44,2,0xeab477);
            b(x-2,119,46,6,INK); b(x-1,119,44,4,0x387d7a);
            if(open) {
                b(x+1,122,40,2,0xffdf78);
                for(int y=126;y<153;y+=10)b(x+3,y,36,1,0xffc56b);
            } else shade(x+2,124,38,30,74);
        }
        // Roof garden and timber fence.
        for(int i=0;i<14;i++) {
            b(326+i*8,57,2,14,INK);
            b(326+i*8,57,1,14,0xd28354);
        }
        b(323,57,113,3,INK); b(323,57,113,1,MILK);
        for(int x:new int[]{332,360,406})planter(x,72,22,false);
        planter(312,168,18,false);
        planter(439,168,16,false);
        status(376,143,open);
    }

    private void parcel(int x,int y,int s) {
        plate(x,y,s,s-2,0xe7984d);
        b(x+2,y+2,s-4,3,0xffc465);
        b(x+s/2-2,y+2,3,6,0xffe8ab);
        b(x+3,y+s-8,4,3,MILK);
    }

    private void depot(boolean open) {
        building(477,83,151,0xe7e9d7,0x6994a3);
        plate(482,70,141,19,0x648b9f);
        // Rooftop solar cells and radio mast.
        for(int i=0;i<3;i++) {
            int x=491+31*i;
            b(x+12,62,4,12,INK);
            plate(x,59,32,13,0x355a82);
            b(x+2,61,28,1,0xa0d7da); b(x+2,65,28,1,0x548fb4);
            for(int k=1;k<4;k++)b(x+8*k,61,1,9,0x7fbad5);
        }
        plate(591,62,24,15,0xb6d3ca);
        for(int i=0;i<4;i++)b(594,65+i*2,18,1,0x658697);
        b(608,40,3,22,INK); b(600,50,19,2,INK); b(605,56,10,2,INK);
        plate(606,39,7,7,0xff744c);
        plate(472,77,161,9,0x357396);
        b(474,78,157,2,0xb6e6dc);
        b(479,86,147,5,0x7c9aa9);
        plate(473,92,158,29,0x2b577d);
        b(475,94,154,2,0x5eaebf);
        text("风铃速递",558,112,15,MILK);
        parcel(491,98,20);
        for(int i=0;i<3;i++)b(480+i*2,102+i*4,10-i*2,2,GOLD);
        for(int i=0;i<3;i++)for(int j=0;j<5;j++) {
            b(599+i*8+j,101+j,3,2,GOLD);
            b(599+i*8+j,110-j,3,2,GOLD);
        }
        door(552,0x4284a2);
        // Load bay lifts after the two successful runs.
        plate(484,121,49,39,0x24577a);
        b(488,124,41,34,0x34405a);
        if(open) {
            parcel(489,141,16); parcel(505,138,19); parcel(494,127,15);
            b(488,155,41,3,0xfbd06e);
        } else {
            for(int i=0;i<9;i++){
                b(488,123+4*i,41,3,0x6b91a3);
                b(488,123+4*i,41,1,0x99b5b5);
            }
            b(502,152,13,3,INK);
        }
        plate(570,124,49,34,0x244d68);
        for(int j=0;j<2;j++) for(int i=0;i<3;i++) {
            int x=573+15*i,y=126+j*15;
            b(x,y,14,14,0x548aa7); b(x,y,14,2,0x6ea8bc);
            b(x+2,y+4,5,3,i==1 ? GOLD:MILK);
            b(x+11,y+8,2,3,DARK);
        }
        status(552,143,open);
        plate(471,117,162,10,0xe89646);
        b(473,119,158,3,0xffd461);
        for(int i=0;i<10;i++)b(477+16*i,123,8,2,open?0x86ffd5:0xffb66a);
        parcel(478,153,17); parcel(491,158,13);
    }

    private void flowers(boolean open) {
        building(652,101,136,0xf5dcac,0xb37863);
        // Sloped greenhouse roof.
        for(int i=0;i<14;i++) {
            int x=671-i*2, y=76+i*2;
            b(x-2,y,102+4*i,4,INK);
            b(x,y,98+4*i,2,0x6bb8b1);
            for(int k=0;k<6;k++) {
                int d=x+(98+4*i)*k/6;
                b(d,y,3,2,0x397875); b(d+2,y,2,2,0xd5efd2);
                b(d+7,y,3,2,0x97dac7);
            }
        }
        plate(664,70,112,7,0x569381);
        plate(645,102,150,10,0x45897a);
        plate(666,94,108,26,0xffc6a2);
        b(670,98,100,18,0x8b4456);
        text("春日花房",720,112,14,MILK);
        for(int x:new int[]{681,759}) {
            b(x-6,105,12,5,MILK);
            b(x-3,102,6,11,MILK); b(x-2,105,4,5,GOLD);
        }
        door(720,0x639d7d);
        for(int x:new int[]{659,741}) {
            plate(x,124,40,34,0x487479);
            b(x+2,135,36,19,open?0xffcb70:0x78a98b);
            b(x+19,130,2,24,0xf8dd99);
            planter(x+20,153,36,true);
            planter(x+20,167,42,open);
        }
        awning(655,119,13,MILK,0xf7938b,0xbb5667);
        status(720,143,open);
    }

    /** Limestone civic hall with a slate roof, clock pediment and four fluted columns. */
    private void hall(boolean open) {
        building(821,83,172,0xf9d99f,0xb4856a);
        plate(834,68,146,15,0x50618b);
        for(int j=0;j<8;j++) {
            int x=833-j*2,y=69+j*3;
            b(x-2,y,152+j*4,5,INK);
            b(x,y,148+j*4,3,0x455a81);
            for(int k=0;k<148+j*4;k+=9){
                b(x+k,y,5,1,0x819bc1);
                b(x+k,y+1,2,2,0x637eac);
            }
        }
        plate(817,92,180,9,0xcc9163);
        b(819,93,176,3,MILK);
        for(int x=826;x<985;x+=9)b(x,100,5,5,0x965a51);
        for(int x:new int[]{830,945}){
            // Tall paired windows with narrow glazing bars and a stone sill.
            plate(x,109,39,48,0xaf8261);
            for(int k=x+4;k<x+35;k+=17){
                b(k,113,14,40,INK);b(k+2,115,10,36,open?0xffb448:0x507392);
                b(k+2,121,10,18,open?0xffe295:0x8db8c7);
                b(k+2,141,10,1,0xffebbe);b(k+6,115,1,36,0xffedc5);
                b(k,128,14,2,INK);b(k,137,14,2,INK);
                for(int i=0;i<4;i++)b(k+9-2*i,121+2*i,3,2,open?MILK:0xb5dbcc);
            }
            plate(x-2,155,43,5,0xfade99);
            b(x-2,107,43,3,MILK);
            planter(x+19,166,29,false);
        }
        plate(871,109,72,56,0x916450);
        b(875,116,64,44,0x513d4b);
        for(int x:new int[]{877,925}){
            plate(x,123,12,32,open?0xf49c42:0x60707b);
            b(x+2,131,8,16,open?0xffdd71:0x8197a3);
            b(x+2,135,8,2,INK);b(x+2,145,8,2,INK);
        }
        for(int j=0;j<3;j++){
            int x=865-j*4,y=161+j*4;
            b(x,y,84+j*8,4,0x926d60);b(x,y,84+j*8,2,0xffebbd);
        }
        door(907,0x6a789e);
        for(int x:new int[]{866,886,920,940}){
            shade(x+5,120,9,41,75);
            b(x,117,9,44,INK);b(x+1,118,7,41,0xf1c591);
            b(x+1,121,2,36,MILK);b(x+5,121,2,36,0xbe876a);
            plate(x-3,116,15,7,0xfff3c9);plate(x-3,156,15,7,0xffe0a0);
        }
        // Stepped cornice and clock above the inscription.
        for(int i=0;i<17;i++){
            int y=62+2*i,dx=7+3*i;
            b(907-dx,y,dx*2,3,INK);b(910-dx,y+2,dx*2-6,3,0xffedbe);
            if(i>4)b(918-dx,y+2,dx*2-22,3,0xd19c6b);
        }
        plate(892,67,30,28,0xa57752);plate(895,69,24,24,MILK);
        b(906,71,2,3,INK);b(906,88,2,3,INK);
        b(897,80,3,2,INK);b(914,80,3,2,INK);
        b(906,75,2,8,INK);b(906,81,7,2,INK);b(905,80,4,4,0xe56848);
        plate(851,93,112,26,0xf7ba56);b(855,97,104,18,0x3e4d82);
        text("市民大厅",907,112,14,MILK);
        for(int x:new int[]{863,951}) {
            b(x-4,104,9,3,GOLD);b(x-2,102,5,8,GOLD);b(x-1,103,3,4,MILK);
        }
        status(907,143,open);
        b(848,48,2,22,INK);b(847,46,4,4,GOLD);
        for(int x=850;x<870;x+=5){
            int y=49+(x-850)/5%3;
            b(x,y,5,12,INK);b(x,y+1,5,9,0xdf5742);
            b(x,y+3,5,3,0xff9d5a);
        }
    }

    /** Solar collectors, roof turbine, twin energy storage cabinets and copper busbars. */
    private void station(boolean on) {
        building(1020,85,170,0x76ad9e,0x34676a);
        plate(1025,73,160,19,0x3a6b72);
        b(1028,75,154,5,0x94d1bb);
        for(int x:new int[]{1033,1056}){
            plate(x,60,20,21,0x729198);
            b(x+4,62,5,16,0xc1ded0);
            for(int y=63;y<79;y+=5)b(x-1,y,22,2,INK);
            plate(x+4,53,12,9,0xf6af56);
        }
        plate(1028,51,54,7,0xe99846);
        b(1032,52,46,2,0xffd57a);
        for(int row=0;row<6;row++) {
            int x=1086-row,y=61+3*row;
            b(x-2,y,66,6,INK);
            b(x,y,62,3,0x3c6094);
            for(int k=0;k<62;k+=10)b(x+k,y,1,3,0x8fd1d8);
            if(row%2==0)b(x,y,62,1,0x6f9bb5);
            b(x+8+row,y,3,2,0x90e4e7);
        }
        b(1162,50,6,29,INK);b(1163,50,3,27,MILK);
        plate(1157,72,16,10,0x72c8ba);
        plate(1016,82,178,11,0x398785);
        b(1018,83,174,3,0xaff2cb);
        for(int k=0;k<14;k++)b(1024+12*k,89,7,2,on?0x81ffd2:0x496973);
        for(int x:new int[]{1026,1143}) {
            plate(x,97,40,60,0x296067);
            b(x+2,99,36,4,0x519c93);
            for(int n=0;n<3;n++){
                int k=x+4+11*n;
                b(k,108,10,40,INK);b(k+1,109,8,38,0x195261);
                b(k+3,105,4,3,INK);
                for(int j=0;j<6;j++)
                    b(k+2,112+6*j,6,4,on?0x39c9a2:0x49727b);
            }
            for(int y:new int[]{102,148}) {
                b(x-2,y,44,7,INK);b(x-1,y+1,42,4,0xd88544);b(x,y+1,40,1,0xffdf75);
                for(int k=x+1;k<x+40;k+=11)b(k,y,2,6,0xffba64);
            }
        }
        plate(1066,112,77,49,0x255563);
        for(int x:new int[]{1071,1127}){
            for(int y=121;y<=151;y+=4)b(x,y,11,2,0x6fb5a8);
        }
        plate(1047,93,116,27,0x308479);b(1051,97,108,19,0x134c5c);
        text("社区电站",1105,112,14,MILK);
        for(int x:new int[]{1062,1148}){
            for(int i=0;i<6;i++){
                b(x-i,99+i,7,2,GOLD);
                b(x+2-i,105+i,6,2,GOLD);
            }
            b(x-3,112,4,1,GOLD);
        }
        door(1105,0x36a292);
        status(1105,143,on);
        for(int x:new int[]{1025,1123}){
            plate(x,156,61,10,0xffcf53);
            for(int i=0;i<6;i++)for(int j=0;j<6;j++)b(x+2+i*9+j,158+j,4,1,INK);
        }
    }

    private void planter(int x,int y,int w,boolean bloom) {
        plate(x-w/2,y-9,w,9,0xb25e45);
        b(x-w/2+2,y-7,w-4,2,0xf0a66e);
        for(int i=x-w/2; i<x+w/2-3; i+=3) {
            int k=y-12-dice.nextInt(6);
            b(i,k,5,y-k-8,0x326c57);
            b(i,k,5,4,0x70b065); b(i+1,k-2,3,3,0xa7d769);
            if(bloom) {
                int color=(i%2==0)?0xff8678:MILK;
                b(i-1,k,6,3,color); b(i+1,k-2,3,6,color); b(i+1,k,2,2,GOLD);
            }
        }
    }

    private void tree(int x,int y,int size) {
        for(int j=0;j<9;j++) {
            int dx=Math.abs(j-4)*3;
            shade(x-16+dx,y-1+j*2,49-dx*2,2,j==0 || j==8 ? 20:49);
        }
        plate(x-12,y-5,24,8,0x655645);
        b(x-8,y-4,16,5,0x487559);
        int cy=y-size-19;
        b(x-5,cy,10,y-cy-1,INK); b(x-3,cy,5,y-cy-2,0x89533e);
        b(x-3,y-15,2,12,0xc27b4b);
        for(int i=0;i<9;i++) {
            b(x-5-i,y-11-i*2,4,4,INK); b(x+i,y-17-i*2,5,4,INK);
        }
        // Each crown uses a dark silhouette under overlapping three-tone clusters.
        for(int j=-size;j<=size;j+=2) {
            int dx=(int)Math.sqrt(size*size-j*j)+dice.nextInt(4);
            b(x-dx-2,cy+j,2*dx+4,4,0x245354);
        }
        for(int j=0;j<4;j++) {
            int n=j==0?3:j==1?5:j==2?4:3;
            int cx=x-size+(5-n)*size/5;
            for(int i=0;i<n;i++) {
                int kx=cx+size/5+i*size*2/5+dice.nextInt(4)-2;
                int ky=cy+size*(2-j*2)/4+dice.nextInt(8)-4;
                int r=size/3;
                boolean lime=(x%3)==1;
                int low=j==0?0x24635b:0x307a5f;
                int mid=j==0?0x348765:j==1?0x439963:lime?0x8bbc51:0x6cb854;
                int high=j==0?0x54a565:j==1?0x77c05c:lime?0xc8dc61:0x9bd35e;
                b(kx-r,ky-r/2,r*2+1,r+3,low);
                b(kx-r+3,ky-r+1,r*2-5,r*2,low);
                b(kx-r,ky-r/2,r*2,r,mid);
                b(kx-r+2,ky-r+1,r*2-4,r+2,mid);
                b(kx-r+4,ky-r-1,r*2-9,4,high);
                b(kx-r+1,ky-r+2,4,4,high);
                for(int l=0;l<6;l++) {
                    int ax=kx-r+dice.nextInt(2*r-2),ay=ky-r+3+dice.nextInt(r+2);
                    b(ax,ay,3,2,dice.nextBoolean()?high:low);
                }
                if (lime && i%2==0 && j!=0) {
                    b(kx+3,ky+2,4,4,0xe57635);
                    b(kx+3,ky+2,3,3,GOLD);
                    b(kx+5,ky,3,2,0x2f7951);
                }
            }
        }
    }

    private void lamp(int x,int y) {
        shade(x-4,y,18,3,55);
        b(x-2,y-45,5,45,INK); b(x-1,y-36,1,33,0x648894);
        b(x-4,y-6,9,6,INK); b(x-3,y-5,7,2,0x517381);
        plate(x-6,y-54,13,16,0xffc15e);
        b(x-3,y-51,6,9,MILK); b(x-7,y-55,15,3,INK);
        b(x-4,y-57,9,3,INK); b(x-1,y-60,3,3,INK);
        b(x-2,y-35,5,2,0xeaae63);
    }

    private void bench(int x,int y) {
        shade(x-19,y-2,46,6,45);
        for(int i:new int[]{x-17,x+14})b(i,y-17,4,17,INK);
        for(int j=0;j<3;j++){
            int k=y-18+j*5;
            b(x-21,k,42,5,INK); b(x-20,k+1,40,3,0xb76344);
            b(x-20,k+1,40,1,0xffbb79);
        }
    }

    private void furniture() {
        planter(44,165,20,false);
        bench(284,367); bench(576,367);bench(840,367);bench(981,367);bench(1140,367);
        tree(12,170,25); tree(98,174,26); tree(287,173,22);
        tree(461,174,22); tree(640,172,23); tree(796,175,25);
        tree(1006,172,21);tree(1198,174,19);
        for(int x:new int[]{306,430,627,774,821,992,1185})lamp(x,177);
    }
    // Put the riverside trees in front of the footpath, behind the playable actor.
    private void bakePromenade(){
        foreground=Bitmap.createBitmap(W*SCALE,108*SCALE,Bitmap.Config.ARGB_8888);
        foreground.setDensity(Bitmap.DENSITY_NONE);
        c=new Canvas(foreground);c.scale(SCALE,SCALE);c.translate(0,-296);
        for(int x:new int[]{16,103,636,754,1029,1176}) tree(x,376,24);
        for(int x:new int[]{67,326,703,868,946,1110}) lamp(x,369);
        for(int x:new int[]{367,404,673,800,906,1068}) planter(x,375,35,true);
    }

    void foreground(Canvas canvas){
        canvas.save();canvas.translate(0,296);canvas.scale(1f/SCALE,1f/SCALE);
        px.setColor(0xffffffff);
        canvas.drawBitmap(foreground,0,0,px);canvas.restore();
    }

    private void animate(float time,boolean cafe,boolean delivery) {
        int tick=(int)(time*10);
        if(cafe) {
            for(int i=0;i<3;i++) for(int j=0;j<6;j++) {
                int y=(tick+i*6+j*2)%22;
                int x=124+i*8+(int)(2*Math.sin((y+tick)*.4));
                b(x,62-y,3,2,MILK);
            }
        }
        if(delivery) {
            for(int i=0;i<4;i++)b(488+(tick/2+i*10)%38,157,3,1,INK);
        }
        if((state&OFFICE)!=0){
            for(int x:new int[]{877,925}) {
                b(x+2,127,8,3,(tick/6)%2==0?0x92ffd6:MILK);
                b(x+2,148,8,3,(tick/6)%2==0?MILK:0x92ffd6);
            }
        }
        boolean powered=(state&POWER)!=0;
        if(powered){
            for(int i=0;i<6;i++){
                int x=1032+(i%3)*11+(i/3)*117;
                b(x,142-6*((i*2+tick/2)%6),6,4,0xc8ffac);
            }
        }
        // Turbine blades park when unpowered. Dense 2 px steps retain their silhouette.
        for(int k=0;k<3;k++){
            double a=k*2*Math.PI/3+(powered?time*1.5:0.35);
            double dx=Math.sin(a),dy=-Math.cos(a);
            for(int j=1;j<=20;j++){
                int x=1165+(int)Math.round(j*dx),y=51+(int)Math.round(j*dy);
                b(x-3,y-2,6,6,INK);
            }
            for(int j=1;j<=20;j++){
                int x=1165+(int)Math.round(j*dx),y=51+(int)Math.round(j*dy);
                b(x-2,y-1,4,4,j>16?0xff724f:0xffefc1);
            }
        }
        plate(1159,46,12,12,powered?0x76fbc5:0x92a6aa);
        b(1163,50,4,4,INK);
        if(tick%12<6) {
            b(608,41,3,3,0xffedb6);
            if(!cafe)b(204,142,3,3,0xff6a47);
            if(!delivery)b(566,142,3,3,0xff6a47);
            if((state&BOOKS)==0)b(390,142,3,3,0xff6a47);
            if((state&FLOWERS)==0)b(734,142,3,3,0xff6a47);
            if((state&OFFICE)==0)b(921,142,3,3,0xff6a47);
            if(!powered)b(1119,142,3,3,0xff6a47);
        }
        for(int i=0;i<13;i++) {
            int j=(tick+i*7)%60;
            int x=(i*181+2*j)%W,y=146+(i%3)*6+j+(int)(5*Math.sin(j*.25));
            b(x,y,3,2,0x82af4f); b(x+j/5%3,y+1,2,2,0xbace5e);
        }
        for(int i=0;i<36;i++) {
            int x=(i*139+tick*2)%W, y=394+i*13%35;
            b(x,y,2+(i+tick/2)%8,1,0xe5ffde);
        }
        // A small two-seater skiff floats against the eastern quay.
        int x=976+(int)(2*Math.sin(time)),y=399+(int)(2*Math.cos(time*2));
        shade(x,y+11,55,8,70);
        for(int j=0;j<8;j++){
            int k=Math.abs(j-3);
            b(x+k*2,y+j*2,54-k*4,3,INK);
            b(x+2+k*2,y+j*2,50-k*4,2,j<6?0xffe6b4:0xdc6347);
        }
        plate(x+7,y+2,38,10,0x9d6554);
        for(int i=0;i<3;i++)b(x+12+i*12,y+3,4,8,0xf7b66c);
        b(x+4,y+12,46,1,MILK);b(x+5,y+16,44,1,INK);
    }
}
