package ad_2_4;

import java.util.Arrays;

public abstract class ArrayBaseMaxPQ<K extends Comparable<? super K>> implements MaxPQI<K> {

    protected K[] a;
    protected int N;

    public ArrayBaseMaxPQ(){
        this(1);
    }

    public ArrayBaseMaxPQ(int max){
        //noinspection unchecked
        this.a = (K[])new Comparable[max];
        N=0;
    }
    public ArrayBaseMaxPQ(K[] keys){
       this(keys.length);
       for(K k: keys){
           insert(k);
       }
       N=keys.length;
    }

    protected void resize(int newSize) {
        a = Arrays.copyOf(a,newSize);
    }


    protected boolean less(K x, K y) {
        return x.compareTo(y) < 0;
    }

    protected void exch(int i, int j) {
        K tmp = a[i];
        a[i] = a[j];
        a[j] = tmp;
    }

    public boolean isEmpty(){return size()==0;}

    public int size(){return N;}

    public void show() {
        System.out.println(Arrays.toString(Arrays.copyOf(a,size())));
    }

    public static void interprete(MaxPQI<String> pq, String in){
        String[] cmds = in.split(" ");
        for(String cmd: cmds){
            String[] cmdVal = cmd.split("-");
            switch (cmdVal[0]){
                case "i": pq.insert(cmdVal[1]); break;
                case "d": pq.delMax();
            }
            pq.show();
        }
    }

}
