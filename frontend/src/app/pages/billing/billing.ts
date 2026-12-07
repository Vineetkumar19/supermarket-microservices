import { Component, OnInit, inject, signal } from '@angular/core';
import { CurrencyPipe, DatePipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Bill, BillingService } from '../../services/billing-service';
import { errorText } from '../../services/error-text';

@Component({
  selector: 'app-billing',
  imports: [DatePipe, CurrencyPipe],
  templateUrl: './billing.html',
  styleUrl: './billing.css',
})
export class Billing implements OnInit {
  private billingService = inject(BillingService);

  bills = signal<Bill[]>([]);
  selected = signal<Bill | null>(null);   // order opened with View details
  error = signal('');

  ngOnInit() {
    this.billingService.getAll().subscribe({
      next: (data) => this.bills.set(data),
      error: (err) => this.showError(err),
    });
  }

  view(id: number) {
    // same order clicked again -> close it
    let current = this.selected();
    if (current && current.id === id) {
      this.selected.set(null);
      return;
    }
    this.billingService.getById(id).subscribe({
      next: (data) => this.selected.set(data),
      error: (err) => this.showError(err),
    });
  }

  private showError(err: HttpErrorResponse) {
    this.error.set(errorText(err));
  }
}
