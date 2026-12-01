package swing;

import workplanning.WorkBridge;
import javax.swing.*;
import java.awt.*;
import java.sql.Date;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

/** Runs without MySQL: confirms dashboard calculations, navigation and rendering. */
public class DashboardViewTest {
    private static void ensure(boolean value,String message) {
        if(!value)throw new AssertionError(message);
    }
    private static JButton findButton(Component c,String text) {
        if(c instanceof JButton b && text.equals(b.getText()))return b;
        if(c instanceof Container container) for(Component child:container.getComponents()) {
            JButton result=findButton(child,text);
            if(result!=null)return result;
        }
        return null;
    }
    public static void main(String[] args) throws Exception {
        ensure(DashboardView.countPresent(List.of(
            Map.of("is_present",true),Map.of("is_present",0),Map.of("is_present",(byte)1)))==2,
            "Attendance count should support JDBC boolean and numeric values");
        LocalDate today=LocalDate.of(2026,11,30);
        List<Map<String,Object>> upcoming=DashboardView.futureQuizzes(List.of(
            Map.of("title","future","scheduled_date",Date.valueOf(today.plusDays(2))),
            Map.of("title","past","scheduled_date",Date.valueOf(today.minusDays(1))),
            Map.of("title","today","scheduled_date",Date.valueOf(today))),today);
        ensure(upcoming.size()==2 && "today".equals(upcoming.get(0).get("title")),"Future quiz filtering and sorting");
        var data=new DashboardView.Data(4,3.55,6,8,3,2,2,1,
            List.of(new WorkBridge.Prioritized(2,"DSA lab","Assignment",1,-2)),
            upcoming,List.of(Map.of("message","Review your notes")));
        AtomicInteger selected=new AtomicInteger(-1), refreshed=new AtomicInteger();
        SwingUtilities.invokeAndWait(()->{
            JPanel dashboard=DashboardView.create(data,"demo.student@example.com",selected::set,refreshed::incrementAndGet);
            ensure(findButton(dashboard,"Open Work Planning")!=null,"Scheduler button must exist");
            findButton(dashboard,"Open Work Planning").doClick();
            ensure(selected.get()==2,"Work Planning button must open tab 2");
            findButton(dashboard,"Attendance").doClick();
            ensure(selected.get()==3,"Attendance button must open tab 3");
            findButton(dashboard,"Refresh overview").doClick();
            ensure(refreshed.get()==1,"Refresh button must trigger reload");
            dashboard.setSize(1000,720);
            dashboard.doLayout();
        });
        System.out.println("PASS Dashboard attendance calculations, future quiz filtering, buttons and refresh");
    }
}
