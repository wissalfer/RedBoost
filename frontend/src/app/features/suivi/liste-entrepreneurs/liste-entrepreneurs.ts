import { Component, input } from '@angular/core';
import { LigneSuivi } from '../../../core/models/suivi.model';
import { evolution, montant } from '../../../shared/format';

@Component({
  selector: 'app-liste-entrepreneurs',
  templateUrl: './liste-entrepreneurs.html',
  styleUrl: './liste-entrepreneurs.css',
})
export class ListeEntrepreneursComponent {
  readonly entrepreneurs = input.required<LigneSuivi[]>();

  protected readonly montant = montant;
  protected readonly evolution = evolution;
}
