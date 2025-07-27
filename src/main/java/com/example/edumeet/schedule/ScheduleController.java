package com.example.edumeet.schedule;

import com.example.edumeet.DayController;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.StackPane;

import java.io.IOException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.TextStyle;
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

        int startDay = LocalDate.of(currentMonth.getYear(), currentMonth.getMonthValue(), 1).getDayOfWeek().getValue() % 7;
        int daysInMonth = currentMonth.lengthOfMonth();

        int day = 1;
        for (int row = 1; row <= 6 && day <= daysInMonth; row++) {
            for (int col = 0; col < 7; col++) {
                if (row == 1 && col < startDay) continue;
                if (day > daysInMonth) break;
//                FXMLLoader loader = new FXMLLoader(getClass().getResource("days.fxml"));
//                DayController dayController = loader.getController();
//                StackPane dayCell = loader.load();
//
//
//
//
//
//
//                if (currentMonth.atDay(day).equals(today)) {
//                    dayCell.getStyleClass().add("current-day");
//                }
//
//                dayController.setDayText(String.valueOf(day));
//                calendarGrid.add(dayCell, col, row);
                day++;
            }
        }
    }
}