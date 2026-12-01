package swing;

import academicprogress.AcademicBridge;
import java.sql.*;
import java.time.LocalDate;
import java.util.*;

/** Simple JDBC operations matching the teammate-aligned schema. Every query is scoped to a user. */
public final class Repository {
    public record CourseOption(long enrolmentId,String display) { @Override public String toString(){return display;} }
    private final long user;
    public Repository(long user){this.user=user;}
    public long userId(){return user;}
    public List<Map<String,Object>> courses() throws SQLException {
        return Db.query("SELECT sc.id, c.course_code, c.course_title, c.credit_hours, sc.semester, COALESCE(cr.marks,0) AS marks, COALESCE(cr.letter_grade,'F') AS letter_grade, COALESCE(cr.grade_points,0) AS grade_points FROM student_courses sc JOIN courses c ON c.id=sc.course_id LEFT JOIN course_results cr ON cr.student_course_id=sc.id WHERE sc.user_id=? ORDER BY sc.id",user);
    }
    public List<CourseOption> courseOptions() throws SQLException {
        List<CourseOption> out=new ArrayList<>();
        for(var r:courses())out.add(new CourseOption(Db.lng(r,"id"),Db.str(r,"course_code")+" — "+Db.str(r,"course_title")));
        return out;
    }
    public void addCourse(String code,String name,int credits,String semester,double marks) throws SQLException {
        var g=AcademicBridge.grade(credits,marks);
        if(code.isBlank()||name.isBlank()||semester.isBlank())throw new IllegalArgumentException("Course fields cannot be blank");
        try(Connection c=Db.connect()) {
            c.setAutoCommit(false);
            try {
                long courseId;
                try(PreparedStatement p=Db.prepare(c,"INSERT INTO courses(course_code,course_title,credit_hours) VALUES (?,?,?) ON DUPLICATE KEY UPDATE id=LAST_INSERT_ID(id)",code.toUpperCase(Locale.ROOT),name,credits)){
                    p.executeUpdate();try(Statement s=c.createStatement();ResultSet rs=s.executeQuery("SELECT LAST_INSERT_ID()")){rs.next();courseId=rs.getLong(1);}
                }
                long id;
                try(PreparedStatement p=c.prepareStatement("INSERT INTO student_courses(user_id,course_id,semester) VALUES(?,?,?)",Statement.RETURN_GENERATED_KEYS)){
                    p.setLong(1,user);p.setLong(2,courseId);p.setString(3,semester);p.executeUpdate();try(ResultSet rs=p.getGeneratedKeys()){rs.next();id=rs.getLong(1);}
                }
                try(PreparedStatement p=Db.prepare(c,"INSERT INTO course_results(student_course_id,marks,letter_grade,grade_points) VALUES (?,?,?,?)",id,marks,g.letter(),g.points())){p.executeUpdate();}
                c.commit();
            } catch(Exception e){c.rollback();if(e instanceof SQLException ex)throw ex;throw new SQLException(e.getMessage(),e);}
        }
    }
    public void updateMarks(long enrollment,double marks) throws SQLException {
        var r=Db.query("SELECT c.credit_hours FROM student_courses sc JOIN courses c ON c.id=sc.course_id WHERE sc.id=? AND sc.user_id=?",enrollment,user);
        if(r.isEmpty()) throw new SQLException("Course not found");
        var g=AcademicBridge.grade(Db.integer(r.get(0),"credit_hours"),marks);
        Db.update("UPDATE course_results cr JOIN student_courses sc ON sc.id=cr.student_course_id SET cr.marks=?,cr.letter_grade=?,cr.grade_points=? WHERE sc.id=? AND sc.user_id=?",marks,g.letter(),g.points(),enrollment,user);
    }
    public void deleteCourse(long id) throws SQLException {Db.update("DELETE FROM student_courses WHERE id=? AND user_id=?",id,user);}

