package com.redboost.suivi.repository;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Repository;

import com.redboost.suivi.model.Entrepreneur;

/** Données de l'énoncé, en mémoire. À remplacer par un accès base de données si la saisie devient nécessaire. */
@Repository
public class EntrepreneurRepository {

    private static final List<Entrepreneur> DONNEES = List.of(
            entrepreneur("E1", 1200, 1800, 2600),
            entrepreneur("E2", 800, 800, null),
            entrepreneur("E3", 0, 500, 1500),
            entrepreneur("E4", 3000, null, 3600),
            entrepreneur("E5", 500, 450, 400),
            entrepreneur("E6", 1000, 1500, 15000));

    public List<Entrepreneur> findAll() {
        return DONNEES;
    }

    private static Entrepreneur entrepreneur(String nom, Integer depart, Integer miParcours, Integer fin) {
        return new Entrepreneur(nom, montant(depart), montant(miParcours), montant(fin));
    }

    private static BigDecimal montant(Integer valeur) {
        return valeur == null ? null : BigDecimal.valueOf(valeur);
    }
}
