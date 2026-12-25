package com.redboost.suivi.dto;

/** Donnée manquante ou atypique à porter à la connaissance de l'utilisateur. */
public record Signalement(TypeSignalement type, String message) {
}
