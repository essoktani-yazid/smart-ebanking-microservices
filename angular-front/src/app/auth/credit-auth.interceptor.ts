import { HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { from, switchMap } from 'rxjs';
import { CreditAuthService } from './credit-auth.service';

export const creditAuthInterceptor: HttpInterceptorFn = (request, next) => {
  if (!/^\/api\/(credits|notifications)(?:\/|$)/.test(request.url)) {
    return next(request);
  }
  const auth = inject(CreditAuthService);
  return from(auth.accessToken()).pipe(
    switchMap(token => next(request.clone({ setHeaders: { Authorization: `Bearer ${token}` } })))
  );
};
