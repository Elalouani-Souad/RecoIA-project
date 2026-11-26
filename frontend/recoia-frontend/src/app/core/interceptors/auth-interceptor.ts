import { HttpInterceptorFn } from '@angular/common/http';

export const authInterceptor: HttpInterceptorFn = (req, next) => {

  // Récupérer le token JWT depuis sessionStorage
  const token = sessionStorage.getItem('token');

  // Si un token existe, ajouter le header Authorization
  if (token) {
    const authReq = req.clone({
      setHeaders: {
        Authorization: `Bearer ${token}`
      }
    });

    return next(authReq);
  }

  // Si aucun token n'existe, envoyer la requête normalement
  return next(req);
};

// Son rôle : récupérer le JWT depuis sessionStorage et l'ajouter automatiquement aux requêtes HTTP envoyées à l'API Gateway.