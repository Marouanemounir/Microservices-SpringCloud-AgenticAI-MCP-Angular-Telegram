import { Component } from '@angular/core';
import { keycloak } from './api';
import { Client } from './client';

@Component({
  selector: 'app-root',
  imports: [Client],
  template: `
    <header>
      <h1>E-Bank</h1>
      <span>{{ user }} <button (click)="logout()">Déconnexion</button></span>
    </header>
    @if (client) { <app-client /> }
    @if (conseiller) { <p>Espace conseiller</p> }
  `,
})
export class App {
  user = keycloak.tokenParsed?.['preferred_username'];
  client = keycloak.hasRealmRole('CLIENT');
  conseiller = keycloak.hasRealmRole('CONSEILLER');
  logout() {
    keycloak.logout({ redirectUri: location.origin });
  }
}