    public void addTask(String type,String title,LocalDate due,Long enrollment) throws SQLException {
        if(title==null||title.isBlank())throw new IllegalArgumentException("Task title required");
        if(type.equals("Assignment")){
            if(enrollment!=null && Db.query("SELECT id FROM student_courses WHERE id=? AND user_id=?",enrollment,user).isEmpty())throw new SQLException("Course does not belong to account");
            Db.insert("INSERT INTO assignments(user_id,student_course_id,title,due_date) VALUES(?,?,?,?)",user,enrollment,title,due);
        } else if(type.equals("Personal")) Db.insert("INSERT INTO personal_tasks(user_id,title,due_date) VALUES(?,?,?)",user,title,due);
        else throw new IllegalArgumentException("Unknown task type");
    }
    public List<Map<String,Object>> assignments()throws SQLException{return Db.query("SELECT id,title,due_date FROM assignments WHERE user_id=? AND status='OPEN'",user);}
    public List<Map<String,Object>> tasks()throws SQLException{return Db.query("SELECT id,title,due_date FROM personal_tasks WHERE user_id=? AND status='OPEN'",user);}
    public void completeTask(String type,long id)throws SQLException {
        String table=type.equals("Assignment")?"assignments":type.equals("Personal")?"personal_tasks":null;
        if(table==null)throw new IllegalArgumentException("Only assignment/personal task can be completed here");
        Db.update("UPDATE "+table+" SET status='DONE' WHERE id=? AND user_id=?",id,user);
    }

    public List<Map<String,Object>> attendance()throws SQLException {
        return Db.query("SELECT ar.id, a.session_date, c.course_code, ar.is_present FROM attendance_records ar JOIN attendance_sessions a ON a.id=ar.attendance_session_id JOIN student_courses sc ON sc.id=a.student_course_id JOIN courses c ON c.id=sc.course_id WHERE ar.user_id=? AND sc.user_id=? ORDER BY a.session_date,ar.id",user,user);
    }
    public long addAttendance(long enrollment,LocalDate when,boolean present)throws SQLException {
        try(Connection c=Db.connect()){
            c.setAutoCommit(false);
            try {
                long session;
                try(PreparedStatement p=Db.prepare(c,"SELECT id FROM student_courses WHERE id=? AND user_id=?",enrollment,user);ResultSet r=p.executeQuery()){if(!r.next())throw new SQLException("Course not found");}
                try(PreparedStatement p=Db.prepare(c,"INSERT INTO attendance_sessions(student_course_id,session_date) VALUES(?,?) ON DUPLICATE KEY UPDATE id=LAST_INSERT_ID(id)",enrollment,when)) {p.executeUpdate();}
                try(Statement st=c.createStatement();ResultSet rs=st.executeQuery("SELECT LAST_INSERT_ID()")){rs.next();session=rs.getLong(1);}
                long id;
                try(PreparedStatement p=c.prepareStatement("INSERT INTO attendance_records(attendance_session_id,user_id,is_present) VALUES(?,?,?)",Statement.RETURN_GENERATED_KEYS)){
                    p.setLong(1,session);p.setLong(2,user);p.setBoolean(3,present);p.executeUpdate();try(ResultSet rs=p.getGeneratedKeys()){rs.next();id=rs.getLong(1);}
                }
                c.commit();return id;
            }catch(Exception e){c.rollback();if(e instanceof SQLException ex)throw ex;throw new SQLException(e.getMessage(),e);}
        }
    }
    public void deleteAttendance(long id)throws SQLException {
        Db.update("DELETE FROM attendance_records WHERE id=? AND user_id=?",id,user);
    }

