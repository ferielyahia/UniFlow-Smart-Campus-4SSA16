import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Course, Subject } from '../models/course.model';

export interface CoursePayload {
  title: string;
  description: string;
  credits: number;
  available: boolean;
  subject: { id: number };
}

@Injectable({ providedIn: 'root' })
export class CourseService {
  private http = inject(HttpClient);
  private url = 'http://localhost:8095/api/courses';

  getAll(): Observable<Course[]> {
    return this.http.get<Course[]>(this.url);
  }

  getSubjects(): Observable<Subject[]> {
    return this.http.get<Subject[]>('http://localhost:8095/api/subjects');
  }

  create(course: CoursePayload): Observable<Course> {
    return this.http.post<Course>(this.url, course);
  }

  update(id: number, course: CoursePayload): Observable<Course> {
    return this.http.put<Course>(`${this.url}/${id}`, course);
  }

  delete(id: number): Observable<unknown> {
    return this.http.delete(`${this.url}/${id}`, { responseType: 'text' });
  }

  setAvailability(id: number, available: boolean): Observable<Course> {
    return this.http.patch<Course>(`${this.url}/${id}/availability`, null, {
      params: { available },
    });
  }
}
