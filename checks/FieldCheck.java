package city.debug.demo;
public class FieldCheck {
    static void require(boolean value,String msg){if(!value)throw new AssertionError(msg);}
    static final int[][] orders={{0,1,2},{0,2,1},{1,0,2},{1,2,0},{2,0,1},{2,1,0}};
    public static void main(String[] args){
        int count=0;
        for(int n:new int[]{1,3,4,5,6,7,8}){
            int wins=0;
            for(int a=0;a<3;a++)for(int b=0;b<3;b++){
                int successes=0;
                for(int[] order:orders){
                    Field f=new Field(n);
                    for(int i:order)f.test(i);
                    require(f.seen&&f.passed==0,"no credit before deployment "+n);
                    f.install(a,b);
                    f.test(order[0]);int first=f.passed;
                    f.test(order[0]);require(f.passed==first,"duplicate changed credit "+n);
                    f.test(order[1]);
                    Field restored=new Field(n);restored.decode(f.encode());restored.last=f.last;
                    require(restored.seen&&restored.passed==f.passed&&restored.a==a&&restored.b==b,"restore");
                    restored.test(order[2]);
                    if(restored.passed==7)successes++;
                    restored.change(0,(a+1)%3);
                    require(restored.passed==0,"stale pass after code change");
                    count++;
                }
                require(successes==0||successes==6,"order-dependent acceptance "+n);
                if(successes>0)wins++;
            }
            require(wins==1,n+" working configurations "+wins);
        }
        Field books=new Field(5);books.install(2,1);
        for(int s=0;s<3;s++)for(int p=0;p<Field.shelves[s].length;p++)
            require(books.book(s,p).ok(),"wrong actual row in shelf "+s);
        System.out.println("PASS: 63 configurations x 6 input orders = "+count+" paths; 1 solution per device, save/restore, reset, duplicate, all book rows.");
    }
}
