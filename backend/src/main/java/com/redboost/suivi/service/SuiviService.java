package com.redboost.suivi.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.function.Function;

import org.springframework.stereotype.Service;

import com.redboost.suivi.dto.LigneSuivi;
import com.redboost.suivi.dto.Suivi;
import com.redboost.suivi.dto.SyntheseGroupe;
import com.redboost.suivi.dto.TotalGroupe;
import com.redboost.suivi.model.Entrepreneur;

/** Calcule l'évolution du chiffre d'affaires de chaque entrepreneur et du groupe. */
@Service
public class SuiviService {

    private static final BigDecimal CENT = BigDecimal.valueOf(100);

    private final DetecteurAnomalies detecteur;

    public SuiviService(DetecteurAnomalies detecteur) {
        this.detecteur = detecteur;
    }

    public Suivi calculer(List<Entrepreneur> entrepreneurs) {
        List<LigneSuivi> lignes = entrepreneurs.stream().map(this::ligne).toList();
        return new Suivi(lignes, synthese(lignes));
    }

    private LigneSuivi ligne(Entrepreneur e) {
        BigDecimal variation = e.depart() == null || e.fin() == null ? null : e.fin().subtract(e.depart());
        return new LigneSuivi(e.nom(), e.depart(), e.miParcours(), e.fin(),
                variation, evolutionPourcent(e.depart(), e.fin()), detecteur.detecter(e));
    }

    private static SyntheseGroupe synthese(List<LigneSuivi> lignes) {
        List<LigneSuivi> comparables = lignes.stream().filter(LigneSuivi::comparable).toList();
        List<LigneSuivi> normales = comparables.stream().filter(l -> !l.atypique()).toList();
        return new SyntheseGroupe(
                total(comparables),
                normales.size() == comparables.size() ? null : total(normales),
                noms(lignes.stream().filter(l -> !l.comparable()).toList()),
                noms(comparables.stream().filter(LigneSuivi::atypique).toList()));
    }

    private static TotalGroupe total(List<LigneSuivi> lignes) {
        BigDecimal depart = somme(lignes, LigneSuivi::depart);
        BigDecimal fin = somme(lignes, LigneSuivi::fin);
        return new TotalGroupe(noms(lignes), depart, fin, evolutionPourcent(depart, fin));
    }

    /** (fin - départ) / départ × 100, ou {@code null} si une mesure manque ou si le départ vaut 0. */
    private static BigDecimal evolutionPourcent(BigDecimal depart, BigDecimal fin) {
        if (depart == null || fin == null || depart.signum() == 0) {
            return null;
        }
        return fin.subtract(depart).multiply(CENT).divide(depart, 2, RoundingMode.HALF_UP);
    }

    private static BigDecimal somme(List<LigneSuivi> lignes, Function<LigneSuivi, BigDecimal> mesure) {
        return lignes.stream().map(mesure).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private static List<String> noms(List<LigneSuivi> lignes) {
        return lignes.stream().map(LigneSuivi::nom).toList();
    }
}
