import { HttpInterceptorFn } from '@angular/common/http';

export const authInterceptor: HttpInterceptorFn = (req, next) => {
  const token = localStorage.getItem('token');

  const protectedEndpoints = [
    '/fretes',
    '/usuarios',
    '/perfil'
  ];

  const needsAuth = protectedEndpoints.some(endpoint => req.url.includes(endpoint));

  const authReq = token && needsAuth
    ? req.clone({ headers: req.headers.set('Authorization', `Bearer ${token}`) })
    : req

  return next(authReq);
};
