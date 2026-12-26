import { bootstrapApplication } from '@angular/platform-browser';
import { App } from './app/app';
import { keycloak } from './app/api';

keycloak
  .init({ onLoad: 'login-required', pkceMethod: 'S256', checkLoginIframe: false })
  .then(() => bootstrapApplication(App))
  .catch((err) => console.error(err));
