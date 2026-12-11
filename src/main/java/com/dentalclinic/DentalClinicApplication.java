package com.dentalclinic;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/** Точка запуска серверного MVC-приложения клиники. */
@SpringBootApplication
public class DentalClinicApplication {
    public static void main(String[] args) {
        SpringApplication.run(DentalClinicApplication.class, args);
    }
}
