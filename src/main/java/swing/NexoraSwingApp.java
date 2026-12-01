package swing;

import academicprogress.AcademicBridge;
import attendance.AttendanceBridge;
import authentication.AuthBridge;
import notificationsandalerts.HabitAlertBridge;
import quizandexam.QuizBridge;
import workplanning.WorkBridge;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.*;
import java.util.List;

/** Swing UI for DSA-based student planning and the MySQL database. */
public final class NexoraSwingApp {
    private static final Color BG=new Color(250,249,245), FORE=new Color(40,55,49), GREEN=new Color(59,104,77), PALE=new Color(226,237,224);
    private final JFrame frame=new JFrame("Nexora · Student Planner");
    private AuthBridge auth;
    private AuthBridge.UserSession session;
    private Repository repo;
    private AttendanceBridge undo=new AttendanceBridge();
    private HabitAlertBridge alerts=new HabitAlertBridge();
    private JTabbedPane currentTabs;

    public static void main(String[] args){SwingUtilities.invokeLater(()->new NexoraSwingApp().start());}
    private void start(){
        try { Db.check();auth=new AuthBridge(); }
        catch(Exception e){
            JOptionPane.showMessageDialog(null,"Cannot connect to nexora_swing MySQL database.\n1) Create schema using database/01_schema.sql in Workbench.\n2) Run RUN_WINDOWS.ps1 and enter MySQL password.\n\nTechnical error: "+e.getMessage(),"Database setup required",JOptionPane.ERROR_MESSAGE);return;
        }
        frame.setSize(1140,745);frame.setMinimumSize(new Dimension(900,600));frame.setLocationRelativeTo(null);frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        showLogin();frame.setVisible(true);
    }
    private JLabel label(String s,int size,boolean bold){JLabel l=new JLabel(s);l.setFont(new Font("SansSerif",bold?Font.BOLD:Font.PLAIN,size));l.setForeground(FORE);return l;}
    private JPanel panel(){JPanel p=new JPanel();p.setBackground(BG);return p;}
    private JButton button(String s,Runnable r){
        JButton b=new JButton(s);
        b.setFont(new Font("SansSerif",Font.BOLD,13));b.setBackground(PALE);b.setForeground(GREEN);
        b.setFocusPainted(false);b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(184,207,185)),new EmptyBorder(8,14,8,14)));
        b.addActionListener(e->attempt(r));return b;
    }
    private void attempt(Runnable r){try{r.run();}catch(Exception e){error(e);}}
    private void error(Exception e){JOptionPane.showMessageDialog(frame,e.getMessage()==null?e.toString():e.getMessage(),"Nexora",JOptionPane.ERROR_MESSAGE);}
    private interface Action {void run()throws Exception;}
    private void perform(Action a){try{a.run();}catch(Exception ex){error(ex);}}
    private String ask(String prompt,String initial){return (String)JOptionPane.showInputDialog(frame,prompt,"Nexora",JOptionPane.PLAIN_MESSAGE,null,null,initial);}
    private String required(String s,String name){if(s==null)throw new IllegalStateException("Cancelled");s=s.trim();if(s.isEmpty())throw new IllegalArgumentException(name+" is required");return s;}
    private int integer(String prompt,int def){return Integer.parseInt(required(ask(prompt,Integer.toString(def)),prompt));}
    private double decimal(String prompt,double def){return Double.parseDouble(required(ask(prompt,Double.toString(def)),prompt));}
    private LocalDate date(String prompt){return LocalDate.parse(required(ask(prompt+" (YYYY-MM-DD)",LocalDate.now().plusDays(2).toString()),prompt));}
    private long selectedId(JTable t){int row=t.getSelectedRow();if(row<0)throw new IllegalArgumentException("Select a row first");return Long.parseLong(t.getModel().getValueAt(t.convertRowIndexToModel(row),0).toString());}
    private void showLogin(){
        JPanel base=panel();base.setLayout(new GridBagLayout());
        JPanel card=panel();card.setPreferredSize(new Dimension(420,410));card.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(222,230,219)),new EmptyBorder(30,34,30,34)));card.setLayout(new BoxLayout(card,BoxLayout.Y_AXIS));
        JLabel name=label("N / NEXORA",29,true);name.setAlignmentX(Component.LEFT_ALIGNMENT);card.add(name);card.add(Box.createVerticalStrut(9));
        JLabel subtitle=label("Simple student DSA planner · Swing + MySQL",13,false);subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);card.add(subtitle);card.add(Box.createVerticalStrut(28));
        card.add(label("Student email",13,true));JTextField email=new JTextField();email.setMaximumSize(new Dimension(340,36));card.add(email);
        card.add(Box.createVerticalStrut(12));card.add(label("Password",13,true));JPasswordField password=new JPasswordField();password.setMaximumSize(new Dimension(340,36));card.add(password);card.add(Box.createVerticalStrut(23));
        JButton login=button("Sign in",()->perform(()->{char[] pw=password.getPassword();try{session=auth.login(email.getText(),pw);}finally{Arrays.fill(pw,'\0');}repo=new Repository(session.id());undo=new AttendanceBridge();alerts=new HabitAlertBridge();showMain();}));login.setAlignmentX(Component.LEFT_ALIGNMENT);card.add(login);card.add(Box.createVerticalStrut(12));
        JButton register=button("Create account",this::showRegister);register.setAlignmentX(Component.LEFT_ALIGNMENT);card.add(register);
        base.add(card);frame.setContentPane(base);frame.revalidate();frame.repaint();
    }
    /** A separate screen makes registration distinct from sign-in. */
    private void showRegister(){
        JPanel base=panel();base.setLayout(new GridBagLayout());
        JPanel card=panel();card.setPreferredSize(new Dimension(460,495));
        card.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(222,230,219)),new EmptyBorder(30,34,30,34)));
        card.setLayout(new BoxLayout(card,BoxLayout.Y_AXIS));
        JLabel heading=label("Create Nexora account",25,true);heading.setAlignmentX(Component.LEFT_ALIGNMENT);card.add(heading);
        card.add(Box.createVerticalStrut(9));
        JLabel note=label("Register with your email and a new password",13,false);note.setAlignmentX(Component.LEFT_ALIGNMENT);card.add(note);
        card.add(Box.createVerticalStrut(24));
        JLabel emailLabel=label("Student email",13,true);emailLabel.setAlignmentX(Component.LEFT_ALIGNMENT);card.add(emailLabel);
        JTextField email=new JTextField();email.setMaximumSize(new Dimension(350,36));email.setAlignmentX(Component.LEFT_ALIGNMENT);card.add(email);
        card.add(Box.createVerticalStrut(14));
        JLabel passwordLabel=label("Password (at least 8 characters)",13,true);passwordLabel.setAlignmentX(Component.LEFT_ALIGNMENT);card.add(passwordLabel);
        JPasswordField password=new JPasswordField();password.setMaximumSize(new Dimension(350,36));password.setAlignmentX(Component.LEFT_ALIGNMENT);card.add(password);
        card.add(Box.createVerticalStrut(14));
        JLabel confirmLabel=label("Confirm password",13,true);confirmLabel.setAlignmentX(Component.LEFT_ALIGNMENT);card.add(confirmLabel);
        JPasswordField confirm=new JPasswordField();confirm.setMaximumSize(new Dimension(350,36));confirm.setAlignmentX(Component.LEFT_ALIGNMENT);card.add(confirm);
        card.add(Box.createVerticalStrut(21));
        JButton create=button("Register",()->perform(()->{
            char[] pw=password.getPassword(), verify=confirm.getPassword();
            try {
                if(!Arrays.equals(pw,verify)) throw new IllegalArgumentException("Passwords do not match");
                auth.register(email.getText(),pw);
                JOptionPane.showMessageDialog(frame,"Account created successfully. Please sign in.");
                showLogin();
            } finally {Arrays.fill(pw,'\0');Arrays.fill(verify,'\0');password.setText("");confirm.setText("");}
        }));create.setAlignmentX(Component.LEFT_ALIGNMENT);card.add(create);
        card.add(Box.createVerticalStrut(11));
        JButton back=button("Back to sign in",this::showLogin);back.setAlignmentX(Component.LEFT_ALIGNMENT);card.add(back);
        base.add(card);frame.setContentPane(base);frame.revalidate();frame.repaint();
    }
    private void showMain(){
        JPanel base=panel();base.setLayout(new BorderLayout());
        JPanel top=panel();top.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0,0,1,0,new Color(225,232,222)),new EmptyBorder(12,22,12,22)));
        top.setLayout(new BorderLayout());top.add(label("N / NEXORA",24,true),BorderLayout.WEST);
        JPanel right=panel();right.add(label(session.email(),13,false));right.add(button("Sign out",()->{session=null;repo=null;currentTabs=null;showLogin();}));top.add(right,BorderLayout.EAST);base.add(top,BorderLayout.NORTH);
        JTabbedPane tabs=new JTabbedPane();currentTabs=tabs;
        tabs.setFont(new Font("SansSerif",Font.BOLD,13));
        tabs.setBackground(Color.WHITE);tabs.setForeground(GREEN);
        tabs.setTabLayoutPolicy(JTabbedPane.SCROLL_TAB_LAYOUT);
        tabs.addTab("Dashboard",dashboard());tabs.addTab("Academics",academics());tabs.addTab("Work Planning",work());tabs.addTab("Attendance",attendance());tabs.addTab("Habits & Alerts",habits());tabs.addTab("Quiz & Exams",quiz());
        tabs.addChangeListener(e->{ // Refresh a tab when user returns to it.
            int i=tabs.getSelectedIndex();if(i<0||session==null)return;
            reloadTab(i);
        });
        base.add(tabs,BorderLayout.CENTER);frame.setContentPane(base);frame.revalidate();frame.repaint();
    }
    private JPanel page(String title,String subtitle){
        JPanel p=panel();p.setLayout(new BorderLayout(12,12));p.setBorder(new EmptyBorder(19,24,24,24));
        JPanel heading=panel();heading.setLayout(new BoxLayout(heading,BoxLayout.Y_AXIS));
        heading.setBorder(new EmptyBorder(0,0,9,0));
        heading.add(label(title,25,true));heading.add(Box.createVerticalStrut(5));heading.add(label(subtitle,13,false));
        p.add(heading,BorderLayout.NORTH);return p;
    }
    private JTable table(List<Map<String,Object>> data,String... fields){
        Object[][] rows=new Object[data.size()][fields.length];for(int i=0;i<data.size();i++)for(int j=0;j<fields.length;j++)rows[i][j]=data.get(i).get(fields[j]);
        DefaultTableModel model=new DefaultTableModel(rows,fields){@Override public boolean isCellEditable(int row,int column){return false;}};
        JTable t=new JTable(model);t.setRowHeight(31);t.setFont(new Font("SansSerif",Font.PLAIN,13));t.getTableHeader().setFont(new Font("SansSerif",Font.BOLD,13));t.setFillsViewportHeight(true);t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);t.setAutoCreateRowSorter(true);
        t.setShowVerticalLines(false);t.setGridColor(new Color(234,239,233));
        t.getTableHeader().setBackground(PALE);t.getTableHeader().setForeground(FORE);
        t.setSelectionBackground(new Color(211,230,214));t.setSelectionForeground(FORE);
        return t;
    }
    private JPanel controls(JButton... buttons){JPanel p=panel();p.setLayout(new FlowLayout(FlowLayout.LEFT,10,5));for(JButton b:buttons)p.add(b);return p;}
    private void reloadTab(int i){
        if(currentTabs==null || session==null || i<0)return;
        try{switch(i){case 0->currentTabs.setComponentAt(i,dashboard());case 1->currentTabs.setComponentAt(i,academics());case 2->currentTabs.setComponentAt(i,work());case 3->currentTabs.setComponentAt(i,attendance());case 4->currentTabs.setComponentAt(i,habits());case 5->currentTabs.setComponentAt(i,quiz());default->{}}}
        catch(Exception ex){error(ex);}
    }
    private void refresh(){if(currentTabs!=null)reloadTab(currentTabs.getSelectedIndex());}
    // DashboardView displays persisted data; repository and DSA logic stay unchanged.
    private JPanel dashboard(){
        JPanel p=page("Student Dashboard","A clear view of your courses, attendance, deadlines and activity");
        perform(()->p.add(DashboardView.create(
            DashboardView.load(repo),session.email(),
            tab->currentTabs.setSelectedIndex(tab),this::refresh),BorderLayout.CENTER));
        return p;
    }
    private JPanel academics(){
        JPanel p=page("Academic Progress","Doubly linked list, weighted GPA, and Hash Table course lookup");
        perform(()->{
            var rows=repo.courses();JTable t=table(rows,"id","course_code","course_title","credit_hours","semester","marks","letter_grade","grade_points");
            JPanel bottom=panel();bottom.setLayout(new BoxLayout(bottom,BoxLayout.Y_AXIS));
            AcademicBridge index=new AcademicBridge(rows);bottom.add(label(String.format("GPA: %.2f     |     Courses: %d",index.gpa(),rows.size()),15,true));
            bottom.add(controls(button("+ Add course",()->perform(()->{
                String code=required(ask("Course code (e.g., CS-201)","CS-201"),"Code");String title=required(ask("Course title","Data Structures"),"Title");
                int credits=integer("Credit hours",3);String semester=required(ask("Semester","Semester 3"),"Semester");double marks=decimal("Marks 0-100",80);
                repo.addCourse(code,title,credits,semester,marks);refresh();
            })),button("Update marks",()->perform(()->{repo.updateMarks(selectedId(t),decimal("New marks",75));refresh();})),button("Delete enrollment",()->perform(()->{if(confirmDelete()) {repo.deleteCourse(selectedId(t));refresh();}})),button("Hash lookup",()->perform(()->{
                String code=required(ask("Enter course code", "CS-201"),"Code");JOptionPane.showMessageDialog(frame,index.find(code),"Custom Hash Table",JOptionPane.INFORMATION_MESSAGE);
            }))));
            p.add(new JScrollPane(t),BorderLayout.CENTER);p.add(bottom,BorderLayout.SOUTH);
        });return p;
    }
    private boolean confirmDelete(){return JOptionPane.showConfirmDialog(frame,"Delete this record?","Confirm",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION;}
    private JPanel work(){
        JPanel p=page("Work Planning · Priority Queue","Custom MinHeap priority: days remaining − task weight (lower score first)");
        perform(()->{
            List<WorkBridge.Prioritized> priority=WorkBridge.prioritize(repo.assignments(),repo.tasks(),repo.activeQuizzes());
            List<Map<String,Object>> rows=new ArrayList<>();for(var x:priority){Map<String,Object> r=new LinkedHashMap<>();r.put("id",x.id());r.put("title",x.title());r.put("type",x.source());r.put("days",x.days());r.put("score",x.score());rows.add(r);}
            JTable t=table(rows,"id","title","type","days","score");
            p.add(new JScrollPane(t),BorderLayout.CENTER);
            p.add(controls(button("+ Add work",()->perform(()->{
                String[] kinds={"Assignment","Personal"};String kind=(String)JOptionPane.showInputDialog(frame,"Work type","Add work",JOptionPane.QUESTION_MESSAGE,null,kinds,kinds[0]);if(kind==null)return;
                String title=required(ask("Title","Lab assignment"),"Title");LocalDate due=date("Due date");
                Repository.CourseOption course=null;
                if(kind.equals("Assignment")&&!repo.courseOptions().isEmpty())course=(Repository.CourseOption)JOptionPane.showInputDialog(frame,"Associated course (optional)","Course",JOptionPane.QUESTION_MESSAGE,null,repo.courseOptions().toArray(),repo.courseOptions().get(0));
                repo.addTask(kind,title,due,course==null?null:course.enrolmentId());refresh();
            })),button("Mark done",()->perform(()->{int r=t.getSelectedRow();if(r<0)throw new IllegalArgumentException("Select work first");int row=t.convertRowIndexToModel(r);String type=Objects.toString(t.getModel().getValueAt(row,2));if(type.equals("Quiz/Exam"))throw new IllegalArgumentException("Complete this in Quiz & Exams");repo.completeTask(type,Long.parseLong(t.getModel().getValueAt(row,0).toString()));refresh();})),button("Refresh",()->refresh())),BorderLayout.SOUTH);
        });return p;
    }
    private JPanel attendance(){
        JPanel p=page("Attendance · Circular Linked List","Records are saved in MySQL; the Undo Stack tracks new records in this session");
        perform(()->{
            var rows=repo.attendance();undo.load(rows);JTable t=table(rows,"id","session_date","course_code","is_present");
            p.add(new JScrollPane(t),BorderLayout.CENTER);
            JPanel bottom=panel();bottom.setLayout(new BoxLayout(bottom,BoxLayout.Y_AXIS));bottom.add(label(undo.stats(),15,true));
            bottom.add(controls(button("+ Mark attendance",()->perform(()->{
                var choices=repo.courseOptions();if(choices.isEmpty())throw new IllegalArgumentException("Add a course in Academics first");
                Repository.CourseOption course=(Repository.CourseOption)JOptionPane.showInputDialog(frame,"Course","Attendance",JOptionPane.PLAIN_MESSAGE,null,choices.toArray(),choices.get(0));if(course==null)return;
                LocalDate d=date("Session date");int present=JOptionPane.showConfirmDialog(frame,"Were you present?","Mark attendance",JOptionPane.YES_NO_CANCEL_OPTION);if(present==JOptionPane.CANCEL_OPTION||present==JOptionPane.CLOSED_OPTION)return;
                long id=repo.addAttendance(course.enrolmentId(),d,present==JOptionPane.YES_OPTION);
                String code=course.display().split(" — ")[0];undo.added(id,d.toString(),code,present==JOptionPane.YES_OPTION);refresh();
            })),button("Undo last new record",()->perform(()->{long id=undo.undoLast();repo.deleteAttendance(id);refresh();})),button("Refresh",()->refresh())));
            p.add(bottom,BorderLayout.SOUTH);
        });return p;
    }
    private JPanel habits(){
        JPanel p=page("Habits & Alerts","Linked list for habits and FIFO queue for notifications");
        perform(()->{
            var list=repo.habits();alerts.loadHabits(list);var unread=repo.unreadAlerts();alerts.loadAlerts(unread);
            JTable habitTable=table(list,"id","habit_name","streak_count","last_completed_date");JTable alertTable=table(unread,"id","message","created_at");
            JSplitPane split=new JSplitPane(JSplitPane.VERTICAL_SPLIT,new JScrollPane(habitTable),new JScrollPane(alertTable));split.setResizeWeight(.55);p.add(split,BorderLayout.CENTER);
            JPanel bottom=panel();bottom.setLayout(new BoxLayout(bottom,BoxLayout.Y_AXIS));bottom.add(label("Top habit: "+alerts.bestHabit()+"    |    Unread: "+alerts.unreadCount(),14,true));
            bottom.add(controls(button("+ Habit",()->perform(()->{repo.addHabit(required(ask("Habit name","Study DSA"),"Habit"));refresh();})),button("Log today",()->perform(()->{repo.logHabit(selectedId(habitTable),LocalDate.now());refresh();})),button("Delete habit",()->perform(()->{if(confirmDelete()){repo.deleteHabit(selectedId(habitTable));refresh();}})),button("+ Notification",()->perform(()->{repo.addAlert(required(ask("Notification message","Revise AVL rotations"),"Message"));refresh();})),button("Process next (FIFO)",()->perform(()->{repo.markAlertRead(alerts.nextAlertId());refresh();}))));
            p.add(bottom,BorderLayout.SOUTH);
        });return p;
    }
    private JPanel quiz(){
        JPanel p=page("Quiz & Exam","DSA quiz, Stack navigation, AVL results, and linked-list exam timetable");
        perform(()->{
            var quizzes=repo.quizzes();var exams=repo.exams();QuizBridge bridge=new QuizBridge();bridge.loadResults(repo.leaderboard());bridge.loadExams(exams);
            JTable quizTable=table(quizzes,"id","title","subject","scheduled_date","status");JTable examTable=table(exams,"id","subject","exam_date","week_topic");
            JSplitPane split=new JSplitPane(JSplitPane.VERTICAL_SPLIT,new JScrollPane(quizTable),new JScrollPane(examTable));split.setResizeWeight(.55);p.add(split,BorderLayout.CENTER);
            p.add(controls(button("+ Scheduled quiz",()->perform(()->{
                repo.addQuiz(required(ask("Quiz title","DSA Quiz"),"Title"),required(ask("Subject","DSA"),"Subject"),date("Quiz date"));refresh();
            })),button("Attempt DSA sample",()->perform(()->attemptQuiz(bridge,quizTable))),button("+ Exam",()->perform(()->{
                repo.addExam(required(ask("Subject","Computer Networks"),"Subject"),date("Exam date"),required(ask("Topic","Routing"),"Topic"));refresh();
            })),button("AVL leaderboard",()->JOptionPane.showMessageDialog(frame,bridge.leaderboard(),"AVL Leaderboard + QuickSort",JOptionPane.INFORMATION_MESSAGE)),button("Linked exam list",()->JOptionPane.showMessageDialog(frame,bridge.timetable(),"Linked-List Exam Timetable",JOptionPane.INFORMATION_MESSAGE)),button("Show recent results",()->perform(()->{
                List<Map<String,Object>> rows=repo.results();StringBuilder s=new StringBuilder("Recent attempts:\n");for(var r:rows)s.append(Db.str(r,"subject")).append(" : ").append(Db.integer(r,"score")).append("/").append(Db.integer(r,"total_questions")).append("\n");JOptionPane.showMessageDialog(frame,s.toString());
            }))),BorderLayout.SOUTH);
        });return p;
    }
    private void attemptQuiz(QuizBridge bridge,JTable selectedTable)throws Exception {
        Long qid=null;String subject="DSA";
        if(selectedTable.getSelectedRow()>=0){int r=selectedTable.convertRowIndexToModel(selectedTable.getSelectedRow());qid=Long.parseLong(selectedTable.getModel().getValueAt(r,0).toString());subject=Objects.toString(selectedTable.getModel().getValueAt(r,2));if(!subject.equalsIgnoreCase("DSA"))throw new IllegalArgumentException("The sample quiz tests DSA. Select a DSA quiz or deselect the row.");}
        QuizBridge navigation=new QuizBridge();
        int[] answers=new int[navigation.quizSize()];int q=0;
        while(q<navigation.quizSize()) {
            String[] options=navigation.options(q);String[] choices={options[0],options[1],options[2],options[3],"← Previous"};
            int ans=JOptionPane.showOptionDialog(frame,"Question "+(q+1)+" / "+navigation.quizSize()+"\n\n"+navigation.question(q),"DSA sample quiz",JOptionPane.DEFAULT_OPTION,JOptionPane.QUESTION_MESSAGE,null,choices,choices[0]);
            if(ans==-1)return;
            if(ans==4){if(q>0){navigation.previousAnswer();q--;}else JOptionPane.showMessageDialog(frame,"Already at first question");continue;}
            answers[q]=ans;navigation.recordAnswer(ans);q++;
        }
        int score=0;for(int i=0;i<answers.length;i++)if(answers[i]==navigation.correct(i))score++;
        repo.addResult(qid,score,answers.length,subject);
        navigation.addResult(Math.toIntExact(repo.userId()),score,subject);
        JOptionPane.showMessageDialog(frame,"Quiz completed. Score: "+score+" / "+answers.length+"\nRecorded in quiz_results (MySQL).","Results",JOptionPane.INFORMATION_MESSAGE);
        refresh();
    }

}
