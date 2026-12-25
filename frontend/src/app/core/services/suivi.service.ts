import { httpResource } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Suivi } from '../models/suivi.model';

/** Accès à l'API de suivi : données, chargement, erreur et rechargement. */
@Injectable({ providedIn: 'root' })
export class SuiviService {
  readonly suivi = httpResource<Suivi>(() => '/api/suivi');
}
