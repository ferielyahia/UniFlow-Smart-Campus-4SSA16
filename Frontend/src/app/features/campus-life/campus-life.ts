import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { HttpErrorResponse } from '@angular/common/http';
import { AuthService } from '../../core/auth/auth.service';
import { EventService, Room } from '../../core/services/event';
import { CampusEvent } from '../../core/models/event.model';

@Component({
  selector: 'app-campus-life',
  imports: [FormsModule, DatePipe],
  templateUrl: './campus-life.html',
  styleUrl: './campus-life.scss',
})
export class CampusLife implements OnInit {
  private eventService = inject(EventService);
  private auth = inject(AuthService);

  readonly isAdmin = this.auth.hasRole('ADMIN');
  readonly isStudent = this.auth.hasRole('STUDENT');

  events = signal<CampusEvent[]>([]);
  rooms = signal<Room[]>([]);
  message = signal('');
  error = signal('');
  showForm = signal(false);
  editingId = signal<number | null>(null);
  search = signal('');
  categoryFilter = signal('');
  statusFilter = signal('');
  submitted = false;
  studentId: number | null = null;
  form: CampusEvent = this.emptyForm();
  private original: CampusEvent | null = null;

  filtered = computed(() => {
    const text = this.search().trim().toLowerCase();
    return this.events().filter(
      (e) =>
        (!text || `${e.title} ${e.description ?? ''} ${e.location ?? ''}`.toLowerCase().includes(text)) &&
        (!this.categoryFilter() || e.category === this.categoryFilter()) &&
        (!this.statusFilter() || e.status === this.statusFilter()),
    );
  });

  ngOnInit(): void {
    this.load();
    this.eventService.getRooms().subscribe({
      next: (rooms) => this.rooms.set(Array.isArray(rooms) ? rooms : []),
      error: (e) => this.showError(e),
    });
  }

  load(): void {
    this.eventService.getAll().subscribe({
      next: (data) => {
        // La Gateway renvoie un objet (fallback) si le service est arrêté
        if (Array.isArray(data)) {
          this.events.set(data);
        } else {
          this.error.set('Campus Life est indisponible.');
        }
      },
      error: (e) => this.showError(e),
    });
  }

  openCreate(): void {
    this.clear();
    this.editingId.set(null);
    this.original = null;
    this.form = this.emptyForm();
    this.submitted = false;
    this.showForm.set(true);
  }

  openEdit(event: CampusEvent): void {
    this.clear();
    this.editingId.set(event.id!);
    this.form = {
      ...event,
      startDate: event.startDate.slice(0, 16),
      endDate: event.endDate.slice(0, 16),
      roomId: event.roomId ?? null,
    };
    this.original = { ...this.form };
    this.submitted = false;
    this.showForm.set(true);
  }

  // Contrôles de saisie : un message par champ invalide
  get errors(): Record<string, string> {
    const f = this.form;
    const errors: Record<string, string> = {};
    const title = f.title?.trim() ?? '';
    if (title.length < 3 || title.length > 150) errors['title'] = 'Titre : 3 à 150 caractères.';
    if ((f.description?.length ?? 0) > 255) errors['description'] = '255 caractères maximum.';
    if ((f.location?.length ?? 0) > 150) errors['location'] = '150 caractères maximum.';

    const dateChanged = !this.original || this.original.startDate !== f.startDate;
    if (!f.startDate) errors['startDate'] = 'Le début est obligatoire.';
    else if (dateChanged && new Date(f.startDate) <= new Date()) {
      errors['startDate'] = 'Le début doit être dans le futur.';
    }

    if (!f.endDate) errors['endDate'] = 'La fin est obligatoire.';
    else if (f.startDate && f.endDate <= f.startDate) errors['endDate'] = 'La fin doit être après le début.';
    else if (f.roomId && f.startDate.slice(0, 10) !== f.endDate.slice(0, 10)) {
      errors['endDate'] = 'Avec une salle, la fin doit être le même jour.';
    }

    const room = this.rooms().find((r) => r.id === f.roomId);
    if (!Number.isInteger(f.capacity) || f.capacity < 1) errors['capacity'] = 'Nombre entier, au moins 1.';
    else if (f.capacity < this.confirmedCount(f)) {
      errors['capacity'] = `Déjà ${this.confirmedCount(f)} inscrits.`;
    } else if (room && f.capacity > room.capacity) {
      errors['capacity'] = `La salle est limitée à ${room.capacity} places.`;
    }
    return errors;
  }

  save(): void {
    this.clear();
    this.submitted = true;
    if (Object.keys(this.errors).length > 0) return;

    const { registrations, ...data } = this.form;
    const id = this.editingId();
    const request =
      id === null
        ? this.eventService.create({ ...data, organizerId: this.auth.username })
        : this.eventService.update(id, data);

    request.subscribe({
      next: (saved) => {
        if (!saved?.id) {
          this.error.set('Campus Life est indisponible.');
          return;
        }
        this.message.set(id === null ? 'Événement publié.' : 'Événement modifié.');
        this.showForm.set(false);
        this.load();
      },
      error: (e) => this.showError(e),
    });
  }

  cancel(event: CampusEvent): void {
    this.clear();
    this.eventService.cancel(event.id!).subscribe({
      next: () => {
        this.message.set('Événement annulé.');
        this.load();
      },
      error: (e) => this.showError(e),
    });
  }

  remove(event: CampusEvent): void {
    if (!confirm(`Supprimer « ${event.title} » et ses inscriptions ?`)) return;
    this.clear();
    this.eventService.remove(event.id!).subscribe({
      next: (response) => {
        // Le fallback de la Gateway renvoie un corps ; la suppression réussie, non
        if (response.body) this.error.set('Campus Life est indisponible.');
        else this.message.set('Événement supprimé.');
        this.load();
      },
      error: (e) => this.showError(e),
    });
  }

  register(event: CampusEvent): void {
    this.clear();
    if (!this.studentId) {
      this.error.set('Saisis ton identifiant étudiant.');
      return;
    }
    this.eventService.register(event.id!, this.studentId).subscribe({
      next: (saved) => {
        if (!saved?.id) {
          this.error.set('Campus Life est indisponible.');
          return;
        }
        this.message.set('Inscription confirmée.');
        this.load();
      },
      error: (e) => this.showError(e),
    });
  }

  roomName(id?: number | null): string {
    return this.rooms().find((r) => r.id === id)?.name ?? '—';
  }

  confirmedCount(event: CampusEvent): number {
    return event.registrations?.filter((r) => r.status === 'CONFIRMED').length ?? 0;
  }

  private showError(e: HttpErrorResponse): void {
    const detail = typeof e.error === 'string' ? e.error : (e.error?.message ?? e.error?.error);
    this.error.set(`Erreur ${e.status} : ${detail ?? 'requête refusée'}`);
  }

  private clear(): void {
    this.message.set('');
    this.error.set('');
  }

  private emptyForm(): CampusEvent {
    return {
      title: '',
      description: '',
      location: '',
      category: 'CONFERENCE',
      startDate: '',
      endDate: '',
      capacity: 30,
      roomId: null,
    };
  }
}
