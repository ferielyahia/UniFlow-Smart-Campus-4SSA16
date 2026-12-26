import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Student } from '../../core/models/student.model';
import { StudentService } from '../../core/services/student';

@Component({
  selector: 'app-students',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './students.html',
  styleUrl: './students.scss',
})
export class Students implements OnInit {
  private studentService = inject(StudentService);

  students: Student[] = [];
  loading = false;
  saving = false;
  errorMessage = '';
  successMessage = '';
  editingId: number | null = null;
  showForm = false;

  form: Student = this.emptyForm();

  ngOnInit(): void {
    this.loadStudents();
  }

  private emptyForm(): Student {
    return {
      firstName: '',
      lastName: '',
      email: '',
      phone: '',
      dateOfBirth: '',
      registrationNumber: '',
      status: 'ACTIVE',
    };
  }

  loadStudents(): void {
    this.loading = true;
    this.errorMessage = '';

    this.studentService.getAllStudents().subscribe({
      next: (data) => {
        this.students = data;
        this.loading = false;
      },
      error: (error) => {
        console.error('Erreur chargement étudiants:', error);
        this.errorMessage =
          'Impossible de charger les étudiants. Vérifie le Gateway et tes autorisations.';
        this.loading = false;
      },
    });
  }

  openCreateForm(): void {
    this.editingId = null;
    this.form = this.emptyForm();
    this.showForm = true;
    this.clearMessages();
  }

  editStudent(student: Student): void {
    this.editingId = student.id!;
    this.form = { ...student };
    this.showForm = true;
    this.clearMessages();
  }

  saveStudent(): void {
    this.clearMessages();

    if (this.saving) return;

    this.saving = true;

    const request =
      this.editingId !== null
        ? this.studentService.updateStudent(this.editingId, this.form)
        : this.studentService.createStudent(this.form);

    request.subscribe({
      next: () => {
        this.successMessage =
          this.editingId !== null
            ? 'Étudiant modifié avec succès.'
            : 'Étudiant ajouté avec succès.';

        this.saving = false;
        this.cancelForm();
        this.loadStudents();
      },
      error: (error) => {
        console.error('Erreur sauvegarde étudiant:', error);

        this.errorMessage =
          error.status === 409
            ? 'Cet email ou numéro d’inscription existe déjà.'
            : error.status === 403
              ? 'Tu n’as pas les autorisations nécessaires.'
              : 'Une erreur est survenue lors de l’enregistrement.';

        this.saving = false;
      },
    });
  }

  deleteStudent(student: Student): void {
    if (!student.id) return;

    const confirmed = window.confirm(
      `Voulez-vous vraiment supprimer ${student.firstName} ${student.lastName} ?`,
    );

    if (!confirmed) return;

    this.clearMessages();

    this.studentService.deleteStudent(student.id).subscribe({
      next: () => {
        this.successMessage = 'Étudiant supprimé avec succès.';
        this.loadStudents();
      },
      error: (error) => {
        console.error('Erreur suppression étudiant:', error);
        this.errorMessage =
          error.status === 403
            ? 'Tu n’as pas les autorisations nécessaires.'
            : 'Impossible de supprimer cet étudiant.';
      },
    });
  }

  cancelForm(): void {
    this.showForm = false;
    this.editingId = null;
    this.form = this.emptyForm();
  }

  private clearMessages(): void {
    this.errorMessage = '';
    this.successMessage = '';
  }
}
