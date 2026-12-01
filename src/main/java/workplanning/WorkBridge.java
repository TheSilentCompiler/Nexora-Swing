package workplanning;

import java.util.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import swing.Db;

/** Reuses Yasir's Task and TaskMinHeap unchanged, including his score formula. */
public class WorkBridge {
    public record Prioritized(long id,String title,String source,int days,int score) {}
    private static class SourceTask { long id;String type; SourceTask(long id,String type){this.id=id;this.type=type;} }
    public static List<Prioritized> prioritize(List<Map<String,Object>> assignments,List<Map<String,Object>> personal,List<Map<String,Object>> quizzes) {
        int n=assignments.size()+personal.size()+quizzes.size();
        TaskMinHeap heap=new TaskMinHeap(Math.max(1,n));
        Map<Integer,SourceTask> sources=new HashMap<>();
        int key=1;
        for(var r:assignments){key=add(heap,sources,key,r,"Assignment",2,"due_date");}
        for(var r:personal){key=add(heap,sources,key,r,"Personal",3,"due_date");}
        for(var r:quizzes){key=add(heap,sources,key,r,"Quiz/Exam",1,"scheduled_date");}
        List<Prioritized> sorted=new ArrayList<>();
        while(!heap.isEmpty()) { Task t=heap.extractMin();SourceTask s=sources.get(t.taskId);sorted.add(new Prioritized(s.id,t.title,s.type,t.daysRemaining,t.priorityScore)); }
        return sorted;
    }
    private static int add(TaskMinHeap heap,Map<Integer,SourceTask> sources,int key,Map<String,Object> r,String source,int typ,String dateCol){
        java.sql.Date when=(java.sql.Date)r.get(dateCol);
        long diff=ChronoUnit.DAYS.between(LocalDate.now(),when.toLocalDate());
        int days=(int)Math.max(-10000,Math.min(10000,diff));
        Task task=new Task(key,Db.str(r,"title"),days,typ);heap.insert(task);
        sources.put(key,new SourceTask(Db.lng(r,"id"),source));return key+1;
    }
    public static int score(int days,int type){return new Task(1,"test",days,type).priorityScore;}
}
