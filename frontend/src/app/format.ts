const montants = new Intl.NumberFormat('fr-FR', { maximumFractionDigits: 0 });
const variations = new Intl.NumberFormat('fr-FR', {
  maximumFractionDigits: 0,
  signDisplay: 'exceptZero',
});
const pourcentages = new Intl.NumberFormat('fr-FR', {
  minimumFractionDigits: 1,
  maximumFractionDigits: 1,
  signDisplay: 'exceptZero',
});

const INSECABLE = '\u00a0';

/** Le séparateur de milliers français (espace fine) est peu lisible à l'écran : on l'élargit. */
const formater = (format: Intl.NumberFormat, valeur: number) =>
  format.format(valeur).replaceAll('\u202f', INSECABLE);

export function montant(valeur: number | null): string {
  return valeur === null ? '–' : formater(montants, valeur);
}

/** Pourcentage si disponible, sinon variation en TND (départ à 0), sinon « Non calculable ». */
export function evolution(pourcent: number | null, variation: number | null = null): string {
  if (pourcent !== null) {
    return `${formater(pourcentages, pourcent)}${INSECABLE}%`;
  }
  return variation === null ? 'Non calculable' : `${formater(variations, variation)}${INSECABLE}TND`;
}
