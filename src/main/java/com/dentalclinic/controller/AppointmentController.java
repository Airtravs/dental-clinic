package com.dentalclinic.controller;

import com.dentalclinic.model.*;
import com.dentalclinic.service.*;
import java.util.*;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.ui.Model;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import static com.dentalclinic.controller.WebSupport.*;

/** Раздельные выборки приёмов по роли и создание/перенос регистратурой. */
@Controller
public class AppointmentController {
    private final AppointmentService appointments;
    private final ScheduleService schedules;
    private final UserService users;
    private final DoctorService doctors;

    public AppointmentController(
            AppointmentService a, ScheduleService s, UserService u, DoctorService d) {
        appointments = a;
        schedules = s;
        users = u;
        doctors = d;
    }

    @GetMapping("/appointments")
    public String list(
            @RequestParam(defaultValue = "") String patient,
            @RequestParam(defaultValue = "") String doctorId,
            @RequestParam(defaultValue = "") String date,
            @RequestParam(defaultValue = "") String status,
            @RequestParam(defaultValue = "date") String sort,
            @RequestParam(defaultValue = "asc") String dir,
            Model m) {
        var list =
                appointments.all().stream()
                        .filter(
                                a ->
                                        contains(a.getPatient().getFullName(), patient)
                                                && match(
                                                        a.getSchedule().getDoctor().getId(),
                                                        doctorId)
                                                && match(a.getSchedule().getDate(), date)
                                                && match(a.getStatus(), status))
                        .toList();
        Comparator<Appointment> c =
                switch (sort) {
                    case "patient" -> Comparator.comparing(a -> a.getPatient().getFullName());
                    case "status" -> Comparator.comparing(a -> a.getStatus().name());
                    default -> Comparator.comparing(a -> ClinicRules.start(a.getSchedule()));
                };
        m.addAttribute("items", sort(list, c, dir));
        m.addAttribute("doctors", doctors.all());
        m.addAttribute("now", java.time.LocalDateTime.now());
        return "patient/appointments";
    }

    @PostMapping("/patient/book")
    public String book(@RequestParam Long scheduleId, RedirectAttributes f) {
        appointments.book(null, scheduleId);
        return ok(f, "/appointments");
    }

    @GetMapping("/reception/appointments/new")
    public String add(Model m) {
        m.addAttribute(
                "patients", users.all().stream().filter(u -> u.getRole() == Role.PATIENT).toList());
        m.addAttribute("slots", schedules.free());
        return "reception/appointment-form";
    }

    @GetMapping("/reception/appointments/{id}/edit")
    public String edit(@PathVariable Long id, Model m) {
        m.addAttribute("appointment", appointments.own(id));
        m.addAttribute("slots", schedules.free());
        return "reception/appointment-form";
    }

    @PostMapping("/reception/appointments/save")
    public String save(
            @RequestParam(required = false) Long id,
            @RequestParam(required = false) Long patientId,
            @RequestParam Long scheduleId,
            RedirectAttributes f) {
        if (id == null) appointments.book(patientId, scheduleId);
        else appointments.move(id, scheduleId);
        return ok(f, "/appointments");
    }

    @PostMapping("/reception/appointments/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes f) {
        appointments.delete(id);
        return ok(f, "/appointments");
    }
}