    public List<Map<String,Object>> habits()throws SQLException{return Db.query("SELECT * FROM habits WHERE user_id=? ORDER BY id",user);}
    public void addHabit(String title)throws SQLException {if(title.isBlank())throw new IllegalArgumentException("Habit required");Db.insert("INSERT INTO habits(user_id,habit_name) VALUES(?,?)",user,title);}
    public void deleteHabit(long id)throws SQLException{Db.update("DELETE FROM habits WHERE id=? AND user_id=?",id,user);}
    public void logHabit(long id,LocalDate date)throws SQLException {
        try(Connection c=Db.connect()){
            c.setAutoCommit(false);
            try {
                java.sql.Date previous=null;int streak=0;
                try(PreparedStatement p=Db.prepare(c,"SELECT streak_count,last_completed_date FROM habits WHERE id=? AND user_id=? FOR UPDATE",id,user);ResultSet rs=p.executeQuery()) {
                    if(!rs.next())throw new SQLException("Habit not found");streak=rs.getInt(1);previous=rs.getDate(2);
                }
                if(previous!=null && !previous.toLocalDate().isBefore(date)) throw new SQLException("Choose a day after your last check-in");
                int next=previous!=null && previous.toLocalDate().plusDays(1).equals(date)?streak+1:1;
                try(PreparedStatement p=Db.prepare(c,"INSERT INTO habit_logs(habit_id,log_date) VALUES(?,?)",id,date)){p.executeUpdate();}
                try(PreparedStatement p=Db.prepare(c,"UPDATE habits SET streak_count=?,last_completed_date=? WHERE id=? AND user_id=?",next,date,id,user)){p.executeUpdate();}
                try(PreparedStatement p=Db.prepare(c,"INSERT INTO notifications(user_id,message) VALUES(?,?)",user,"Habit completed on "+date+" (streak: "+next+")")){p.executeUpdate();}
                c.commit();
            }catch(Exception e){c.rollback();if(e instanceof SQLException ex)throw ex;throw new SQLException(e.getMessage(),e);}
        }
    }
    public List<Map<String,Object>> unreadAlerts()throws SQLException{return Db.query("SELECT id,message,created_at FROM notifications WHERE user_id=? AND is_read=0 ORDER BY id",user);}
    public void addAlert(String message)throws SQLException{if(message.isBlank())throw new IllegalArgumentException("Message required");Db.insert("INSERT INTO notifications(user_id,message) VALUES(?,?)",user,message);}
    public void markAlertRead(long id)throws SQLException{Db.update("UPDATE notifications SET is_read=1 WHERE id=? AND user_id=?",id,user);}

    public void addQuiz(String title,String subject,LocalDate due)throws SQLException{
        if(title.isBlank()||subject.isBlank())throw new IllegalArgumentException("Quiz title and subject required");
        Db.insert("INSERT INTO quizzes(user_id,title,subject,scheduled_date) VALUES(?,?,?,?)",user,title,subject,due);
    }
    public List<Map<String,Object>> quizzes()throws SQLException {return Db.query("SELECT id,title,subject,scheduled_date,status FROM quizzes WHERE user_id=? ORDER BY scheduled_date,id",user);}
    public List<Map<String,Object>> activeQuizzes()throws SQLException {return Db.query("SELECT id,title,subject,scheduled_date FROM quizzes WHERE user_id=? AND status='UPCOMING'",user);}
    public void completeQuiz(long id)throws SQLException{Db.update("UPDATE quizzes SET status='COMPLETED' WHERE id=? AND user_id=?",id,user);}
    public void addResult(Long quizId,int score,int total,String subject)throws SQLException {
        if(quizId!=null && Db.query("SELECT id FROM quizzes WHERE id=? AND user_id=?",quizId,user).isEmpty())throw new SQLException("Quiz not found");
        Db.insert("INSERT INTO quiz_results(user_id,quiz_id,subject,score,total_questions) VALUES(?,?,?,?,?)",user,quizId,subject,score,total);
        if(quizId!=null)completeQuiz(quizId);
    }
    public List<Map<String,Object>> results()throws SQLException {return Db.query("SELECT user_id,subject,score,total_questions,taken_at FROM quiz_results WHERE user_id=? ORDER BY taken_at DESC,id DESC",user);}
    public List<Map<String,Object>> leaderboard()throws SQLException {return Db.query("SELECT user_id,subject,score FROM quiz_results ORDER BY taken_at,id");}
    public void addExam(String subject,LocalDate date,String topic)throws SQLException{
        if(subject.isBlank()||topic.isBlank())throw new IllegalArgumentException("Subject/topic required");
        Db.insert("INSERT INTO exams(user_id,subject,exam_date,week_topic) VALUES(?,?,?,?)",user,subject,date,topic);
    }
    public List<Map<String,Object>> exams()throws SQLException {return Db.query("SELECT id,subject,exam_date,week_topic FROM exams WHERE user_id=? ORDER BY exam_date,id",user);}
}
