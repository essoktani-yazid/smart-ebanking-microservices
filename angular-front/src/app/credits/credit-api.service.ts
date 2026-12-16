import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';

export type CreditStatus = 'PENDING' | 'ACCEPTED' | 'REFUSED';

export interface CreditRequest {
  reference: string;
  customerLabel: string;
  amount: number;
  durationMonths: number;
  channel: 'ANGULAR' | 'TELEGRAM';
  status: CreditStatus;
  submittedAt: string;
  decidedAt: string | null;
  decisionReason: string | null;
}

export interface CreditSubmission {
  submissionId: string;
  amount: number;
  durationMonths: number;
}

export const CREDIT_STATUS_LABELS: Record<CreditStatus, string> = {
  PENDING: 'En attente',
  ACCEPTED: 'Acceptée',
  REFUSED: 'Refusée'
};

export function creditError(error: unknown): string {
  if (error instanceof HttpErrorResponse) {
    if (error.status === 401) return 'Votre session a expiré. Reconnectez-vous.';
    if (error.status === 403) return 'Ce compte n’a pas accès à cette opération.';
    return error.error?.message || 'Le service est indisponible. Réessayez dans quelques instants.';
  }
  return error instanceof Error ? error.message : 'Une erreur est survenue.';
}

@Injectable({ providedIn: 'root' })
export class CreditApiService {
  private readonly http = inject(HttpClient);
  private readonly path = '/api/credits';

  own() {
    return this.http.get<CreditRequest[]>(this.path);
  }

  submit(submission: CreditSubmission) {
    return this.http.post<CreditRequest>(this.path, submission);
  }

  telegramLink() {
    return this.http.get<{ linked: boolean }>(this.path + '/telegram');
  }

  telegramCode() {
    return this.http.post<{ code: string; expiresAt: string }>(this.path + '/telegram/code', {});
  }

  unlinkTelegram() {
    return this.http.delete<void>(this.path + '/telegram');
  }
}
