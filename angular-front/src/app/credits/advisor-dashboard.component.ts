import { CurrencyPipe, DatePipe, DecimalPipe } from '@angular/common';
import { Component, inject, OnInit, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { CREDIT_STATUS_LABELS, CreditApiService, CreditDashboard, creditError, CreditRequest } from './credit-api.service';

@Component({
  selector: 'app-advisor-dashboard',
  imports: [CurrencyPipe, DatePipe, DecimalPipe, FormsModule],
  templateUrl: './advisor-dashboard.component.html'
})
export class AdvisorDashboardComponent implements OnInit {
  private readonly api = inject(CreditApiService);
  readonly statuses = CREDIT_STATUS_LABELS;
  readonly dashboard = signal<CreditDashboard | null>(null);
  readonly selected = signal<CreditRequest | null>(null);
  readonly loading = signal(false);
  readonly saving = signal(false);
  readonly filterError = signal('');
  readonly decisionError = signal('');
  readonly message = signal('');
  from = '';
  to = '';
  reason = '';

  ngOnInit(): void {
    this.load();
  }

  load(): void {
    if (this.loading()) return;
    this.filterError.set('');
    if (this.from && this.to && this.from > this.to) {
      this.filterError.set('La date de début doit précéder la date de fin.');
      return;
    }
    this.loading.set(true);
    this.api.dashboard(this.from, this.to).subscribe({
      next: dashboard => {
        this.dashboard.set(dashboard);
        this.loading.set(false);
      },
      error: error => {
        this.filterError.set(creditError(error));
        this.loading.set(false);
      }
    });
  }

  reset(): void {
    this.from = '';
    this.to = '';
    this.load();
  }

  select(request: CreditRequest): void {
    this.reason = '';
    this.decisionError.set('');
    this.message.set('');
    this.selected.set(request);
  }

  decide(status: 'ACCEPTED' | 'REFUSED'): void {
    const selected = this.selected();
    if (!selected || this.saving()) return;
    const reason = this.reason.trim();
    if (!reason || reason.length > 500) {
      this.decisionError.set('Renseignez un motif de 1 à 500 caractères.');
      return;
    }
    this.saving.set(true);
    this.decisionError.set('');
    this.api.decide(selected.reference, status, reason).subscribe({
      next: request => {
        this.message.set(`Décision enregistrée pour ${request.reference}.`);
        this.selected.set(null);
        this.saving.set(false);
        this.load();
      },
      error: error => {
        this.decisionError.set(creditError(error));
        this.saving.set(false);
      }
    });
  }
}
