package com.dentalclinic.controller;

import com.dentalclinic.service.StatisticsService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.ui.Model;

/** Показатели и гистограмма без дополнительных графических библиотек. */
@Controller
public class StatisticsController {
    private final StatisticsService stats;

    public StatisticsController(StatisticsService s) {
        stats = s;
    }

    @GetMapping("/admin/statistics")
    public String show(Model m) {
        m.addAttribute("stats", stats.data());
        var months = stats.months();
        m.addAttribute("months", months);
        m.addAttribute(
                "maximum",
                Math.max(1, months.values().stream().mapToLong(Long::longValue).max().orElse(1)));
        return "admin/statistics";
    }
}
