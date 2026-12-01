package notificationsandalerts;

import java.util.*;
import swing.Db;

/** Reuses Yasir's custom linked list and FIFO queue without Java's built-in Queue. */
public class HabitAlertBridge {
    private final HabitTrackerList habits=new HabitTrackerList();
    private final AlertQueue queue=new AlertQueue();
    public void loadHabits(List<Map<String,Object>> rows){ habits.head=null;habits.tail=null;habits.count=0;for(var r:rows){Habit h=new Habit(Db.integer(r,"id"),Db.str(r,"habit_name"));h.streakCount=Db.integer(r,"streak_count");h.lastCompletedDate=Objects.toString(r.get("last_completed_date"),"None");habits.addHabit(h);} }
    public String bestHabit(){Habit best=null;for(HabitNode n=habits.head;n!=null;n=n.next){if(best==null||n.data.streakCount>best.streakCount)best=n.data;}return best==null?"No habits":best.habitName+" ("+best.streakCount+" days)";}
    public void loadAlerts(List<Map<String,Object>> rows){queue.front=null;queue.rear=null;queue.count=0;for(var r:rows)queue.enqueue(new Notification(Db.integer(r,"id"),Db.str(r,"message")));}
    public long nextAlertId(){return queue.dequeue().notificationId;}
    public int unreadCount(){return queue.count;}
}
