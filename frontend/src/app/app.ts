import { httpResource } from '@angular/common/http';
import { Component } from '@angular/core';
import { evolution, montant } from './format';
import { Suivi } from './suivi';

@Component({
  selector: 'app-root',
  templateUrl: './app.html',
  styleUrl: './app.css',
})
export class App {
  protected readonly suivi = httpResource<Suivi>(() => '/api/suivi');
  protected readonly montant = montant;
  protected readonly evolution = evolution;
}
