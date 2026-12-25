package com.redboost.suivi.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.redboost.suivi.dto.LigneSuivi;
import com.redboost.suivi.dto.Signalement;
import com.redboost.suivi.dto.Suivi;
import com.redboost.suivi.dto.TotalGroupe;
import com.redboost.suivi.dto.TypeSignalement;
import com.redboost.suivi.model.Entrepreneur;
import com.redboost.suivi.repository.EntrepreneurRepository;

class SuiviServiceTest {

    private final SuiviService service = new SuiviService(new DetecteurAnomalies());
    private final Suivi suivi = service.calculer(new EntrepreneurRepository().findAll());

    @Test
    void calculeLEvolutionDeChaqueEntrepreneur() {
        assertEquals(new BigDecimal("116.67"), ligne("E1").evolutionPourcent());
        assertEquals(new BigDecimal("20.00"), ligne("E4").evolutionPourcent());
        assertEquals(new BigDecimal("-20.00"), ligne("E5").evolutionPourcent());
        assertEquals(new BigDecimal("1400.00"), ligne("E6").evolutionPourcent());
    }

    @Test
    void neCalculeRienSansMesureDeFin() {
        assertNull(ligne("E2").evolutionPourcent());
        assertNull(ligne("E2").variation());
        assertEquals(List.of(TypeSignalement.DONNEE_MANQUANTE), types("E2"));
    }

    @Test
    void donneLaVariationEnMontantQuandLeDepartEstNul() {
        assertNull(ligne("E3").evolutionPourcent());
        assertEquals(new BigDecimal("1500"), ligne("E3").variation());
        assertEquals(List.of(TypeSignalement.DEPART_NUL), types("E3"));
    }

    @Test
    void signaleLeMiParcoursManquantSansBloquerLeCalcul() {
        assertEquals(List.of(TypeSignalement.DONNEE_MANQUANTE), types("E4"));
    }

    @Test
    void signaleSeulementE6CommeAtypique() {
        assertEquals(List.of(TypeSignalement.VALEUR_ATYPIQUE), types("E6"));
        assertTrue(ligne("E6").signalements().get(0).message().contains("multiplié par 10 "));
        assertEquals(List.of("E6"), suivi.groupe().atypiques());
        assertEquals(List.of(), types("E1"));
        assertEquals(List.of(), types("E5"));
    }

    @Test
    void calculeLeGroupeSurLesEntrepreneursComparables() {
        TotalGroupe total = suivi.groupe().comparables();
        assertEquals(List.of("E1", "E3", "E4", "E5", "E6"), total.entrepreneurs());
        assertEquals(new BigDecimal("5700"), total.depart());
        assertEquals(new BigDecimal("23100"), total.fin());
        assertEquals(new BigDecimal("305.26"), total.evolutionPourcent());
        assertEquals(List.of("E2"), suivi.groupe().exclus());
    }

    @Test
    void calculeLeGroupeSansLaValeurAtypique() {
        TotalGroupe total = suivi.groupe().horsAtypiques();
        assertEquals(List.of("E1", "E3", "E4", "E5"), total.entrepreneurs());
        assertEquals(new BigDecimal("4700"), total.depart());
        assertEquals(new BigDecimal("8100"), total.fin());
        assertEquals(new BigDecimal("72.34"), total.evolutionPourcent());
    }

    @Test
    void appliqueLeSeuilAtypiqueALaHausseEtALaBaisse() {
        assertEquals(List.of(), signalements(100, 499, 499));
        assertEquals(1, signalements(100, 500, 500).size());
        assertEquals(1, signalements(500, 100, 100).size());
        assertTrue(signalements(500, 100, 100).get(0).message().contains("divisé par 5 "));
    }

    @Test
    void accepteUneListeVide() {
        Suivi vide = service.calculer(List.of());
        assertNull(vide.groupe().comparables().evolutionPourcent());
        assertNull(vide.groupe().horsAtypiques());
    }

    private LigneSuivi ligne(String nom) {
        return suivi.entrepreneurs().stream().filter(l -> l.nom().equals(nom)).findFirst().orElseThrow();
    }

    private List<TypeSignalement> types(String nom) {
        return ligne(nom).signalements().stream().map(Signalement::type).toList();
    }

    private List<Signalement> signalements(int depart, int miParcours, int fin) {
        Entrepreneur e = new Entrepreneur("X",
                BigDecimal.valueOf(depart), BigDecimal.valueOf(miParcours), BigDecimal.valueOf(fin));
        return service.calculer(List.of(e)).entrepreneurs().get(0).signalements();
    }
}
