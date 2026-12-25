package com.redboost.suivi;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class SuiviController {

    private final EntrepreneurRepository repository;
    private final SuiviService service;

    public SuiviController(EntrepreneurRepository repository, SuiviService service) {
        this.repository = repository;
        this.service = service;
    }

    @GetMapping("/api/suivi")
    public Suivi suivi() {
        return service.calculer(repository.findAll());
    }
}
