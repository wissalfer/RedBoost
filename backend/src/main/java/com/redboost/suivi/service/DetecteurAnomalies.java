package com.redboost.suivi.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Component;

import com.redboost.suivi.dto.Signalement;
import com.redboost.suivi.dto.TypeSignalement;
import com.redboost.suivi.model.Entrepreneur;

/** Repère les mesures manquantes, les départs nuls et les sauts inhabituels. */
@Component
public class DetecteurAnomalies {

    /** Un CA multiplié ou divisé par 5 (ou plus) entre deux mesures connues qui se suivent est à vérifier. */
    private static final BigDecimal SEUIL_ATYPIQUE = BigDecimal.valueOf(5);

    public List<Signalement> detecter(Entrepreneur e) {
        List<Signalement> resultat = new ArrayList<>();
        if (e.depart() == null) {
            resultat.add(new Signalement(TypeSignalement.DONNEE_MANQUANTE,
                    "Mesure de départ manquante : évolution non calculable, non compté dans le groupe."));
        } else if (e.depart().signum() == 0) {
            resultat.add(new Signalement(TypeSignalement.DEPART_NUL,
                    "Départ à 0 TND : un pourcentage n'a pas de sens, la variation est donnée en montant."));
        }
        if (e.miParcours() == null) {
            resultat.add(new Signalement(TypeSignalement.DONNEE_MANQUANTE,
                    "Mesure de mi-parcours manquante, sans effet sur l'évolution départ-fin."));
        }
        if (e.fin() == null) {
            resultat.add(new Signalement(TypeSignalement.DONNEE_MANQUANTE,
                    "Mesure de fin manquante : évolution non calculable, non compté dans le groupe."));
        }
        if (e.miParcours() == null) {
            signalerSaut(resultat, e.depart(), e.fin(), "le départ et la fin");
        } else {
            signalerSaut(resultat, e.depart(), e.miParcours(), "le départ et le mi-parcours");
            signalerSaut(resultat, e.miParcours(), e.fin(), "le mi-parcours et la fin");
        }
        return List.copyOf(resultat);
    }

    private static void signalerSaut(List<Signalement> resultat, BigDecimal avant, BigDecimal apres, String periode) {
        // Aucun rapport n'est calculable avec une mesure absente ou nulle.
        if (avant == null || apres == null || avant.signum() == 0 || apres.signum() == 0) {
            return;
        }
        BigDecimal petit = avant.min(apres);
        BigDecimal grand = avant.max(apres);
        if (grand.compareTo(petit.multiply(SEUIL_ATYPIQUE)) < 0) {
            return;
        }
        String facteur = grand.divide(petit, 1, RoundingMode.HALF_UP)
                .stripTrailingZeros().toPlainString().replace('.', ',');
        String sens = apres.compareTo(avant) > 0 ? "multiplié" : "divisé";
        resultat.add(new Signalement(TypeSignalement.VALEUR_ATYPIQUE,
                "CA " + sens + " par " + facteur + " entre " + periode + " : erreur de saisie possible, à confirmer."));
    }
}
