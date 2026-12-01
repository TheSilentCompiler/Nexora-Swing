package quizandexam;

import java.util.*;
import swing.Db;

/** Original quiz Stack, AVL result tree, and linked-list exam timetable. */
public class QuizBridge {
    private final ResultAVLTree results=new ResultAVLTree();
    private final ExamTimetableList timetable=new ExamTimetableList();
    private final QuizNavigationStack navigation=new QuizNavigationStack();
    public void loadResults(List<Map<String,Object>> rows){for(var r:rows)results.insertResult(new QuizResult(Db.integer(r,"user_id"),Db.integer(r,"score"),Db.str(r,"subject")));}
    public void loadExams(List<Map<String,Object>> rows){for(var r:rows)timetable.addExam(new Exam(Db.str(r,"subject"),Db.str(r,"exam_date"),Db.str(r,"week_topic")));}
    public String leaderboard(){return results.leaderboardText();}
    public String timetable(){
        if(timetable.head==null)return "No exams scheduled";
        StringBuilder b=new StringBuilder();
        for(ExamNode n=timetable.head;n!=null;n=n.next)
           b.append(n.data.subject).append(" • ").append(n.data.date).append(" • ").append(n.data.weekTopic).append('\n');
        return b.toString();
    }
    public void recordAnswer(int option){navigation.push(option);}
    public int previousAnswer(){return navigation.pop();}
    public int quizSize(){return 2;}
    public String question(int index){return index==0?"What is the time complexity of Binary Search?":"Which data structure uses LIFO?";}
    public String[] options(int index){return index==0?new String[]{"O(n)","O(log n)","O(n²)","O(1)"}:new String[]{"Queue","Array","Stack","Linked List"};}
    public int correct(int index){return index==0?1:2;}
    public void addResult(int userId,int score,String subject){results.insertResult(new QuizResult(userId,score,subject));}
}
