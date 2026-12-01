package swing;

import academicprogress.AcademicBridge;
import workplanning.WorkBridge;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.IntConsumer;

/**
 * Visual dashboard only. The Repository still reads MySQL, and WorkBridge still
 * uses the custom MinHeap for priority ordering. No new backend algorithm.
 */
public final class DashboardView {
    private DashboardView() {}

    private static final Color BG = new Color(250,249,245);
    private static final Color WHITE = Color.WHITE;
    private static final Color TEXT = new Color(40,55,49);
    private static final Color MUTED = new Color(101,116,108);
    private static final Color GREEN = new Color(54,104,76);
    private static final Color LIGHT_GREEN = new Color(224,237,223);
    private static final Color LINE = new Color(223,231,220);

    /** Only the information this screen needs, collected once per refresh. */
    public record Data(
        int courses, double gpa, int present, int attendanceTotal,
        int openWork, int upcomingQuizzes, int habits, int unread,
        List<WorkBridge.Prioritized> rankedWork,
        List<Map<String,Object>> nextQuizzes,
        List<Map<String,Object>> unreadAlerts
    ) { }

    /** Read existing repository results; no changes to SQL schema or DSA logic. */
    public static Data load(Repository repo) throws SQLException {
        List<Map<String,Object>> courseRows = repo.courses();
        List<Map<String,Object>> assignments = repo.assignments();
        List<Map<String,Object>> personal = repo.tasks();
        List<Map<String,Object>> activeQuizzes = repo.activeQuizzes();
        List<Map<String,Object>> attendanceRows = repo.attendance();
        List<Map<String,Object>> habitRows = repo.habits();
        List<Map<String,Object>> alerts = repo.unreadAlerts();

        int present = countPresent(attendanceRows);
        List<WorkBridge.Prioritized> ranked = WorkBridge.prioritize(assignments, personal, activeQuizzes);
        List<Map<String,Object>> futureQuizzes = futureQuizzes(activeQuizzes, LocalDate.now());

        return new Data(courseRows.size(), new AcademicBridge(courseRows).gpa(), present,
            attendanceRows.size(), assignments.size()+personal.size(), futureQuizzes.size(),
            habitRows.size(), alerts.size(), ranked, futureQuizzes, alerts);
    }

    /** Package-visible pure calculation: testable without MySQL or a display. */
    static int countPresent(List<Map<String,Object>> records) {
        int count=0;
        for (var row:records) {
            Object value=row.get("is_present");
            if (value instanceof Boolean b && b) count++;
            else if (value instanceof Number n && n.intValue()!=0) count++;
        }
        return count;
    }

    /** Only upcoming dated quizzes belong in the 'Upcoming' list. */
    static List<Map<String,Object>> futureQuizzes(List<Map<String,Object>> rows, LocalDate today) {
        List<Map<String,Object>> future=new ArrayList<>();
        for (var row:rows) {
            LocalDate date=localDate(row.get("scheduled_date"));
            if (date!=null && !date.isBefore(today)) future.add(row);
        }
        future.sort(Comparator.comparing(row -> localDate(row.get("scheduled_date"))));
        return future;
    }

    private static LocalDate localDate(Object value) {
        if (value instanceof java.sql.Date sqlDate) return sqlDate.toLocalDate();
        if (value instanceof LocalDate date) return date;
        if (value!=null) {
            try {return LocalDate.parse(value.toString());} catch (Exception ignored) { }
        }
        return null;
    }

