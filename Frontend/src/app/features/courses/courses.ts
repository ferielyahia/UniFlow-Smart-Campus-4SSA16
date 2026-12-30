import { Component, OnInit, inject, signal } from '@angular/core';
import { HttpErrorResponse } from '@angular/common/http';
import { CourseService } from '../../core/services/course';
import { Course } from '../../core/models/course.model';

@Component({
  selector: 'app-courses',
  imports: [],
  templateUrl: './courses.html',
  styleUrl: './courses.scss',
})
export class Courses implements OnInit {
  private courseService = inject(CourseService);

  courses = signal<Course[]>([]);
  loading = signal(true);
  message = signal('');
  error = signal('');

  ngOnInit(): void {
    this.load();
  }

  load(): void {
    this.loading.set(true);
    this.error.set('');
    this.courseService.getAll().subscribe({
      next: (data) => {
        // La Gateway renvoie un objet (et non une liste) quand le service est indisponible
        if (Array.isArray(data)) {
          this.courses.set(data);
        } else {
          this.error.set('Service des cours indisponible. Réessayez dans un instant.');
        }
        this.loading.set(false);
      },
      error: (err: HttpErrorResponse) => this.fail(err),
    });
  }

  toggle(course: Course): void {
    this.message.set('');
    this.error.set('');
    this.courseService.setAvailability(course.id, !course.available).subscribe({
      next: (updated) => {
        if (updated.id !== course.id) {
          this.error.set('Service des cours indisponible. Le cours n’a pas été modifié.');
          return;
        }
        this.courses.update((list) => list.map((c) => (c.id === updated.id ? updated : c)));
        this.message.set(updated.available ? 'Cours ouvert.' : 'Cours fermé.');
      },
      error: (err: HttpErrorResponse) => this.fail(err),
    });
  }

  private fail(err: HttpErrorResponse): void {
    this.loading.set(false);
    this.error.set(
      err.status === 403
        ? 'Vous n’avez pas l’autorisation d’effectuer cette action.'
        : `La requête a échoué (code ${err.status}).`,
    );
  }
}
