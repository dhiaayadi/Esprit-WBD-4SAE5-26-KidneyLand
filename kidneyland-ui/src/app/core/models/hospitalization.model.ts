export interface HospitalizationRecord {
  id?: string;
  patientId: string;
  departmentName: string;
  departmentType?: string;
  bedNumber: string;
  reason?: string;
  status?: string;
  admissionDate?: string;
  dischargeDate?: string;
}
