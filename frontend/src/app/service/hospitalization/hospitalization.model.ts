// Interface matching your Java Hospitalization Model
export interface Hospitalization {
  id?: string;
  patientId: string;
  departmentId: string;
  bedNumber: string;
  admissionDate: string;
  dischargeDate?: string;
  reason: string;
  status: string;
  reports?: any[];
}
