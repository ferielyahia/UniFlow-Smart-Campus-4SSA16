import { Component, OnInit, inject, signal } from '@angular/core';
import { HttpErrorResponse } from '@angular/common/http';
import { FormsModule } from '@angular/forms';
import { CourseService, CoursePayload } from '../../core/services/course';
import { Course, Subject } from '../../core/models/course.model';

@Component({
  selector: 'app-courses',
  imports: [FormsModule],
  templateUrl: './courses.html',
  styleUrl: './courses.scss',
})
export class Courses implements OnInit {
  private courseService = inject(CourseService);

  courses = signal<Course[]>([]);
  subjects = signal<Subject[]>([]);
  loading = signal(true);
  showForm = signal(false);
  message = signal('');
  error = signal('');

  editingId: number | null = null;
  form = this.emptyForm();

  ngOnInit(): void {
    this.load();
    this.courseService.getSubjects().subscribe({
      next: (data) => this.subjects.set(Array.isArray(data) ? data : []),
      error: (err: HttpErrorResponse) => this.fail(err),
    });
  }

  load(): void {
    this.loading.set(true);
    this.courseService.getAll().subscribe({
      next: (data) => {
        if (Array.isArray(data)) {
          this.courses.set(data);
        } else {
          this.error.set('Service des cours indisponible.');
        }
        this.loading.set(false);
      },
      error: (err: HttpErrorResponse) => this.fail(err),
    });
  }

  openCreateForm(): void {
    this.clearNotices();
    this.editingId = null;
    this.form = this.emptyForm();
    this.showForm.set(true);
  }

  edit(course: Course): void {
    this.clearNotices();
    this.editingId = course.id;
    this.form = {
      title: course.title,
      description: course.description,
      credits: course.credits,
      available: course.available,
      subjectId: course.subject?.id ?? null,
    };
    this.showForm.set(true);
  }

  save(): void {
    this.clearNotices();
    if (this.form.subjectId === null) {
      this.error.set('Choisis une matière.');
      return;
    }
    const { subjectId, ...fields } = this.form;
    const payload: CoursePayload = { ...fields, subject: { id: subjectId } };
    const isEdit = this.editingId !== null;
    const request = isEdit
      ? this.courseService.update(this.editingId!, payload)
      : this.courseService.create(payload);

    request.subscribe({
      next: (saved) => {
        if (!saved?.id) {
          this.error.set('Service des cours indisponible. Rien n’a été enregistré.');
          return;
        }
        this.showForm.set(false);
        this.message.set(isEdit ? 'Cours modifié.' : 'Cours ajouté.');
        this.load();
      },
      error: (err: HttpErrorResponse) => this.fail(err),
    });
  }

  remove(course: Course): void {
    if (!confirm(`Supprimer le cours « ${course.title} » ?`)) {
      return;
    }
    this.clearNotices();
    this.courseService.delete(course.id).subscribe({
      next: () => {
        this.message.set('Suppression demandée.');
        this.load();
      },
      error: (err: HttpErrorResponse) => this.fail(err),
    });
  }

  toggle(course: Course): void {
    this.clearNotices();
    this.courseService.setAvailability(course.id, !course.available).subscribe({
      next: (updated) => {
        if (updated.id !== course.id) {
          this.error.set('Service des cours indisponible. Le cours n’a pas été modifié.');
          return;
        }
        this.message.set(updated.available ? 'Cours ouvert.' : 'Cours fermé.');
        this.load();
      },
      error: (err: HttpErrorResponse) => this.fail(err),
    });
  }

  private emptyForm() {
    return {
      title: '',
      description: '',
      credits: 3,
      available: true,
      subjectId: null as number | null,
    };
  }

  private clearNotices(): void {
    this.message.set('');
    this.error.set('');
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
