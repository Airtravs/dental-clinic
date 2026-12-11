package com.dentalclinic.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/** Сведения об авторе без вымышленных личных контактов и дат. */
@Controller
public class AboutController {
    @GetMapping("/about")
    public String about() {
        return "about";
    }
}
