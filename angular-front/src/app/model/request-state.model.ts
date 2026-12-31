import { HttpErrorResponse } from '@angular/common/http';
import { catchError, map, Observable, of } from 'rxjs';

export enum RequestStatus {
  SUCCESS,
  ERROR,
}

export interface RequestState<T> {
  status: RequestStatus;
  data?: T;
  errorMessage?: string;
}

// Transforme une requete HTTP en etat affichable (succes ou erreur)
export function toRequestState<T>(request: Observable<T>): Observable<RequestState<T>> {
  return request.pipe(
    map((data) => ({ status: RequestStatus.SUCCESS, data })),
    catchError((err: HttpErrorResponse) => of({ status: RequestStatus.ERROR, errorMessage: err.message })),
  );
}
