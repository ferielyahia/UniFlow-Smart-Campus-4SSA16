import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { CampusEvent } from '../models/event.model';

export interface Room {
  id: number;
  code: string;
  name: string;
  capacity: number;
}

@Injectable({ providedIn: 'root' })
export class EventService {
  private http = inject(HttpClient);
  private api = 'http://localhost:8095';

  getAll() {
    return this.http.get<CampusEvent[]>(`${this.api}/events/getAll`);
  }

  getRooms() {
    return this.http.get<Room[]>(`${this.api}/api/rooms`);
  }

  create(event: CampusEvent) {
    return this.http.post<CampusEvent>(`${this.api}/events/add`, event);
  }

  update(id: number, event: CampusEvent) {
    return this.http.put<CampusEvent>(`${this.api}/events/update/${id}`, event);
  }

  cancel(id: number) {
    return this.http.put<CampusEvent>(`${this.api}/events/cancel/${id}`, {});
  }

  remove(id: number) {
    return this.http.delete(`${this.api}/events/${id}`, { observe: 'response' });
  }

  register(eventId: number, studentId: number) {
    return this.http.post<{ id?: number }>(`${this.api}/registrations/add/${eventId}`, { studentId });
  }
}
