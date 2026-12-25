package com.redboost.suivi.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import com.redboost.suivi.dto.Suivi;
import com.redboost.suivi.repository.EntrepreneurRepository;
import com.redboost.suivi.service.SuiviService;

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
