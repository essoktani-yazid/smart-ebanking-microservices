import { DatePipe } from '@angular/common';
import { Component, inject, OnInit, signal } from '@angular/core';
import { CREDIT_STATUS_LABELS, CreditApiService, creditError, CreditNotification } from './credit-api.service';

@Component({
  selector: 'app-credit-notifications',
  imports: [DatePipe],
  template: `
    <section class="mt-5 rounded-2xl border border-slate-200 bg-white" aria-labelledby="notifications">
      <div class="flex flex-wrap items-center justify-between gap-3 px-5 py-4">
        <h2 id="notifications" class="text-lg font-semibold"><i class="bi bi-bell mr-1 text-teal-700"></i> Notifications</h2>
        <button type="button" (click)="load()" [disabled]="loading()"
          class="rounded-lg border border-slate-300 px-3 py-2 text-sm font-medium hover:bg-slate-50 disabled:opacity-60">
          Actualiser les notifications
        </button>
      </div>
      @let notifications = items();
      @if (error()) {
        <p class="px-5 pb-4 text-sm text-rose-700" role="alert">{{ error() }}</p>
      } @else if (loading() && notifications === null) {
        <p class="px-5 pb-4 text-sm text-slate-600">Chargement des notifications…</p>
      } @else if (notifications?.length) {
        <ul class="divide-y divide-slate-100 border-t border-slate-100">
          @for (notification of notifications; track notification.eventId) {
            <li class="px-5 py-4">
              <span class="font-semibold text-slate-900">Demande {{ statuses[notification.status].toLowerCase() }}</span>
              <time [attr.datetime]="notification.decidedAt" class="ml-2 text-xs text-slate-500">
                {{ notification.decidedAt | date:'dd/MM/yyyy HH:mm' }}
              </time>
              <p class="mt-1 break-all font-mono text-xs text-slate-600">{{ notification.reference }}</p>
              <p class="mt-1 break-words text-sm text-slate-700">{{ notification.reason }}</p>
            </li>
          }
        </ul>
      } @else {
        <p class="px-5 pb-4 text-sm text-slate-600">Aucune notification de décision.</p>
      }
    </section>
  `
})
export class CreditNotificationsComponent implements OnInit {
  private readonly api = inject(CreditApiService);
  readonly statuses = CREDIT_STATUS_LABELS;
  readonly items = signal<CreditNotification[] | null>(null);
  readonly loading = signal(false);
  readonly error = signal('');

  ngOnInit(): void {
    this.load();
  }

  load(): void {
    this.loading.set(true);
    this.error.set('');
    this.api.notifications().subscribe({
      next: notifications => {
        this.items.set(notifications);
        this.loading.set(false);
      },
      error: error => {
        this.error.set(creditError(error));
        this.loading.set(false);
      }
    });
  }
}
