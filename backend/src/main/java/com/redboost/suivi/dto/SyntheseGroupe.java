package com.redboost.suivi.dto;

import java.util.List;

/**
 * @param comparables   total des entrepreneurs ayant un départ et une fin
 * @param horsAtypiques même calcul sans les valeurs atypiques ; {@code null} s'il n'y en a aucune
 * @param exclus        entrepreneurs non comptés, faute de départ ou de fin
 * @param atypiques     entrepreneurs dont une valeur est à confirmer
 */
public record SyntheseGroupe(
        TotalGroupe comparables,
        TotalGroupe horsAtypiques,
        List<String> exclus,
        List<String> atypiques) {
}
