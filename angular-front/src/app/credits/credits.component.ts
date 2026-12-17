import { registerLocaleData } from '@angular/common';
import localeFr from '@angular/common/locales/fr';
import { Component, inject, OnInit } from '@angular/core';
import { CreditAuthService } from '../auth/credit-auth.service';
import { CustomerCreditsComponent } from './customer-credits.component';

import { AdvisorDashboardComponent } from './advisor-dashboard.component';

registerLocaleData(localeFr);

@Component({
  selector: 'app-credits',
  imports: [CustomerCreditsComponent, AdvisorDashboardComponent],
  templateUrl: './credits.component.html'
})
export class CreditsComponent implements OnInit {
  readonly auth = inject(CreditAuthService);

  ngOnInit(): void {
    void this.auth.initialize();
  }
}
