package com.dentalclinic.controller;

import com.dentalclinic.model.*;
import com.dentalclinic.service.*;
import java.util.*;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.ui.Model;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import static com.dentalclinic.controller.WebSupport.*;

/** Медицинская история и завершение собственного приёма врачом. */
@Controller
public class MedicalRecordController {
    private final MedicalRecordService records;
    private final AppointmentService appointments;
    private final DoctorService doctors;
    private final UserService users;

    public MedicalRecordController(
            MedicalRecordService r, AppointmentService a, DoctorService d, UserService u) {
        records = r;
        appointments = a;
        doctors = d;
        users = u;
    }

    @GetMapping("/doctor/patients")
    public String patients(Model m) {
        m.addAttribute(
                "items",
                appointments.all().stream()
                        .map(Appointment::getPatient)
                        .collect(
                                java.util.stream.Collectors.toMap(
                                        User::getId, u -> u, (a, b) -> a, LinkedHashMap::new))
                        .values()
                        .stream()
                        .toList());
        return "doctor/patients";
    }

    @GetMapping("/history")
    public String history(
            @RequestParam(required = false) Long patientId,
            @RequestParam(defaultValue = "") String doctorId,
            @RequestParam(defaultValue = "") String date,
            @RequestParam(defaultValue = "date") String sort,
            @RequestParam(defaultValue = "desc") String dir,
            Model m) {
        if (users.me().getRole() == Role.DOCTOR && patientId == null)
            return "redirect:/doctor/patients";
        var list =
                records.history(patientId).stream()
                        .filter(
                                r ->
                                        match(
                                                        r.getAppointment()
                                                                .getSchedule()
                                                                .getDoctor()
                                                                .getId(),
                                                        doctorId)
                                                && match(
                                                        r.getAppointment().getSchedule().getDate(),
                                                        date))
                        .toList();
        Comparator<MedicalRecord> c =
                "doctor".equals(sort)
                        ? Comparator.comparing(
                                r ->
                                        r.getAppointment()
                                                .getSchedule()
                                                .getDoctor()
                                                .getUser()
                                                .getFullName())
                        : Comparator.comparing(
                                r -> ClinicRules.start(r.getAppointment().getSchedule()));
        m.addAttribute("items", sort(list, c, dir));
        m.addAttribute("selectedPatientId", users.me().getRole() == Role.DOCTOR ? patientId : null);
        m.addAttribute("doctors", doctors.all());
        return "patient/history";
    }

    @GetMapping("/doctor/appointments/{id}/complete")
    public String form(@PathVariable Long id, Model m) {
        m.addAttribute("appointment", records.completable(id));
        return "doctor/record-form";
    }

    @PostMapping("/doctor/appointments/{id}/complete")
    public String complete(
            @PathVariable Long id,
            @RequestParam String diagnosis,
            @RequestParam String treatment,
            @RequestParam String recommendations,
            RedirectAttributes f) {
        records.complete(id, diagnosis, treatment, recommendations);
        return ok(f, "/appointments");
    }
}
