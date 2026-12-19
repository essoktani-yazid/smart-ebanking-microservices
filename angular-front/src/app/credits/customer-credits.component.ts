import { CurrencyPipe, DatePipe } from '@angular/common';
import { Component, inject, OnInit, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import {
  CREDIT_STATUS_LABELS, CreditApiService, creditError, CreditRequest, CreditSubmission
} from './credit-api.service';

import { CreditNotificationsComponent } from './credit-notifications.component';

@Component({
  selector: 'app-customer-credits',
  imports: [FormsModule, CurrencyPipe, DatePipe, CreditNotificationsComponent],
  templateUrl: './customer-credits.component.html'
})
export class CustomerCreditsComponent implements OnInit {
  private readonly api = inject(CreditApiService);
  readonly statuses = CREDIT_STATUS_LABELS;
  readonly requests = signal<CreditRequest[] | null>(null);
  readonly linked = signal<boolean | null>(null);
  readonly pairing = signal<{ code: string; expiresAt: string } | null>(null);
  readonly pending = signal<CreditSubmission | null>(null);
  readonly receipt = signal<CreditRequest | null>(null);
  readonly submitting = signal(false);
  readonly linking = signal(false);
  readonly formError = signal('');
  readonly listError = signal('');
  readonly linkError = signal('');
  amount: number | null = null;
  months: number | null = null;

  ngOnInit(): void {
    this.reload();
  }

  reload(): void {
    this.listError.set('');
    this.linkError.set('');
    this.api.own().subscribe({
      next: requests => this.requests.set(requests),
      error: error => this.listError.set(creditError(error))
    });
    this.api.telegramLink().subscribe({
      next: status => {
        this.linked.set(status.linked);
        if (status.linked) this.pairing.set(null);
      },
      error: error => this.linkError.set(creditError(error))
    });
  }

  review(): void {
    this.formError.set('');
    if (this.amount === null || this.amount < 0.01 || this.amount > 999999999999.99
        || !/^\d+(\.\d{1,2})?$/.test(String(this.amount))
        || this.months === null || !Number.isInteger(this.months) || this.months < 1 || this.months > 360) {
      this.formError.set('Saisissez un montant positif avec deux décimales au maximum et une durée de 1 à 360 mois.');
      return;
    }
    this.receipt.set(null);
    this.pending.set({ submissionId: crypto.randomUUID(), amount: this.amount, durationMonths: this.months });
  }

  submit(): void {
    const submission = this.pending();
    if (!submission || this.submitting()) return;
    this.formError.set('');
    this.submitting.set(true);
    this.api.submit(submission).subscribe({
      next: request => {
        this.receipt.set(request);
        this.pending.set(null);
        this.amount = null;
        this.months = null;
        this.submitting.set(false);
        this.reload();
      },
      error: error => {
        this.formError.set(creditError(error));
        this.submitting.set(false);
      }
    });
  }

  requestCode(): void {
    this.linking.set(true);
    this.linkError.set('');
    this.api.telegramCode().subscribe({
      next: code => {
        this.pairing.set(code);
        this.linking.set(false);
      },
      error: error => {
        this.linkError.set(creditError(error));
        this.linking.set(false);
      }
    });
  }

  unlink(): void {
    this.linking.set(true);
    this.linkError.set('');
    this.api.unlinkTelegram().subscribe({
      next: () => {
        this.linked.set(false);
        this.pairing.set(null);
        this.linking.set(false);
      },
      error: error => {
        this.linkError.set(creditError(error));
        this.linking.set(false);
      }
    });
  }
}