    public static JPanel create(Data data, String email, IntConsumer navigate, Runnable refresh) {
        JPanel holder=plain(new BorderLayout());
        JPanel content=plain();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBorder(new EmptyBorder(5,2,15,2));

        Rounded hero=surface(LIGHT_GREEN,LINE,new BorderLayout(14,8));
        JPanel heroWords=plain();heroWords.setLayout(new BoxLayout(heroWords,BoxLayout.Y_AXIS));
        heroWords.add(text("YOUR ACADEMIC SPACE",11,true,GREEN));
        heroWords.add(Box.createVerticalStrut(7));
        heroWords.add(text("Welcome back",25,true,TEXT));
        heroWords.add(Box.createVerticalStrut(5));
        heroWords.add(text(email,13,false,MUTED));
        hero.add(heroWords,BorderLayout.WEST);
        JPanel heroRight=plain();heroRight.setLayout(new BoxLayout(heroRight,BoxLayout.Y_AXIS));
        JLabel today=text(LocalDate.now().format(DateTimeFormatter.ofPattern("EEE, d MMM yyyy")),13,true,GREEN);
        today.setAlignmentX(Component.RIGHT_ALIGNMENT);heroRight.add(today);
        heroRight.add(Box.createVerticalStrut(13));
        JButton reload=action("Refresh overview",refresh,true);
        reload.setAlignmentX(Component.RIGHT_ALIGNMENT);heroRight.add(reload);
        hero.add(heroRight,BorderLayout.EAST);
        addSection(content,hero,126);
        gap(content,16);

        JPanel metrics=plain(new GridLayout(1,4,13,0));
        metrics.add(metric("COURSES",Integer.toString(data.courses()),"Enrolled courses","Open Academics",1,navigate));
        metrics.add(metric("WEIGHTED GPA",String.format(java.util.Locale.US,"%.2f",data.gpa()),"From course grades","View results",1,navigate));
        String attendanceValue=data.attendanceTotal()==0?"—":String.format(java.util.Locale.US,"%.1f%%",100.0*data.present()/data.attendanceTotal());
        metrics.add(metric("ATTENDANCE",attendanceValue,data.present()+" of "+data.attendanceTotal()+" present","View attendance",3,navigate));
        metrics.add(metric("OPEN WORK",Integer.toString(data.openWork()),"Assignments + personal tasks","Open planner",2,navigate));
        addSection(content,metrics,161);
        gap(content,16);

        JPanel middle=plain(new GridLayout(1,2,14,0));
        middle.add(priority(data,navigate));
        middle.add(attendance(data,navigate));
        addSection(content,middle,300);
        gap(content,16);

        JPanel bottom=plain(new GridLayout(1,2,14,0));
        bottom.add(quizzes(data,navigate));
        bottom.add(alerts(data,navigate));
        addSection(content,bottom,241);
        gap(content,12);

        JLabel note=text("Data comes from MySQL. Task ranking uses a custom MinHeap; the dashboard displays the results.",12,false,MUTED);
        note.setBorder(new EmptyBorder(2,5,2,0));
        addSection(content,note,25);

        JScrollPane scroll=new JScrollPane(content);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(BG);
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getVerticalScrollBar().setUnitIncrement(18);
        holder.add(scroll,BorderLayout.CENTER);
        return holder;
    }

