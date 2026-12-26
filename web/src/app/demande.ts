export interface Demande {
  reference: string;
  customerId: number;
  montant: number;
  duree: number;
  canal: string;
  statut: string;
  motif: string | null;
  dateDepot: string;
}
