import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { catchError, throwError } from 'rxjs';
import { ToastService } from '../services/toast.service';

function extractMessage(err: HttpErrorResponse): string {
  if (err.status === 0) {
    return "Impossible de joindre l'API Gateway (port 8080). Vérifiez que Gateway, Eureka et les microservices sont démarrés.";
  }
  const body = err.error;
  if (typeof body === 'string' && body.length > 0 && body.length < 500) {
    return body;
  }
  if (body && typeof body === 'object' && 'message' in body && typeof (body as { message: string }).message === 'string') {
    return (body as { message: string }).message;
  }
  if (err.status === 503) {
    return 'Service temporairement indisponible (503). Une instance microservice est peut-être arrêtée.';
  }
  if (err.status === 502 || err.status === 504) {
    return `Passerelle ou service en timeout (${err.status}).`;
  }
  return err.message || `Erreur HTTP ${err.status}`;
}

export const errorInterceptor: HttpInterceptorFn = (req, next) => {
  const toast = inject(ToastService);
  return next(req).pipe(
    catchError((err: HttpErrorResponse) => {
      if (err instanceof HttpErrorResponse) {
        toast.error(extractMessage(err));
      } else {
        toast.error('Erreur réseau inattendue.');
      }
      return throwError(() => err);
    }),
  );
};
