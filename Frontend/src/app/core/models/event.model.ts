export interface CampusEvent {
  id?: number;
  title: string;
  description: string;
  location: string;
  category: 'CONFERENCE' | 'CLUB' | 'SPORT' | 'CULTURE';
  startDate: string;
  endDate: string;
  capacity: number;
  status?: 'PUBLISHED' | 'CANCELLED' | 'FINISHED';
  organizerId?: string;
  roomId?: number | null;
  registrations?: { id: number; studentId: number; status: string }[];
}
