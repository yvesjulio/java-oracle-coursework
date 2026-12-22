import java.util.*;


public class SetinterfaceDemo {
    public static void main(String[] args) {
        Set<Integer> set = new HashSet<>();
        set.add(12);
        set.add(20);
        System.out.println(set.add(30));
        set.add(50);
        System.out.println(set.add(30));       
        System.out.println(set);
        
        
    }

}
