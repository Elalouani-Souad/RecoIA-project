import { CanActivateFn, Router } from '@angular/router';
import { inject } from '@angular/core';

export const authGuard: CanActivateFn = (route, state) => {

  const router = inject(Router);

  // Récupération du JWT et du rôle
  const token = sessionStorage.getItem('token');
  const role = sessionStorage.getItem('role');

  // Vérifier si l'utilisateur est connecté(Vérifier la présence du JWT)
  if (!token) {
    return router.createUrlTree(['/login']);
  }

  // Vérifier le rôle selon la route demandée
  if (state.url.startsWith('/student') && role !== 'STUDENT') {
    return router.createUrlTree(['/admin/dashboard']);
  }

  if (state.url.startsWith('/admin') && role !== 'ADMIN') {
    return router.createUrlTree(['/student/dashboard']);
  }

  return true;
};