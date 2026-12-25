package com.redboost.suivi;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

import org.springframework.stereotype.Service;

import com.redboost.suivi.Suivi.Groupe;
import com.redboost.suivi.Suivi.Ligne;
import com.redboost.suivi.Suivi.Signalement;
import com.redboost.suivi.Suivi.Signalement.Type;
import com.redboost.suivi.Suivi.Total;

@Service
public class SuiviService {

    /** Un CA multiplié ou divisé par 5 (ou plus) entre deux mesures connues qui se suivent est à vérifier. */
    static final BigDecimal SEUIL_ATYPIQUE = BigDecimal.valueOf(5);

    private static final BigDecimal CENT = BigDecimal.valueOf(100);

    public Suivi calculer(List<Entrepreneur> entrepreneurs) {
        List<Ligne> lignes = entrepreneurs.stream().map(this::ligne).toList();
        return new Suivi(lignes, groupe(lignes));
    }

    /** (fin - départ) / départ × 100, ou {@code null} si une mesure manque ou si le départ vaut 0. */
    static BigDecimal evolutionPourcent(BigDecimal depart, BigDecimal fin) {
        if (depart == null || fin == null || depart.signum() == 0) {
            return null;
        }
        return fin.subtract(depart).multiply(CENT).divide(depart, 2, RoundingMode.HALF_UP);
    }

    private Ligne ligne(Entrepreneur e) {
        BigDecimal variation = e.depart() == null || e.fin() == null ? null : e.fin().subtract(e.depart());
        return new Ligne(e.nom(), e.depart(), e.miParcours(), e.fin(),
                variation, evolutionPourcent(e.depart(), e.fin()), signalements(e));
    }

    private Groupe groupe(List<Ligne> lignes) {
        List<Ligne> comparables = lignes.stream().filter(l -> l.variation() != null).toList();
        List<Ligne> normales = comparables.stream().filter(l -> !estAtypique(l)).toList();
        return new Groupe(
                total(comparables),
                normales.size() == comparables.size() ? null : total(normales),
                noms(lignes.stream().filter(l -> l.variation() == null).toList()),
                noms(comparables.stream().filter(SuiviService::estAtypique).toList()));
    }

    private static Total total(List<Ligne> lignes) {
        BigDecimal depart = somme(lignes, Ligne::depart);
        BigDecimal fin = somme(lignes, Ligne::fin);
        return new Total(noms(lignes), depart, fin, evolutionPourcent(depart, fin));
    }

    private static BigDecimal somme(List<Ligne> lignes, Function<Ligne, BigDecimal> mesure) {
        return lignes.stream().map(mesure).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private static List<String> noms(List<Ligne> lignes) {
        return lignes.stream().map(Ligne::nom).toList();
    }

    private static boolean estAtypique(Ligne ligne) {
        return ligne.signalements().stream().anyMatch(s -> s.type() == Type.VALEUR_ATYPIQUE);
    }

    private static List<Signalement> signalements(Entrepreneur e) {
        List<Signalement> resultat = new ArrayList<>();
        if (e.depart() == null) {
            resultat.add(new Signalement(Type.DONNEE_MANQUANTE,
                    "Mesure de départ manquante : évolution non calculable, non compté dans le groupe."));
        } else if (e.depart().signum() == 0) {
            resultat.add(new Signalement(Type.DEPART_NUL,
                    "Départ à 0 TND : un pourcentage n'a pas de sens, la variation est donnée en montant."));
        }
        if (e.miParcours() == null) {
            resultat.add(new Signalement(Type.DONNEE_MANQUANTE,
                    "Mesure de mi-parcours manquante, sans effet sur l'évolution départ-fin."));
        }
        if (e.fin() == null) {
            resultat.add(new Signalement(Type.DONNEE_MANQUANTE,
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
        resultat.add(new Signalement(Type.VALEUR_ATYPIQUE,
                "CA " + sens + " par " + facteur + " entre " + periode + " : erreur de saisie possible, à confirmer."));
    }
}
