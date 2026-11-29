import { Routes } from '@angular/router';

import { Login } from './features/auth/login/login';
import { Register } from './features/auth/register/register';

import { Dashboard as StudentDashboard } from './features/student/dashboard/dashboard';
import { Dashboard as AdminDashboard } from './features/admin/dashboard/dashboard';
import { Formations } from './features/student/formations/formations';
import { authGuard } from './core/guards/auth-guard';
import { Favorites } from './features/student/favorites/favorites';
import { Recommendations } from './features/student/recommendations/recommendations';
import { Profile } from './features/student/profile/profile';
import { Catalog } from './features/admin/catalog/catalog';
import { Import } from './features/admin/import/import';

export const routes: Routes = [
  {
    path: 'login',
    component: Login
  },
  {
    path: 'register',
    component: Register
  },
  {
    path: 'student/dashboard',
    component: StudentDashboard,
    canActivate: [authGuard]
  },
  {
    path: 'admin/dashboard',
    component: AdminDashboard,
    canActivate: [authGuard]
  },
  {
    path: 'admin/catalogue',
    component: Catalog,
    canActivate: [authGuard]
  },
  {
    path: 'admin/import',
    component: Import,
    canActivate: [authGuard]
  },
  {
    path: 'student/formations',
    component: Formations,
    canActivate: [authGuard]
  },
  {
    path: 'student/favorites',
    component: Favorites,
    canActivate: [authGuard]
  },
  {
    path: 'student/recommendations',
    component: Recommendations,
    canActivate: [authGuard]
  },
  {
    path: 'student/profile',
    component: Profile,
    canActivate: [authGuard]
  },
  {
    path: '',
    redirectTo: 'login',
    pathMatch: 'full'
  }
];