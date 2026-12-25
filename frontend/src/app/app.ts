import { Component, inject } from '@angular/core';
import { SuiviService } from './core/services/suivi.service';
import { ListeEntrepreneursComponent } from './features/suivi/liste-entrepreneurs/liste-entrepreneurs';
import { SyntheseGroupeComponent } from './features/suivi/synthese-groupe/synthese-groupe';

@Component({
  selector: 'app-root',
  imports: [SyntheseGroupeComponent, ListeEntrepreneursComponent],
  templateUrl: './app.html',
  styleUrl: './app.css',
})
export class App {
  protected readonly suivi = inject(SuiviService).suivi;
}
