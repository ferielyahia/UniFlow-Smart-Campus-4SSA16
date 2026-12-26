import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Observable } from 'rxjs';
import { AuthService } from '../../core/auth/auth.service';
import { Room } from '../../core/models/room.model';
import { RoomService } from '../../core/services/room';

@Component({
  selector: 'app-rooms',
  imports: [FormsModule],
  templateUrl: './rooms.html',
  styleUrl: '../students/students.scss',
})
export class Rooms implements OnInit {
  private roomService = inject(RoomService);
  private authService = inject(AuthService);

  rooms = signal<Room[]>([]);
  isAdmin = signal(false);
  isStaff = signal(false);
  message = signal('');
  error = signal('');
  showForm = signal(false);
  editingId: number | null = null;
  form: Room = this.emptyForm();

  async ngOnInit() {
    this.load();
    const token = await this.authService.getValidToken();
    if (!token) return;
    const payload = JSON.parse(atob(token.split('.')[1].replace(/-/g, '+').replace(/_/g, '/')));
    const roles: string[] = payload.realm_access?.roles ?? [];
    this.isAdmin.set(roles.includes('ADMIN'));
    this.isStaff.set(roles.includes('STAFF') || roles.includes('ADMIN'));
  }

  private emptyForm(): Room {
    return { code: '', name: '', building: '', floor: 0, capacity: 30, type: 'COURS', status: 'AVAILABLE' };
  }

  load() {
    this.roomService.getAll().subscribe({
      next: (data) => this.rooms.set(data),
      error: () => this.error.set('Impossible de charger les salles.'),
    });
  }

  openForm(room?: Room) {
    this.editingId = room?.id ?? null;
    this.form = room ? { ...room } : this.emptyForm();
    this.showForm.set(true);
  }

  save() {
    const request = this.editingId === null
      ? this.roomService.create(this.form)
      : this.roomService.update(this.editingId, this.form);
    this.run(request, 'Salle enregistrée.');
  }

  remove(room: Room) {
    if (!window.confirm(`Supprimer la salle ${room.name} ?`)) return;
    this.run(this.roomService.delete(room.id!), 'Salle supprimée.');
  }

  maintenance(room: Room) {
    this.run(this.roomService.maintenance(room.id!), 'Salle mise en maintenance.');
  }

  private run(request: Observable<unknown>, success: string) {
    this.message.set('');
    this.error.set('');
    request.subscribe({
      next: () => {
        this.message.set(success);
        this.showForm.set(false);
        this.load();
      },
      error: (e) => this.error.set(
        e.status === 409 ? 'Ce code de salle existe déjà.'
          : e.status === 403 ? 'Action non autorisée.'
            : 'Une erreur est survenue.'),
    });
  }
}
