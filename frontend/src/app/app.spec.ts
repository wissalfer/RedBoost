import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { App } from './app';
import { evolution, montant } from './format';
import { Suivi } from './suivi';

const SUIVI: Suivi = {
  entrepreneurs: [
    {
      nom: 'E2',
      depart: 800,
      miParcours: 800,
      fin: null,
      variation: null,
      evolutionPourcent: null,
      signalements: [{ type: 'DONNEE_MANQUANTE', message: 'Mesure de fin manquante.' }],
    },
    {
      nom: 'E3',
      depart: 0,
      miParcours: 500,
      fin: 1500,
      variation: 1500,
      evolutionPourcent: null,
      signalements: [],
    },
  ],
  groupe: {
    comparables: { entrepreneurs: ['E3'], depart: 0, fin: 1500, evolutionPourcent: null },
    horsAtypiques: null,
    exclus: ['E2'],
    atypiques: [],
  },
};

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

describe('App', () => {
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [App],
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    http = TestBed.inject(HttpTestingController);
  });

  function demarrer() {
    const fixture = TestBed.createComponent(App);
    TestBed.tick();
    return { fixture, requete: http.expectOne('/api/suivi') };
  }

  it('affiche les entrepreneurs, les mesures manquantes et les exclus', async () => {
    const { fixture, requete } = demarrer();
    requete.flush(SUIVI);
    await fixture.whenStable();

    const page: HTMLElement = fixture.nativeElement;
    const lignes = [...page.querySelectorAll('tbody tr')].map((l) => normaliser(l.textContent));
    expect(lignes).toHaveLength(2);
    expect(lignes[0]).toContain('Manquant');
    expect(lignes[0]).toContain('Non calculable');
    expect(lignes[1]).toContain('+1 500 TND');
    expect(normaliser(page.querySelector('.exclus')!.textContent)).toContain('E2');
  });

  it("propose de réessayer quand l'API ne répond pas", async () => {
    const { fixture, requete } = demarrer();
    requete.flush('', { status: 500, statusText: 'Erreur' });
    await fixture.whenStable();

    const page: HTMLElement = fixture.nativeElement;
    expect(page.querySelector('[role=alert]')).not.toBeNull();

    page.querySelector('button')!.click();
    TestBed.tick();
    http.expectOne('/api/suivi').flush(SUIVI);
    await fixture.whenStable();
    expect(page.querySelectorAll('tbody tr')).toHaveLength(2);
  });
});
