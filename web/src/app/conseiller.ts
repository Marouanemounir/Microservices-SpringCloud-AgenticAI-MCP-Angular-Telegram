import { Component, signal } from '@angular/core';
import { DatePipe, DecimalPipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { api } from './api';
import { Demande } from './demande';

interface Stats {
  enAttente: number;
  acceptees: number;
  refusees: number;
  delaiMoyenHeures: number | null;
}

@Component({
  selector: 'app-conseiller',
  imports: [FormsModule, DatePipe, DecimalPipe],
  template: `
    <h2>Tableau de bord</h2>
    <label>Dépôt du <input type="date" [(ngModel)]="du" /></label>
    <label>au <input type="date" [(ngModel)]="au" /></label>
    <button (click)="charger()">Actualiser</button>
    @if (stats(); as s) {
      <div class="cartes">
        <div>En attente<h2>{{ s.enAttente }}</h2></div>
        <div>Acceptées<h2>{{ s.acceptees }}</h2></div>
        <div>Refusées<h2>{{ s.refusees }}</h2></div>
        <div>Délai moyen<h2>{{ s.delaiMoyenHeures === null ? '-' : (s.delaiMoyenHeures | number: '1.0-2') + ' h' }}</h2></div>
      </div>
    }
    <p class="erreur">{{ erreur() }}</p>
    <table>
      <tr><th>Référence</th><th>Client</th><th>Montant</th><th>Durée</th><th>Canal</th><th>Dépôt</th><th>Décision</th></tr>
      @for (d of demandes(); track d.reference) {
        <tr><td>{{ d.reference }}</td><td>{{ d.customerId }}</td><td>{{ d.montant }}</td><td>{{ d.duree }} mois</td>
          <td>{{ d.canal }}</td><td>{{ d.dateDepot | date: 'short' }}</td>
          <td>
            @if (d.statut === 'EN_ATTENTE') {
              <input #motif placeholder="Motif" />
              <button (click)="decider(d, true, motif.value)">Accepter</button>
              <button (click)="decider(d, false, motif.value)">Refuser</button>
            } @else { {{ d.statut }} : {{ d.motif }} }
          </td></tr>
      }
    </table>
  `,
})
export class Conseiller {
  du = '';
  au = '';
  stats = signal<Stats | null>(null);
  demandes = signal<Demande[]>([]);
  erreur = signal('');

  constructor() {
    this.charger();
  }

  async charger() {
    const periode = new URLSearchParams(Object.entries({ du: this.du, au: this.au }).filter(([, v]) => v));
    this.stats.set(await api<Stats>(`/demandes/stats?${periode}`));
    this.demandes.set(await api<Demande[]>('/demandes'));
  }

  async decider(d: Demande, accepte: boolean, motif: string) {
    try {
      await api(`/demandes/${d.reference}/decision`, 'PUT', { accepte, motif });
      this.erreur.set('');
    } catch (e) {
      this.erreur.set((e as Error).message);
    }
    await this.charger();
  }
}
