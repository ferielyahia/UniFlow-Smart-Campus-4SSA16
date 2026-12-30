import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Course } from '../models/course.model';

@Injectable({ providedIn: 'root' })
export class CourseService {
  private http = inject(HttpClient);
  private url = 'http://localhost:8095/api/courses';

  getAll(): Observable<Course[]> {
    return this.http.get<Course[]>(this.url);
  }

  setAvailability(id: number, available: boolean): Observable<Course> {
    return this.http.patch<Course>(`${this.url}/${id}/availability`, null, {
      params: { available },
    });
  }
}
