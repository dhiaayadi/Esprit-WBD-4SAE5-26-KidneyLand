export interface ContextualComment {
  id: number;
  content: string;
  createdBy: string;
  createdAt: string;
  referenceType: string;
  referenceId: string;
  medicalRecordId: number;
  createdByDoctorId: number;
  mentions?: { mentionId: number; doctorId: number; isRead: boolean }[];
}

export interface CommentCreateRequest {
  content: string;
  referenceType: string;
  referenceId: string;
  medicalRecordId: number;
  mentionedDoctorIds: number[];
}
