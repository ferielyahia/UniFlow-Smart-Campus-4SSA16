import { Component } from '@angular/core';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [],
  templateUrl: './dashboard.html',
  styleUrl: './dashboard.scss',
})
export class Dashboard {
  stats = [
    {
      title: 'Étudiants',
      value: '1 248',
      detail: 'Effectif total',
      icon: '♙',
      color: 'blue'
    },
    {
      title: 'Cours',
      value: '86',
      detail: 'Cours disponibles',
      icon: '▤',
      color: 'purple'
    },
    {
      title: 'Salles',
      value: '42',
      detail: 'Salles référencées',
      icon: '⌂',
      color: 'orange'
    },
    {
      title: 'Présences',
      value: '94.5%',
      detail: 'Taux de présence',
      icon: '✓',
      color: 'green'
    }
  ];

  modules = [
    { name: 'Gestion des étudiants', description: 'Étudiants et inscriptions', icon: '♙', color: 'blue' },
    { name: 'Gestion des cours', description: 'Catalogue des cours', icon: '▤', color: 'purple' },
    { name: 'Emploi du temps', description: 'Planning académique', icon: '▦', color: 'orange' },
    { name: 'Gestion des présences', description: 'Suivi des présences', icon: '✓', color: 'green' },
    { name: 'Gestion des salles', description: 'Espaces et disponibilités', icon: '⌂', color: 'pink' },
    { name: 'Vie du campus', description: 'Événements et annonces', icon: '♡', color: 'cyan' }
  ];
}
