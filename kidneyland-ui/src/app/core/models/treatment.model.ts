export interface Treatment {
  id?: number;
  patientId: string;
  doctorId: string;
  medicationName: string;
  dosage?: string;
  frequency?: string;
  dosesPerDay?: number;
  nextRefillDate?: string;
  startDate?: string;
  endDate?: string;
  status?: string;
  accessUrlToken?: string;
}
