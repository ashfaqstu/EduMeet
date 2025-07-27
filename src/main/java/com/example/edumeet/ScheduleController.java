package com.example.edumeet;

import com.example.edumeet.models.ExamScript;
import com.example.edumeet.models.ScheduledClass;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.StackPane;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.List;
import java.util.Locale;

public class ScheduleController {

    @FXML private Label monthLabel;
    @FXML private GridPane calendarGrid;

    public void initialize() throws IOException {
        LocalDate today = LocalDate.now();
        YearMonth currentMonth = YearMonth.from(today);
        monthLabel.setText(currentMonth.getMonth().getDisplayName(TextStyle.FULL, Locale.ENGLISH) + " " + currentMonth.getYear());

        String[] days = {"Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat"};
        for (int i = 0; i < 7; i++) {
            Label dayName = new Label(days[i]);
            dayName.getStyleClass().add("day-header");
            calendarGrid.add(dayName, i, 0);
        }


        ExamScript e1 = new ExamScript("jjjdssssssssffjfj");
        e1.setTopicName("afsddf sdfs fdssfss sssssssss sss sss sssd  bcd");
        LocalDateTime l = LocalDateTime.now();
        e1.setScheduledFor(l);
        ExamScript e2 = new ExamScript("jjjdssssssssffjfj");
        e2.setTopicName("afsddf sdfs");
        LocalDateTime l2 =  LocalDateTime.of(2025, 7, 20, 10, 30);

        e2.setScheduledFor(l2);

        int startDay = LocalDate.of(currentMonth.getYear(), currentMonth.getMonthValue(), 1).getDayOfWeek().getValue() % 7;
        int daysInMonth = currentMonth.lengthOfMonth();

        List<ExamScript> examScripts = null;
        try {
            examScripts = ServerHandler.getScheduledExamsOfThisMonth(SessionTracker.getSessionId());
        } catch (UnauthorizedAccessException e) {
            // TODO Auto-generated catch block
            Router.routToLogin();
            e.printStackTrace();
        } catch (RuntimeException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        } catch (CouldNotConnectToServer e) {
            // TODO Auto-generated catch block
            Router.routToLogin();
            e.printStackTrace();
        }

        List<ScheduledClass> scheduledClasses = null;
        try {
            scheduledClasses = ServerHandler.getScheduledClassesOfThisMonth(SessionTracker.getSessionId());
        } catch (UnauthorizedAccessException e) {
            // TODO Auto-generated catch block
            Router.routToLogin();
            e.printStackTrace();
        } catch (RuntimeException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        } catch (CouldNotConnectToServer e) {
            // TODO Auto-generated catch block
            Router.routToLogin();
            e.printStackTrace();
        }
        

        int day = 1;
        for (int row = 1; row <= 6 && day <= daysInMonth; row++) {
            for (int col = 0; col < 7; col++) {
                if (row == 1 && col < startDay) continue;
                if (day > daysInMonth) break;
                FXMLLoader loader = new FXMLLoader(getClass().getResource("days.fxml"));
                //System.out.println(loader);
                StackPane dayCell = loader.load();
                DayController dayController = loader.getController();

                // if (currentMonth.atDay(day).equals(e1.getScheduledFor().toLocalDate())) {
                //     dayController.addEvent("Exam " + e1.getTopicName());
                // }
                // if (currentMonth.atDay(day).equals(e2.getScheduledFor().toLocalDate())) {
                //     dayController.addEvent("Class " + e2.getTopicName());
                // }

                for(ExamScript examScript : examScripts) {
                    if (currentMonth.atDay(day).equals(examScript.getScheduledFor().toLocalDate())) {
                        dayController.addEvent("Exam " + examScript.getTopicName());
                    }
                }

                for(ScheduledClass scheduledClass : scheduledClasses) {
                    if (currentMonth.atDay(day).equals(scheduledClass.getScheduledFor().toLocalDate())) {
                        dayController.addEvent("Class " + scheduledClass.getClassName());
                    }
                }



                if (currentMonth.atDay(day).equals(today)) {
                    dayCell.getStyleClass().add("current-day");
                }

                dayController.setDayText(String.valueOf(day));
                calendarGrid.add(dayCell, col, row);
                day++;
            }
        }
    }
}