import { HttpInterceptorFn } from '@angular/common/http';
import { KIDNEYLAND_USER_STORAGE_KEY } from '../constants';
import { User } from '../models/user.model';

export const jwtInterceptor: HttpInterceptorFn = (req, next) => {
  let token: string | undefined;
  
  try {
    const raw = sessionStorage.getItem(KIDNEYLAND_USER_STORAGE_KEY);
    if (raw) {
      const u = JSON.parse(raw) as User;
      token = u.accessToken;
    }
  } catch (e) {
    // Ignore storage errors
  }

  if (token) {
    req = req.clone({
      setHeaders: {
        Authorization: `Bearer ${token}`
      }
    });
  }

  return next(req);
};
