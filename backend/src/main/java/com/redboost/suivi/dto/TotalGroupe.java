package com.redboost.suivi.dto;

import java.math.BigDecimal;
import java.util.List;

public record TotalGroupe(
        List<String> entrepreneurs,
        BigDecimal depart,
        BigDecimal fin,
        BigDecimal evolutionPourcent) {
}
