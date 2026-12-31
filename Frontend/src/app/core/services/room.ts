import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Room } from '../models/room.model';

@Injectable({ providedIn: 'root' })
export class RoomService {
  private http = inject(HttpClient);
  private readonly apiUrl = 'http://localhost:8095/api/rooms';

  getAll() { return this.http.get<Room[]>(this.apiUrl); }
  create(room: Room) { return this.http.post<Room>(this.apiUrl, room); }
  update(id: number, room: Room) { return this.http.put<Room>(`${this.apiUrl}/${id}`, room); }
  delete(id: number) { return this.http.delete<void>(`${this.apiUrl}/${id}`); }
  maintenance(id: number) { return this.http.put<Room>(`${this.apiUrl}/${id}/maintenance`, {}); }
}
