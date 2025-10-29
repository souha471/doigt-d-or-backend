package com.example.doigtdor.configuration;


import com.example.doigtdor.service.AdminService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private AdminService adminService;

    @Override
    public void run(String... args) throws Exception {
        // Créer l'admin par défaut au démarrage de l'application
        adminService.initDefaultAdmin();
    }
}