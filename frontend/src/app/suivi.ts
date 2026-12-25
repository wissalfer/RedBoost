/** Contrat de GET /api/suivi. Montants en TND, `null` = non renseigné ou non calculable. */
export interface Suivi {
  entrepreneurs: Ligne[];
  groupe: Groupe;
}

export interface Ligne {
  nom: string;
  depart: number | null;
  miParcours: number | null;
  fin: number | null;
  variation: number | null;
  evolutionPourcent: number | null;
  signalements: Signalement[];
}

export interface Signalement {
  type: 'DONNEE_MANQUANTE' | 'DEPART_NUL' | 'VALEUR_ATYPIQUE';
  message: string;
}

export interface Groupe {
  comparables: Total;
  horsAtypiques: Total | null;
  exclus: string[];
  atypiques: string[];
}

export interface Total {
  entrepreneurs: string[];
  depart: number;
  fin: number;
  evolutionPourcent: number | null;
}
