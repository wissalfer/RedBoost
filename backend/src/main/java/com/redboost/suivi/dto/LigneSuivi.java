package com.redboost.suivi.dto;

import java.math.BigDecimal;
import java.util.List;

/** {@code variation} et {@code evolutionPourcent} valent {@code null} quand ils ne sont pas calculables. */
public record LigneSuivi(
        String nom,
        BigDecimal depart,
        BigDecimal miParcours,
        BigDecimal fin,
        BigDecimal variation,
        BigDecimal evolutionPourcent,
        List<Signalement> signalements) {

    /** Vrai si le départ et la fin sont connus : la ligne peut alors compter dans le groupe. */
    public boolean comparable() {
        return variation != null;
    }

    public boolean atypique() {
        return signalements.stream().anyMatch(s -> s.type() == TypeSignalement.VALEUR_ATYPIQUE);
    }
}
