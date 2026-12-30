
import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Observable } from 'rxjs';
import { AuthService } from '../../core/auth/auth.service';
import { Room } from '../../core/models/room.model';
import { RoomService } from '../../core/services/room';
import { Reservations } from './reservations';

@Component({
  selector: 'app-rooms',
  imports: [FormsModule, Reservations],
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
    try {
      // 1. Récupérer le token Keycloak
      const token = await this.authService.getValidToken();

      if (!token) {
        this.error.set('Utilisateur non authentifié.');
        return;
      }

      // 2. Lire les rôles de l'utilisateur
      const payload = JSON.parse(
        atob(token.split('.')[1].replace(/-/g, '+').replace(/_/g, '/'))
      );

      const roles: string[] = payload.realm_access?.roles ?? [];

      this.isAdmin.set(roles.includes('ADMIN'));

      this.isStaff.set(
        roles.includes('STAFF') || roles.includes('ADMIN')
      );

      // 3. Charger les salles après authentification
      this.load();

    } catch (error) {
      console.error('Erreur authentification :', error);
      this.error.set('Erreur lors de la récupération du token.');
    }
  }

  private emptyForm(): Room {
    return {
      code: '',
      name: '',
      building: '',
      floor: 0,
      capacity: 30,
      type: 'COURS',
      status: 'AVAILABLE',
    };
  }

  // Charger toutes les salles
  load() {
    this.error.set('');

    this.roomService.getAll().subscribe({
      next: (data) => {
        this.rooms.set(data);
      },
      error: (e) => {
        console.error('Erreur chargement salles :', e);
        this.error.set('Impossible de charger les salles.');
      },
    });
  }

  // Ouvrir le formulaire
  openForm(room?: Room) {
    this.editingId = room?.id ?? null;
    this.form = room ? { ...room } : this.emptyForm();
    this.showForm.set(true);
  }

  // Enregistrer une salle
  save() {
    const request =
      this.editingId === null
        ? this.roomService.create(this.form)
        : this.roomService.update(this.editingId, this.form);

    this.run(request, 'Salle enregistrée.');
  }

  // Supprimer une salle
  remove(room: Room) {
    if (!window.confirm(`Supprimer la salle ${room.name} ?`)) {
      return;
    }

    this.run(
      this.roomService.delete(room.id!),
      'Salle supprimée.'
    );
  }

  // Mettre une salle en maintenance
  maintenance(room: Room) {
    this.run(
      this.roomService.maintenance(room.id!),
      'Salle mise en maintenance.'
    );
  }

  // Gérer les opérations CRUD
  private run(request: Observable<unknown>, success: string) {
    this.message.set('');
    this.error.set('');

    request.subscribe({
      next: () => {
        this.message.set(success);
        this.showForm.set(false);
        this.load();
      },
      error: (e) => {
        console.error('Erreur opération salle :', e);

        this.error.set(
          e.status === 409
            ? 'Ce code de salle existe déjà.'
            : e.status === 403
              ? 'Action non autorisée.'
              : 'Une erreur est survenue.'
        );
      },
    });
  }
}
