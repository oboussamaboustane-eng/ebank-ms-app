import { AsyncPipe } from '@angular/common';
import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { BehaviorSubject, switchMap } from 'rxjs';
import { GATEWAY_URL } from '../api';
import { Customer } from '../model/customer.model';
import { RequestStatus, toRequestState } from '../model/request-state.model';

@Component({
  selector: 'app-customers',
  imports: [AsyncPipe, ReactiveFormsModule],
  templateUrl: './customers.html',
})
export class Customers {
  private readonly http = inject(HttpClient);
  private readonly url = `${GATEWAY_URL}/CUSTOMER-SERVICE/customers`;
  private readonly refresh$ = new BehaviorSubject<void>(undefined);

  protected readonly RequestStatus = RequestStatus;
  protected readonly saveError = signal('');
  protected readonly state$ = this.refresh$.pipe(
    switchMap(() => toRequestState(this.http.get<Customer[]>(this.url))),
  );
  protected readonly form = inject(FormBuilder).nonNullable.group({
    name: ['', Validators.required],
    email: ['', [Validators.required, Validators.email]],
  });

  save() {
    this.saveError.set('');
    this.http.post<Customer>(this.url, this.form.getRawValue()).subscribe({
      next: () => {
        this.form.reset();
        this.refresh$.next();
      },
      error: (err: HttpErrorResponse) => this.saveError.set(err.message),
    });
  }
}
