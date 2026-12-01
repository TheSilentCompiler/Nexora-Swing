package academicprogress;

import java.util.*;
import swing.Db;

/** Doubly linked list + custom Hash Table + grade thresholds. */
public class AcademicBridge {
    private final AcademicList list=new AcademicList();
    private final CourseHashTable index=new CourseHashTable();
    public AcademicBridge(List<Map<String,Object>> rows) {
        for(var row:rows){ Course c=new Course(Db.str(row,"course_code"),Db.integer(row,"credit_hours"),Db.dec(row,"marks")); list.addCourse(c);index.put(c.courseCode,c); }
    }
    public record Grade(String letter,double points) {}
    public static Grade grade(int credits,double marks) {
        if(credits<=0 || credits>10 || marks<0 || marks>100) throw new IllegalArgumentException("Credits/marks out of range");
        Course c=new Course("TEMP",credits,marks);
        return new Grade(c.grade,c.gradePoint);
    }
    public String find(String code){Course c=index.get(code);return c==null?"No matching course":"Course "+c.courseCode+" | credits "+c.creditHours+" | marks "+c.marks+" | grade "+c.grade+" | GP "+c.gradePoint;}
    public boolean contains(String code){return index.contains(code);}
    public double gpa(){ if(list.head==null) return 0; double weighted=0,credits=0;for(Node n=list.head;n!=null;n=n.next){ weighted+=n.data.gradePoint*n.data.creditHours;credits+=n.data.creditHours; }return weighted/credits;}
    public String explanation(){return "Doubly Linked List for traversal and weighted GPA. Custom Hash Table for course code lookup; collision handling uses linked-list chains.";}
}
