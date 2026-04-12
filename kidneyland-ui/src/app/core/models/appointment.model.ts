export interface Appointment {
  id?: number;
  dateRendezVous: string;
  nomPatient: string;
  contact: string;
  type: string;
  statut: string;
  userId?: number | null;
}
