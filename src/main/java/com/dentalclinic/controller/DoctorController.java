package com.dentalclinic.controller;

import com.dentalclinic.model.*;
import com.dentalclinic.service.*;
import java.util.*;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.ui.Model;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import static com.dentalclinic.controller.WebSupport.*;

/** Общий справочник и административное управление стоматологами. */
@Controller
public class DoctorController {
    private final DoctorService doctors;
    private final UserService users;

    public DoctorController(DoctorService d, UserService u) {
        doctors = d;
        users = u;
    }

    @GetMapping({"/doctors", "/admin/doctors"})
    public String list(
            @RequestParam(defaultValue = "") String q,
            @RequestParam(defaultValue = "") String specialization,
            @RequestParam(defaultValue = "name") String sort,
            @RequestParam(defaultValue = "asc") String dir,
            Model m) {
        var list =
                doctors.all().stream()
                        .filter(
                                d ->
                                        contains(d.getUser().getFullName(), q)
                                                && contains(d.getSpecialization(), specialization))
                        .toList();
        m.addAttribute(
                "items",
                sort(
                        list,
                        "specialization".equals(sort)
                                ? Comparator.comparing(Doctor::getSpecialization)
                                : Comparator.comparing(d -> d.getUser().getFullName()),
                        dir));
        return "doctor/list";
    }

    @GetMapping("/admin/doctors/new")
    public String add(Model m) {
        m.addAttribute("doctor", new Doctor());
        m.addAttribute("users", users.all());
        return "admin/doctor-form";
    }

    @GetMapping("/admin/doctors/{id}/edit")
    public String edit(@PathVariable Long id, Model m) {
        m.addAttribute(
                "doctor",
                ClinicRules.found(
                        doctors.all().stream().filter(d -> d.getId().equals(id)).findFirst()));
        return "admin/doctor-form";
    }

    @PostMapping("/admin/doctors/save")
    public String save(
            @RequestParam(required = false) Long id,
            @RequestParam(required = false) Long userId,
            @RequestParam String specialization,
            RedirectAttributes f) {
        doctors.save(id, userId, specialization);
        return ok(f, "/admin/doctors");
    }

    @PostMapping("/admin/doctors/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes f) {
        doctors.delete(id);
        return ok(f, "/admin/doctors");
    }
}