    private static Rounded metric(String title,String value,String description,String buttonText,int tab,IntConsumer navigate) {
        Rounded card=surface(WHITE,LINE,new BorderLayout(0,9));
        JPanel details=plain();details.setLayout(new BoxLayout(details,BoxLayout.Y_AXIS));
        details.add(text(title,11,true,MUTED));details.add(Box.createVerticalStrut(9));
        details.add(text(value,26,true,TEXT));details.add(Box.createVerticalStrut(6));
        details.add(text(description,12,false,MUTED));
        card.add(details,BorderLayout.CENTER);
        card.add(action(buttonText,()->navigate.accept(tab),false),BorderLayout.SOUTH);
        card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        card.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseClicked(java.awt.event.MouseEvent e){navigate.accept(tab);}
        });
        return card;
    }

    private static Rounded priority(Data data,IntConsumer navigate) {
        Rounded card=surface(WHITE,LINE,new BorderLayout(0,12));
        card.add(header("Next up", "Custom MinHeap · lower score comes first"),BorderLayout.NORTH);
        JPanel items=plain();items.setLayout(new BoxLayout(items,BoxLayout.Y_AXIS));
        int limit=Math.min(4,data.rankedWork().size());
        if(limit==0)items.add(text("No open tasks or scheduled quizzes yet.",13,false,MUTED));
        for(int i=0;i<limit;i++) {
            WorkBridge.Prioritized row=data.rankedWork().get(i);
            items.add(item(row.title(),row.source()+"  ·  "+deadline(row.days())+"  ·  score "+row.score()));
            if(i+1<limit)items.add(Box.createVerticalStrut(11));
        }
        card.add(items,BorderLayout.CENTER);
        card.add(action("Open Work Planning",()->navigate.accept(2),false),BorderLayout.SOUTH);
        return card;
    }

    private static Rounded attendance(Data data,IntConsumer navigate) {
        Rounded card=surface(WHITE,LINE,new BorderLayout(0,15));
        card.add(header("Attendance overview","Goal: at least 75% attendance"),BorderLayout.NORTH);
        JPanel center=plain();center.setLayout(new BoxLayout(center,BoxLayout.Y_AXIS));
        int percent=data.attendanceTotal()==0?0:(int)Math.round(100.0*data.present()/data.attendanceTotal());
        center.add(text(data.attendanceTotal()==0?"No sessions recorded":String.format(java.util.Locale.US,"%.1f%% overall attendance",100.0*data.present()/data.attendanceTotal()),20,true,TEXT));
        center.add(Box.createVerticalStrut(10));
        JProgressBar progress=new JProgressBar(0,100);progress.setValue(percent);
        progress.setStringPainted(true);progress.setString(data.attendanceTotal()==0?"No data":percent+"%");
        progress.setForeground(data.attendanceTotal()>0&&percent<75?new Color(182,111,52):GREEN);
        progress.setBackground(LIGHT_GREEN);progress.setPreferredSize(new Dimension(200,26));
        progress.setMaximumSize(new Dimension(Integer.MAX_VALUE,26));
        center.add(progress);center.add(Box.createVerticalStrut(9));
        center.add(text(data.present()+" attended / "+data.attendanceTotal()+" total recorded sessions",13,false,MUTED));
        center.add(Box.createVerticalStrut(16));
        center.add(text("TRACKED HABITS: "+data.habits()+"    ·    UNREAD ALERTS: "+data.unread(),12,true,GREEN));
        card.add(center,BorderLayout.CENTER);
        JPanel shortcuts=plain(new GridLayout(1,2,10,0));
        shortcuts.add(action("Attendance",()->navigate.accept(3),false));
        shortcuts.add(action("Habits & Alerts",()->navigate.accept(4),false));
        card.add(shortcuts,BorderLayout.SOUTH);
        return card;
    }

    private static Rounded quizzes(Data data,IntConsumer navigate){
        Rounded card=surface(WHITE,LINE,new BorderLayout(0,11));
        card.add(header("Upcoming quizzes","Scheduled today or later · "+data.upcomingQuizzes()+" total"),BorderLayout.NORTH);
        JPanel list=plain();list.setLayout(new BoxLayout(list,BoxLayout.Y_AXIS));
        if(data.nextQuizzes().isEmpty())list.add(text("No upcoming quizzes. Add one in Quiz & Exams.",13,false,MUTED));
        int n=Math.min(3,data.nextQuizzes().size());
        for(int i=0;i<n;i++){
            var q=data.nextQuizzes().get(i);
            list.add(item(Db.str(q,"title"),Db.str(q,"subject")+"  ·  "+Db.str(q,"scheduled_date")));
            if(i+1<n)list.add(Box.createVerticalStrut(10));
        }
        card.add(list,BorderLayout.CENTER);
        card.add(action("Open Quiz & Exams",()->navigate.accept(5),false),BorderLayout.SOUTH);
        return card;
    }

    private static Rounded alerts(Data data,IntConsumer navigate) {
        Rounded card=surface(WHITE,LINE,new BorderLayout(0,11));
        card.add(header("Unread notifications",data.unread()+" unread · processed FIFO in Habits & Alerts"),BorderLayout.NORTH);
        JPanel list=plain();list.setLayout(new BoxLayout(list,BoxLayout.Y_AXIS));
        if(data.unreadAlerts().isEmpty())list.add(text("No unread alerts at the moment.",13,false,MUTED));
        int n=Math.min(3,data.unreadAlerts().size());
        for(int i=0;i<n;i++){
            var r=data.unreadAlerts().get(i);
            list.add(text("•  "+shorten(Db.str(r,"message"),66),13,false,TEXT));
            if(i+1<n)list.add(Box.createVerticalStrut(12));
        }
        card.add(list,BorderLayout.CENTER);
        card.add(action("Manage notifications",()->navigate.accept(4),false),BorderLayout.SOUTH);
        return card;
    }

    private static String deadline(int days) {
        if(days<0)return "Overdue "+(-days)+" d";
        if(days==0)return "Due today";
        if(days==1)return "Due tomorrow";
        return "In "+days+" days";
    }
    private static String shorten(String value,int max) {
        return value.length()>max?value.substring(0,max-1)+"…":value;
    }
    private static JPanel header(String title,String description) {
        JPanel box=plain();box.setLayout(new BoxLayout(box,BoxLayout.Y_AXIS));
        box.add(text(title,18,true,TEXT));box.add(Box.createVerticalStrut(4));
        box.add(text(description,12,false,MUTED));return box;
    }
    private static JPanel item(String name,String detail) {
        JPanel box=plain();box.setLayout(new BoxLayout(box,BoxLayout.Y_AXIS));
        JLabel title=text(shorten(name,54),13,true,TEXT);title.setToolTipText(name);
        box.add(title);box.add(Box.createVerticalStrut(3));
        JLabel subtitle=text(detail,12,false,MUTED);subtitle.setToolTipText(detail);box.add(subtitle);
        return box;
    }
    private static JLabel text(String value,int size,boolean bold,Color color) {
        JLabel label=new JLabel(value);
        label.setFont(new Font("SansSerif",bold?Font.BOLD:Font.PLAIN,size));
        label.setForeground(color);return label;
    }
    private static JButton action(String text,Runnable operation,boolean primary) {
        JButton b=new JButton(text);
        b.setFont(new Font("SansSerif",Font.BOLD,12));
        b.setForeground(primary?WHITE:GREEN);
        b.setBackground(primary?GREEN:LIGHT_GREEN);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setFocusPainted(false);
        b.setBorder(new EmptyBorder(8,10,8,10));
        b.addActionListener(e->operation.run());return b;
    }
    private static void gap(JPanel parent,int height){parent.add(Box.createVerticalStrut(height));}
    private static void addSection(JPanel parent,JComponent item,int height){
        item.setAlignmentX(Component.LEFT_ALIGNMENT);
        item.setPreferredSize(new Dimension(830,height));
        item.setMaximumSize(new Dimension(Integer.MAX_VALUE,height));
        parent.add(item);
    }
    private static JPanel plain(){JPanel p=new JPanel();p.setOpaque(false);return p;}
    private static JPanel plain(LayoutManager layout){JPanel p=new JPanel(layout);p.setOpaque(false);return p;}
    private static Rounded surface(Color fill,Color outline,LayoutManager layout){
        Rounded p=new Rounded(fill,outline);p.setLayout(layout);p.setBorder(new EmptyBorder(17,19,17,19));return p;
    }
    /** Only visual rounded corners; no external UI framework or dependency. */
    private static final class Rounded extends JPanel {
        private final Color fill,outline;
        private Rounded(Color fill,Color outline){this.fill=fill;this.outline=outline;setOpaque(false);}
        @Override protected void paintComponent(Graphics g){
            Graphics2D g2=(Graphics2D)g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(fill);g2.fillRoundRect(0,0,getWidth()-1,getHeight()-1,18,18);
            g2.setColor(outline);g2.drawRoundRect(0,0,getWidth()-1,getHeight()-1,18,18);
            g2.dispose();super.paintComponent(g);
        }
    }
}
