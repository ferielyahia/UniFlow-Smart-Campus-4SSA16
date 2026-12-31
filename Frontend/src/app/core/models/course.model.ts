export interface Subject {
  id: number;
  code: string;
  name: string;
}

export interface Course {
  id: number;
  title: string;
  description: string;
  credits: number;
  available: boolean;
  subject: Subject | null;
}
