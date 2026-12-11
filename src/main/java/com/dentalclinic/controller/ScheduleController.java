package com.dentalclinic.controller;

import com.dentalclinic.model.*;
import com.dentalclinic.service.*;
import java.time.*;
import java.util.*;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.ui.Model;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import static com.dentalclinic.controller.WebSupport.*;

/** Фильтруемое расписание и формы управления интервалами. */
@Controller
public class ScheduleController {
    private final ScheduleService schedules;
    private final DoctorService doctors;
    private final UserService users;
    private final AppointmentService appointments;

    public ScheduleController(
            ScheduleService s, DoctorService d, UserService u, AppointmentService a) {
        schedules = s;
        doctors = d;
        users = u;
        appointments = a;
    }

    @GetMapping("/schedule")
    public String list(
            @RequestParam(defaultValue = "") String doctorId,
            @RequestParam(defaultValue = "") String date,
            @RequestParam(defaultValue = "false") boolean free,
            @RequestParam(defaultValue = "date") String sort,
            @RequestParam(defaultValue = "asc") String dir,
            Model m) {
        boolean onlyFree = free && users.me().getRole() != Role.DOCTOR;
        var list =
                (onlyFree ? schedules.free() : schedules.all())
                        .stream()
                                .filter(
                                        s ->
                                                match(s.getDoctor().getId(), doctorId)
                                                        && match(s.getDate(), date))
                                .toList();
        m.addAttribute(
                "items",
                sort(
                        list,
                        "time".equals(sort)
                                ? Comparator.comparing(Schedule::getStartTime)
                                        .thenComparing(Schedule::getDate)
                                : Comparator.comparing(Schedule::getDate)
                                        .thenComparing(Schedule::getStartTime),
                        dir));
        m.addAttribute("doctors", doctors.all());
        m.addAttribute("busy", schedules.occupiedIds());
        m.addAttribute("now", LocalDateTime.now());
        return "reception/schedule";
    }

    @GetMapping("/reception/schedule/new")
    public String add(Model m) {
        m.addAttribute("slot", new Schedule());
        m.addAttribute("doctors", doctors.all());
        return "reception/slot-form";
    }

    @GetMapping("/reception/schedule/{id}/edit")
    public String edit(@PathVariable Long id, Model m) {
        m.addAttribute(
                "slot",
                ClinicRules.found(
                        schedules.all().stream().filter(s -> s.getId().equals(id)).findFirst()));
        m.addAttribute("doctors", doctors.all());
        return "reception/slot-form";
    }

    @PostMapping("/reception/schedule/save")
    public String save(
            @RequestParam(required = false) Long id,
            @RequestParam Long doctorId,
            @RequestParam LocalDate date,
            @RequestParam LocalTime startTime,
            @RequestParam LocalTime endTime,
            RedirectAttributes f) {
        schedules.save(id, doctorId, date, startTime, endTime);
        return ok(f, "/schedule");
    }

    @PostMapping("/reception/schedule/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes f) {
        schedules.delete(id);
        return ok(f, "/schedule");
    }
}
