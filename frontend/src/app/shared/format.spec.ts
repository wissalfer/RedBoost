import { evolution, montant } from './format';

/** Remplace les espaces insécables du format français par des espaces simples. */
const normaliser = (texte: string | null) => (texte ?? '').replace(/\s+/g, ' ').trim();

describe('formats', () => {
  it('distingue une mesure absente de zéro', () => {
    expect(montant(null)).toBe('–');
    expect(montant(0)).toBe('0');
    expect(normaliser(montant(15000))).toBe('15 000');
  });

  it('affiche le pourcentage, sinon le montant, sinon « Non calculable »', () => {
    expect(normaliser(evolution(116.67, 1400))).toBe('+116,7 %');
    expect(normaliser(evolution(-20, -100))).toBe('-20,0 %');
    expect(normaliser(evolution(null, 1500))).toBe('+1 500 TND');
    expect(evolution(null, null)).toBe('Non calculable');
  });
});
