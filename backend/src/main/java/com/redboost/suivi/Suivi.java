package com.redboost.suivi;

import java.math.BigDecimal;
import java.util.List;

/** Réponse de l'API : une ligne par entrepreneur et la synthèse du groupe. */
public record Suivi(List<Ligne> entrepreneurs, Groupe groupe) {

    /** {@code variation} et {@code evolutionPourcent} valent {@code null} quand ils ne sont pas calculables. */
    public record Ligne(
            String nom,
            BigDecimal depart,
            BigDecimal miParcours,
            BigDecimal fin,
            BigDecimal variation,
            BigDecimal evolutionPourcent,
            List<Signalement> signalements) {
    }

    public record Signalement(Type type, String message) {

        public enum Type { DONNEE_MANQUANTE, DEPART_NUL, VALEUR_ATYPIQUE }
    }

    /**
     * @param comparables   total des entrepreneurs ayant un départ et une fin
     * @param horsAtypiques même calcul sans les valeurs atypiques ; {@code null} s'il n'y en a aucune
     * @param exclus        entrepreneurs non comptés, faute de départ ou de fin
     */
    public record Groupe(Total comparables, Total horsAtypiques, List<String> exclus, List<String> atypiques) {
    }

    public record Total(
            List<String> entrepreneurs,
            BigDecimal depart,
            BigDecimal fin,
            BigDecimal evolutionPourcent) {
    }
}
