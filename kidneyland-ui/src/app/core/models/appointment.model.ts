export interface Appointment {
  id?: number;
  dateRendezVous: string;
  nomPatient: string;
  contact: string;
  type: string;
  statut: string;
  /** Lien optionnel vers Patient-Service */
  patientId?: number | null;
  userId?: number | null;
}
