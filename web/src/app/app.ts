import { Component } from '@angular/core';
import { keycloak } from './api';
import { Client } from './client';
import { Conseiller } from './conseiller';

@Component({
  selector: 'app-root',
  imports: [Client, Conseiller],
  template: `
    <header>
      <h1>E-Bank</h1>
      <span>{{ user }} <button (click)="logout()">Déconnexion</button></span>
    </header>
    @if (client) { <app-client /> }
    @if (conseiller) { <app-conseiller /> }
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
