import { Component, input } from '@angular/core';
import { SyntheseGroupe } from '../../../core/models/suivi.model';
import { evolution, montant } from '../../../shared/format';

@Component({
  selector: 'app-synthese-groupe',
  templateUrl: './synthese-groupe.html',
  styleUrl: './synthese-groupe.css',
})
export class SyntheseGroupeComponent {
  readonly groupe = input.required<SyntheseGroupe>();

  protected readonly montant = montant;
  protected readonly evolution = evolution;
}
