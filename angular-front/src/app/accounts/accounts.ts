import { AsyncPipe, DatePipe, DecimalPipe } from '@angular/common';
import { HttpClient } from '@angular/common/http';
import { Component, inject } from '@angular/core';
import { GATEWAY_URL } from '../api';
import { Account } from '../model/account.model';
import { RequestStatus, toRequestState } from '../model/request-state.model';

@Component({
  selector: 'app-accounts',
  imports: [AsyncPipe, DatePipe, DecimalPipe],
  templateUrl: './accounts.html',
})
export class Accounts {
  private readonly http = inject(HttpClient);
  protected readonly RequestStatus = RequestStatus;
  protected readonly state$ = toRequestState(this.http.get<Account[]>(`${GATEWAY_URL}/EBANK-SERVICE/accounts`));
}
