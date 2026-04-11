export interface Bed {
  bedNumber: string;
  isOccupied: boolean;
}

export interface Department {
  id: string; // MongoDB ID is a string
  name: string;
  type: string;
  location: string;
  status: string; // Now matches Java
  totalCapacity: number;
  currentOccupancy: number;
  beds?: Bed[]; // Optional list of beds
}
