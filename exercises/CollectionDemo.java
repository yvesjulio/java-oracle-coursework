import java.util.*;


class Student {
    
    private String stdID;
    private String name;


    public Student(String stdID, String name) {
        this.stdID = stdID;
        this.name = name;
    }


    @Override
    public String toString() {
        return "Student [stdID=" + stdID + ", name=" + name + "]";
    }

    

    
}
public class CollectionDemo {
    public static void main(String[] args) {

        Student std= new Student("11001","peter");
        Collection<Integer> c1 = new ArrayList();

        c1.add(23);
        c1.add(50);
        c1.add(70);
        // c1.add("James");
        // c1.add(std);

        System.out.println(c1);
        if (c1.contains(70)) {
            System.out.println("contains 75");
        }
    
}
}
