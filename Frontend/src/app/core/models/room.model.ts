export interface Room {
  id?: number;
  code: string;
  name: string;
  building?: string;
  floor?: number;
  capacity: number;
  type?: string;
  status: 'AVAILABLE' | 'MAINTENANCE' | 'CLOSED';
}
