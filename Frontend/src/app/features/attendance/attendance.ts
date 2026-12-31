import { Component, OnInit, inject, signal } from '@angular/core';
import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { FormsModule } from '@angular/forms';

interface Sheet {
  id?: number;
  sessionId: number | null;
  teacherId: string;
  sheetDate: string;
  status: string;
}

@Component({
  selector: 'app-attendance',
  imports: [FormsModule],
  templateUrl: './attendance.html',
  styleUrl: '../students/students.scss',
})
export class Attendance implements OnInit {
  private http = inject(HttpClient);
  private readonly url = 'http://localhost:8095/api/attendance';

  sheets = signal<Sheet[]>([]);
  message = signal('');
  form: Sheet = this.empty();

  ngOnInit(): void { this.load(); }

  load(): void {
    this.http.get<Sheet[]>(this.url).subscribe({
      next: data => this.sheets.set(data),
      error: e => this.fail(e),
    });
  }

  save(): void {
    const { id, sessionId, teacherId, sheetDate, status } = this.form;
    const body = { sessionId, teacherId, sheetDate, status };
    const request = id
      ? this.http.put(`${this.url}/${id}`, body)
      : this.http.post(this.url, body);
    request.subscribe({
      next: () => {
        this.message.set('Fiche enregistrée.');
        this.form = this.empty();
        this.load();
      },
      error: e => this.fail(e),
    });
  }

  edit(sheet: Sheet): void { this.form = { ...sheet }; }

  remove(id: number): void {
    if (!confirm('Supprimer cette fiche ?')) return;
    this.http.delete(`${this.url}/${id}`).subscribe({
      next: () => this.load(),
      error: e => this.fail(e),
    });
  }

  private empty(): Sheet {
    return { sessionId: null, teacherId: '', sheetDate: '', status: 'OPEN' };
  }

  private fail(e: HttpErrorResponse): void {
    const messages: Record<number, string> = {
      401: 'Veuillez vous reconnecter.',
      403: 'Accès refusé.',
      404: 'Séance ou fiche introuvable.',
      409: 'Une fiche existe déjà pour cette séance.',
      503: 'Un service est indisponible.',
    };
    this.message.set(messages[e.status] ?? `Erreur ${e.status}`);
  }
}
