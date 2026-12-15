package city.debug.demo;
import java.util.*;
public class Check {
    static void check(boolean b){if(!b)throw new AssertionError();}
    public static void main(String[] args){
        for(int a=0;a<3;a++)for(int b=0;b<3;b++)if(a!=b){
            Jobs.Cafe c=new Jobs.Cafe();
            c.order(0);check(c.output.equals("白水")&&c.fault);
            c.order(2);check(c.output.equals("拿铁"));
            c.install(new int[]{a,b,3-a-b});
            for(int i:new int[]{1,1,2,2,0,1,0,1}){
                c.order(i);
                Jobs.Run r=c.replay();
                for(int j=0;j<3;j++)r.next(c.order);
                check(r.sent.equals(c.output)&&c.drink.equals(r.drink));
                if(a!=0||b!=1)check(!c.done()&&c.count()==0);
            }
            check(c.done()==(a==0&&b==1));
        }
        Jobs.Cafe c=new Jobs.Cafe();
        c.install(new int[]{0,1,2});
        c.order(0);c.order(0);check(c.count()==1);
        c.order(1);check(c.done());
        Jobs.Delivery d=new Jobs.Delivery();
        Map<String,String> data=new HashMap<>();
        Jobs.Packet p=new Jobs.Packet(){
            public String get(String k){return data.get(k);}
            public void put(String k,String v){data.put(k,v);}
        };
        d.dispatch(p,0);check(d.stop()==-1); d.arrive(-1);check(d.fault);
        d.install("backup");d.dispatch(p,1);check(d.stop()==0);d.arrive(0);check(d.count()==0);
        d.install("rider");d.dispatch(p,0);check(d.stop()==-1);d.arrive(-1);check(d.count()==0);
        d.install("address");
        d.dispatch(p,1);check(!d.done());d.arrive(0);check(d.count()==0);
        for(int i:new int[]{0,0,1}){
            d.dispatch(p,i); check(!d.done());d.arrive(i);
        }
        check(d.done());
        System.out.println("PASS: cafe 6 permutations + stale data + step replay + duplicate inputs; Intent 4 keys + arrival + route + retries.");
    }
}
