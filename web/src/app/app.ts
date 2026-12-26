import { Component } from '@angular/core';
import { keycloak } from './api';

@Component({
  selector: 'app-root',
  template: `
    <header>
      <h1>E-Bank</h1>
      <span>{{ user }} <button (click)="logout()">Déconnexion</button></span>
    </header>
    @if (client) { <p>Espace client</p> }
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
