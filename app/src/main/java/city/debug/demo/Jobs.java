package city.debug.demo;

import java.util.Arrays;

// Pure Java state machines. A trace runs on a copy and cannot credit a field test.
final class Jobs {
    static final String[] DRINKS = {"拿铁","抹茶","可可"};
    static final String[] STOPS = {"岛屿书店","春日花房"};
    static final String[] KEYS = {"address","backup","rider"};
    static final String[] LINES = {"item = menu.getSelectedItem();","drink = item.toString();","kitchen.send(drink);"};
    static final String[] VERBS = {"读取菜单","转换文本","发送订单"};

    static final class Run {
        final String selected;
        String item,drink,sent;
        int step;
        boolean freshItem,freshDrink,freshSent;
        Run(String input,String item,String drink) {
            selected=input; this.item=item; this.drink=drink;
        }
        void next(int[] order) {
            if(step>=order.length)return;
            switch(order[step++]) {
                case 0: item=selected;freshItem=true; break;
                case 1: drink=item.toString();freshDrink=freshItem; break;
                case 2: sent=drink;freshSent=freshDrink; break;
            }
        }
    }

    static abstract class Job {
        boolean accepted,fault,patched,tested;
        int passed,tries;
        int input=-1;
        String output;
        boolean done(){return Integer.bitCount(passed)>=2;}
        int count(){return Integer.bitCount(passed);}
        abstract String[] options();
        boolean matches(){return input>=0 && options()[input].equals(output);}
        void finish(){
            tries++;tested=true;
            if(!matches()){fault=true;passed=0;}
            else if(patched)passed|=1<<input;
        }
        void deploy(boolean changed){
            if(changed)passed=0;
            patched=true;tested=false;
        }
    }
    static final class Cafe extends Job {
        int[] order={2,0,1};
        boolean fresh;
        @Override boolean matches(){return fresh && super.matches();}
        String item="白水",drink="白水",beforeItem=item,beforeDrink=drink;
        @Override String[] options(){return DRINKS;}
        Run replay(){return new Run(DRINKS[input],beforeItem,beforeDrink);}
        void order(int index){
            input=index;beforeItem=item;beforeDrink=drink;
            Run r=replay();
            for(int i=0;i<3;i++)r.next(order);
            item=r.item;drink=r.drink;output=r.sent;fresh=r.freshSent;
            finish();
        }
        void install(int[] code){
            deploy(!Arrays.equals(order,code));
            order=code.clone();
        }
    }
    interface Packet {
        void put(String key,String value);
        String get(String key);
    }
    static final class Delivery extends Job {
        String key="addr";
        @Override String[] options(){return STOPS;}
        void pack(Packet p,int index){
            p.put(KEYS[0],STOPS[index]);
            p.put(KEYS[1],STOPS[1-index]);
            p.put(KEYS[2],"阿岚");
        }
        int stop(){return Arrays.asList(STOPS).indexOf(output);}
        void dispatch(Packet p,int index){
            input=index;
            pack(p,index);
            output=p.get(key);
        }
        // Called only when the courier has finished moving on the street.
        void arrive(int building){
            if(building!=stop())output=null;
            finish();
        }
        void install(String mapping){
            deploy(!key.equals(mapping));
            key=mapping;
        }
    }
}

