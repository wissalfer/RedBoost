package com.redboost.suivi.model;

import java.math.BigDecimal;

/** Mesures de chiffre d'affaires en TND. {@code null} = mesure non renseignée, à ne pas confondre avec 0. */
public record Entrepreneur(String nom, BigDecimal depart, BigDecimal miParcours, BigDecimal fin) {
}
