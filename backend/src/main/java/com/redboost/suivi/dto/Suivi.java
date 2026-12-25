package com.redboost.suivi.dto;

import java.util.List;

/** Réponse de l'API : une ligne par entrepreneur et la synthèse du groupe. */
public record Suivi(List<LigneSuivi> entrepreneurs, SyntheseGroupe groupe) {
}
