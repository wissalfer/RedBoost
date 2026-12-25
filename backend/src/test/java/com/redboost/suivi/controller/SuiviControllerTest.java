package com.redboost.suivi.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

import com.redboost.suivi.repository.EntrepreneurRepository;
import com.redboost.suivi.service.DetecteurAnomalies;
import com.redboost.suivi.service.SuiviService;

@WebMvcTest(SuiviController.class)
@Import({ EntrepreneurRepository.class, DetecteurAnomalies.class, SuiviService.class })
class SuiviControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void exposeLeSuiviEnJson() throws Exception {
        mockMvc.perform(get("/api/suivi"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.entrepreneurs.length()").value(6))
                .andExpect(jsonPath("$.entrepreneurs[1].fin").isEmpty())
                .andExpect(jsonPath("$.entrepreneurs[2].variation").value(1500))
                .andExpect(jsonPath("$.entrepreneurs[5].signalements[0].type").value("VALEUR_ATYPIQUE"))
                .andExpect(jsonPath("$.groupe.comparables.evolutionPourcent").value(305.26))
                .andExpect(jsonPath("$.groupe.exclus[0]").value("E2"));
    }
}
