package swing;

import academicprogress.AcademicBridge;
import attendance.AttendanceBridge;
import notificationsandalerts.HabitAlertBridge;
import quizandexam.QuizBridge;
import workplanning.WorkBridge;
import java.sql.Date;
import java.time.LocalDate;
import java.util.*;

/** No MySQL required: core DSA smoke tests and secure password test. */
public final class SelfTest {
    static void ok(boolean b,String label){if(!b)throw new AssertionError(label);System.out.println("PASS " +label);}
    static Map<String,Object> row(Object... x){Map<String,Object> r=new LinkedHashMap<>();for(int i=0;i<x.length;i+=2)r.put((String)x[i],x[i+1]);return r;}
    public static void main(String[] args) {
        AcademicBridge academic=new AcademicBridge(List.of(
            row("course_code","CS101","credit_hours",3,"marks",92.0),
            row("course_code","CS202","credit_hours",3,"marks",76.0)
        ));
        academicprogress.HashTableCollisionTest.run();
        authentication.AvlTest.run();
        ok(academic.contains("cs101") && academic.find("CS101").contains("A-"),"Hash Table case-insensitive lookup and teammate grade conversion");
        ok(Math.abs(academic.gpa()-(3.67+2.67)/2)<0.01,"Doubly Linked List weighted GPA");
        LocalDate today=LocalDate.now();
        var assignments=List.of(row("id",1L,"title","Assignment","due_date",Date.valueOf(today.plusDays(3))));
        var personal=List.of(row("id",2L,"title","Personal","due_date",Date.valueOf(today.plusDays(1))));
        var quiz=List.of(row("id",3L,"title","Quiz","scheduled_date",Date.valueOf(today.plusDays(1))));
        var order=WorkBridge.prioritize(assignments,personal,quiz);
        ok(order.size()==3 && order.get(0).id()==3,"Yasir MinHeap priority: lowest score (Quiz first)");
        ok(WorkBridge.score(1,1)==-4 && WorkBridge.score(1,2)==-2 && WorkBridge.score(1,3)==0,"Yasir priority weights 5/3/1");
        AttendanceBridge attendance=new AttendanceBridge();
        attendance.load(List.of(row("session_date",Date.valueOf(today),"course_code","CS101","is_present",true)));
        ok(attendance.stats().contains("100.00%"),"Circular Linked List attendance percentage");
        attendance.added(55L,today.toString(),"CS101",false);
        ok(attendance.undoLast()==55L,"Yasir Stack LIFO undo id");
        HabitAlertBridge habit=new HabitAlertBridge();
        habit.loadHabits(List.of(row("id",1,"habit_name","Reading","streak_count",3,"last_completed_date",Date.valueOf(today))));
        ok(habit.bestHabit().contains("Reading"),"Habit linked list");
        habit.loadAlerts(List.of(row("id",11,"message","First"),row("id",12,"message","Second")));
        ok(habit.nextAlertId()==11L && habit.nextAlertId()==12L,"Yasir FIFO Alert Queue");
        QuizBridge quizModule=new QuizBridge(); quizModule.recordAnswer(1);quizModule.recordAnswer(2);
        quizModule.addResult(123,1,"DSA");quizModule.addResult(123,2,"DSA");
        ok(quizModule.leaderboard().contains("2 points") && quizModule.leaderboard().split("Student 123",-1).length==2,"AVL duplicate-user replacement and QuickSort leaderboard");
        ok(quizModule.previousAnswer()==2 && quizModule.previousAnswer()==1,"Yasir quiz Stack LIFO");
        char[] pw="safePassword2026".toCharArray();String hash=Passwords.hash(pw);
        ok(hash.startsWith("pbkdf2$")&&Passwords.verify(pw,hash)&&!Passwords.verify("wrong".toCharArray(),hash),"PBKDF2 password hash/verify");
        System.out.println("ALL SELF-TESTS PASSED");
    }
}
