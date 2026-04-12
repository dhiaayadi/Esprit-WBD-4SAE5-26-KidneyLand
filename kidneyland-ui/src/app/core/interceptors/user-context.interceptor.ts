import { HttpInterceptorFn } from '@angular/common/http';
import { readStoredUserId } from '../user-storage';

/**
 * Forwards the logged-in user id as {@code X-User-Id} so Rendezvous and Collaboration
 * stay aligned with User-Service (read from sessionStorage to avoid HttpClient ↔ AuthService cycles).
 */
export const userContextInterceptor: HttpInterceptorFn = (req, next) => {
  const id = readStoredUserId();
  if (id == null) {
    return next(req);
  }
  return next(
    req.clone({
      setHeaders: { 'X-User-Id': String(id) },
    }),
  );
};
