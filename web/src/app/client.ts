import { Component, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { api } from './api';
import { Demande } from './demande';

@Component({
  selector: 'app-client',
  imports: [FormsModule, DatePipe],
  template: `
    <h2>Nouvelle demande de crédit</h2>
    <form (ngSubmit)="deposer()">
      <input type="number" name="montant" [(ngModel)]="montant" placeholder="Montant (MAD)" required />
      <input type="number" name="duree" [(ngModel)]="duree" placeholder="Durée (mois)" required />
      <button>Déposer</button>
    </form>
    <p>{{ message() }}</p>
    <h2>Telegram</h2>
    <button (click)="lier()">Associer mon compte Telegram</button>
    @if (code()) { <p>Envoyez au bot : <b>/lier {{ code() }}</b> (valable 5 minutes)</p> }
    <h2>Notifications</h2>
    <ul>
      @for (n of notifications(); track n.eventId) { <li>{{ n.date | date: 'short' }} : {{ n.message }}</li> }
    </ul>
    <h2>Mes demandes</h2>
    <button (click)="charger()">Actualiser</button>
    <table>
      <tr><th>Référence</th><th>Montant</th><th>Durée</th><th>Canal</th><th>Dépôt</th><th>Statut</th><th>Motif</th></tr>
      @for (d of demandes(); track d.reference) {
        <tr><td>{{ d.reference }}</td><td>{{ d.montant }}</td><td>{{ d.duree }} mois</td><td>{{ d.canal }}</td>
          <td>{{ d.dateDepot | date: 'short' }}</td><td>{{ d.statut }}</td><td>{{ d.motif }}</td></tr>
      }
    </table>
  `,
})
export class Client {
  montant?: number;
  duree?: number;
  demandes = signal<Demande[]>([]);
  message = signal('');
  code = signal('');
  notifications = signal<{ eventId: string; message: string; date: string }[]>([]);

  constructor() {
    this.charger();
  }

  async charger() {
    this.demandes.set(await api<Demande[]>('/demandes'));
    this.notifications.set(await api('/notifications'));
  }

  async lier() {
    this.code.set((await api<{ code: string }>('/telegram/code', 'POST')).code);
  }

  async deposer() {
    if (!confirm(`Confirmer une demande de ${this.montant} MAD sur ${this.duree} mois ?`)) return;
    try {
      const d = await api<Demande>('/demandes', 'POST', { montant: this.montant, duree: this.duree });
      this.message.set(`Demande enregistrée. Référence : ${d.reference}`);
      await this.charger();
    } catch (e) {
      this.message.set((e as Error).message);
    }
  }
}
