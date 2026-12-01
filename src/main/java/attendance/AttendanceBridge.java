package attendance;

import java.util.*;
import swing.Db;

/** Original circular linked list and original Stack; undo is intentionally session-only. */
public class AttendanceBridge {
    private final CircularAttendanceList circular=new CircularAttendanceList();
    private final UndoStack undo=new UndoStack();
    private final IdentityHashMap<AttendanceRecord,Long> ids=new IdentityHashMap<>();
    public void load(List<Map<String,Object>> rows){
        circular.head=null;circular.tail=null;circular.count=0;
        for(var r:rows)circular.addRecord(new AttendanceRecord(Db.str(r,"session_date"),Db.str(r,"course_code"),Db.integer(r,"is_present")!=0));
    }
    public void added(long recordId,String date,String code,boolean present){ AttendanceRecord r=new AttendanceRecord(date,code,present);circular.addRecord(r);undo.push(r);ids.put(r,recordId); }
    public long undoLast(){AttendanceRecord r=undo.pop();Long id=ids.remove(r);if(id==null)throw new IllegalStateException("Not an active session edit");return id;}
    public String stats(){int present=0;int count=circular.count;Node p=circular.head;if(p!=null){do{if(p.data.isPresent)present++;p=p.next;}while(p!=circular.head);}double rate=count==0?0:100d*present/count;return String.format("Present %d / %d   |   %.2f%%   |   %s",present,count,rate,rate<75?"Below 75%":"At/above 75%");}
}
