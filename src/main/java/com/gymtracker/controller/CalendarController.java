// [CHANGE LOG]
// - Implemented session persistence for workout selection (lastWorkoutId)
// - Added workoutId parameter to calendarPage for deep linking
// - Added getWorkoutDetails method using session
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
            @RequestParam(required = false) Long workoutId,
            @RequestHeader(value = "HX-Request", required = false) String hxRequest,
            Model model,
            jakarta.servlet.http.HttpSession session) {
        User user = userService.findByUsername(principal.getName());

        Long resolvedWorkoutId = workoutId;
        if (resolvedWorkoutId == null) {
            resolvedWorkoutId = (Long) session.getAttribute("lastWorkoutId");
        } else {
            session.setAttribute("lastWorkoutId", resolvedWorkoutId);
        }

        WorkoutDetailDto selectedWorkout = null;
        if (resolvedWorkoutId != null) {
            try {
                selectedWorkout = calendarService.getWorkoutDetails(user, resolvedWorkoutId);
                model.addAttribute("workout", selectedWorkout);
            } catch (Exception e) {
                // Ignore if workout not found or doesn't belong to user
                session.removeAttribute("lastWorkoutId");
            }
        }

        LocalDate now = LocalDate.now();
        int displayYear;
        int displayMonth;

        if (year != null && month != null) {
            displayYear = year;
            displayMonth = month;
        } else if (selectedWorkout != null) {
            displayYear = selectedWorkout.getDate().getYear();
            displayMonth = selectedWorkout.getDate().getMonthValue();
        } else {
            displayYear = now.getYear();
            displayMonth = now.getMonthValue();
        }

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
    public String getWorkoutDetails(@PathVariable Long id, Principal principal, Model model,
            jakarta.servlet.http.HttpSession session) {
        User user = userService.findByUsername(principal.getName());
        WorkoutDetailDto details = calendarService.getWorkoutDetails(user, id);
        model.addAttribute("workout", details);
        session.setAttribute("lastWorkoutId", id);
        return "fragments/workout-details :: detailsModal";
    }

    @GetMapping("/workout/{id}/json")
    @ResponseBody
    public ResponseEntity<WorkoutDetailDto> getWorkoutDetailsJson(@PathVariable Long id, Principal principal,
            jakarta.servlet.http.HttpSession session) {
        User user = userService.findByUsername(principal.getName());
        WorkoutDetailDto details = calendarService.getWorkoutDetails(user, id);
        session.setAttribute("lastWorkoutId", id);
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
