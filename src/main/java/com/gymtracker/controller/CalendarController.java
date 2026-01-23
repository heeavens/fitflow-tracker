package com.gymtracker.controller;

import com.gymtracker.model.dto.WorkoutDetailDto;
import com.gymtracker.model.dto.WorkoutSummaryDto;
import com.gymtracker.model.entity.User;
import com.gymtracker.service.CalendarService;
import com.gymtracker.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/calendar")
public class CalendarController {

    private final CalendarService calendarService;
    private final UserService userService;

    public CalendarController(CalendarService calendarService, UserService userService) {
        this.calendarService = calendarService;
        this.userService = userService;
    }

    @GetMapping
    public String calendarPage(Principal principal,
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) Integer month,
            @RequestHeader(value = "HX-Request", required = false) String hxRequest,
            Model model) {
        User user = userService.findByUsername(principal.getName());

        LocalDate now = LocalDate.now();
        int displayYear = year != null ? year : now.getYear();
        int displayMonth = month != null ? month : now.getMonthValue();

        Map<LocalDate, Long> workouts = calendarService.getWorkoutsForMonth(user, displayYear, displayMonth);
        YearMonth yearMonth = YearMonth.of(displayYear, displayMonth);

        model.addAttribute("workouts", workouts);
        model.addAttribute("yearMonth", yearMonth);
        model.addAttribute("year", displayYear);
        model.addAttribute("month", displayMonth);
        model.addAttribute("activeTab", "calendar");

        if (hxRequest != null) {
            return "calendar/partials/content :: content";
        }
        return "calendar/index";
    }

    @GetMapping("/month")
    public String getMonth(Principal principal,
            @RequestParam int year,
            @RequestParam int month,
            Model model) {
        User user = userService.findByUsername(principal.getName());

        Map<LocalDate, Long> workouts = calendarService.getWorkoutsForMonth(user, year, month);
        YearMonth yearMonth = YearMonth.of(year, month);

        model.addAttribute("workouts", workouts);
        model.addAttribute("yearMonth", yearMonth);
        model.addAttribute("year", year);
        model.addAttribute("month", month);

        return "fragments/calendar-grid :: calendarGrid";
    }

    @GetMapping("/workout/{id}")
    public String getWorkoutDetails(@PathVariable Long id, Principal principal, Model model) {
        User user = userService.findByUsername(principal.getName());
        WorkoutDetailDto details = calendarService.getWorkoutDetails(user, id);
        model.addAttribute("workout", details);
        return "fragments/workout-details :: detailsModal";
    }

    @GetMapping("/workout/{id}/json")
    @ResponseBody
    public ResponseEntity<WorkoutDetailDto> getWorkoutDetailsJson(@PathVariable Long id, Principal principal) {
        User user = userService.findByUsername(principal.getName());
        WorkoutDetailDto details = calendarService.getWorkoutDetails(user, id);
        return ResponseEntity.ok(details);
    }

    @GetMapping("/workouts")
    @ResponseBody
    public ResponseEntity<Map<LocalDate, Long>> getWorkoutsForMonth(Principal principal,
            @RequestParam int year,
            @RequestParam int month) {
        User user = userService.findByUsername(principal.getName());
        Map<LocalDate, Long> workouts = calendarService.getWorkoutsForMonth(user, year, month);
        return ResponseEntity.ok(workouts);
    }

    @GetMapping("/workouts/list")
    @ResponseBody
    public ResponseEntity<List<WorkoutSummaryDto>> getWorkoutsListForMonth(Principal principal,
            @RequestParam int year,
            @RequestParam int month) {
        User user = userService.findByUsername(principal.getName());
        List<WorkoutSummaryDto> workouts = calendarService.getWorkoutsForMonthList(user, year, month);
        return ResponseEntity.ok(workouts);
    }
}
