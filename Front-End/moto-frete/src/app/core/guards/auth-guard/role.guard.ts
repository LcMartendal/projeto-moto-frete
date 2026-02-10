import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AuthService } from '../../services/autenticacao-service/auth.service';
import { RoleUsuario } from '../../models/usuario/auth.model';

export const roleGuard = (rolesPermitidos: string[]): CanActivateFn => {
  return () => {
    const auth = inject(AuthService);
    const router = inject(Router);

    if (!auth.isAuthenticated()) {
      return router.createUrlTree(['/login']);
    }

    const autorizado = rolesPermitidos.some(role =>
      auth.hasRole(role as RoleUsuario)
    );

    return autorizado
      ? true
      : router.createUrlTree(['/nao-autorizado']);
  };
};
