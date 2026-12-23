import { Routes } from '@angular/router';

import { Dashboard } from './features/dashboard/dashboard';
import { Students } from './features/students/students';
import { Courses } from './features/courses/courses';
import { Timetable } from './features/timetable/timetable';
import { Attendance } from './features/attendance/attendance';
import { Rooms } from './features/rooms/rooms';
import { CampusLife } from './features/campus-life/campus-life';

export const routes: Routes = [
  { path: '', component: Dashboard, title: 'Dashboard | UniFlow' },
  { path: 'students', component: Students, title: 'Étudiants | UniFlow' },
  { path: 'courses', component: Courses, title: 'Cours | UniFlow' },
  { path: 'timetable', component: Timetable, title: 'Emploi du temps | UniFlow' },
  { path: 'attendance', component: Attendance, title: 'Présences | UniFlow' },
  { path: 'rooms', component: Rooms, title: 'Salles | UniFlow' },
  { path: 'campus-life', component: CampusLife, title: 'Vie du campus | UniFlow' },

  { path: '**', redirectTo: '' }
];
