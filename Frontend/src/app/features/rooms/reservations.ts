import { Component, OnInit, inject, input, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { FormsModule } from '@angular/forms';
import { AuthService } from '../../core/auth/auth.service';
import { Room } from '../../core/models/room.model';

@Component({
  selector: 'app-reservations',
  imports: [FormsModule],
  styleUrl: '../students/students.scss',
  template: `
    <section class="students-page">
      @if (error()) { <div class="alert error">{{ error() }}</div> }

      @if (canManage()) {
        <div class="form-card">
          <div class="form-heading"><h2>Nouvelle réservation</h2></div>
          <form #f="ngForm" (ngSubmit)="create()">
            <div class="form-grid">
              <div class="field"><label>Salle *</label>
                <select name="roomId" [(ngModel)]="form.roomId" required>
                  @for (r of rooms(); track r.id) {
                    @if (r.status === 'AVAILABLE') { <option [ngValue]="r.id">{{ r.name }}</option> }
                  }
                </select></div>
              <div class="field"><label>Motif</label>
                <input name="purpose" [(ngModel)]="form.purpose" /></div>
              <div class="field"><label>Date *</label>
                <input type="date" name="date" [(ngModel)]="form.reservationDate" required /></div>
              <div class="field"><label>Début *</label>
                <input type="time" name="start" [(ngModel)]="form.startTime" required /></div>
              <div class="field"><label>Fin *</label>
                <input type="time" name="end" [(ngModel)]="form.endTime" required /></div>
            </div>
            <div class="form-actions">
              <button type="submit" class="primary-btn" [disabled]="f.invalid">Réserver</button>
            </div>
          </form>
        </div>
      }

      <div class="table-card">
        <div class="table-heading">
          <h2>Réservations</h2>
          <button class="refresh-btn" (click)="load()">Actualiser</button>
        </div>
        <div class="table-wrapper">
          <table>
            <thead><tr><th>Salle</th><th>Par</th><th>Motif</th><th>Date</th><th>Horaire</th><th>Statut</th><th></th></tr></thead>
            <tbody>
              @for (r of list(); track r.id) {
                <tr>
                  <td>{{ roomName(r.roomId) }}</td>
                  <td>{{ r.reservedBy }}</td>
                  <td>{{ r.purpose }}</td>
                  <td>{{ r.reservationDate }}</td>
                  <td>{{ r.startTime }} - {{ r.endTime }}</td>
                  <td><span class="status" [class.inactive]="r.status !== 'ACTIVE'">{{ r.status }}</span></td>
                  <td>
                    @if (canManage() && r.status === 'ACTIVE') {
                      <button class="delete-btn" (click)="cancel(r.id)">Annuler</button>
                    }
                  </td>
                </tr>
              } @empty {
                <tr><td colspan="7" class="empty-state">Aucune réservation.</td></tr>
              }
            </tbody>
          </table>
        </div>
      </div>
    </section>
  `,
})
export class Reservations implements OnInit {
  rooms = input<Room[]>([]);
  canManage = input(false);

  private http = inject(HttpClient);
  private auth = inject(AuthService);
  private readonly url = 'http://localhost:8095/api/rooms/reservations';

  list = signal<any[]>([]);
  error = signal('');
  form = this.emptyForm();

  ngOnInit() { this.load(); }

  private emptyForm() {
    return { roomId: null as number | null, purpose: '', reservationDate: '', startTime: '', endTime: '' };
  }

  roomName(id: number) {
    return this.rooms().find(r => r.id === id)?.name ?? id;
  }

  load() {
    this.http.get<any[]>(this.url).subscribe({
      next: data => this.list.set(data),
      error: () => this.error.set('Impossible de charger les réservations.'),
    });
  }

  create() {
    this.error.set('');
    if (this.form.endTime <= this.form.startTime) {
      this.error.set('L’heure de fin doit être après l’heure de début.');
      return;
    }
    this.http.post(this.url, { ...this.form, reservedBy: this.auth.username }).subscribe({
      next: () => { this.form = this.emptyForm(); this.load(); },
      error: e => this.error.set(e.status === 409 ? 'Ce créneau est déjà réservé.' : 'Réservation impossible.'),
    });
  }

  cancel(id: number) {
    if (!window.confirm('Annuler cette réservation ?')) return;
    this.http.delete(`${this.url}/${id}`).subscribe({
      next: () => this.load(),
      error: () => this.error.set('Annulation impossible.'),
    });
  }
}
