import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';

export interface BillItem {
  groceryId: number;
  groceryName: string;
  quantity: number;
  unitPrice: number;
  totalPrice: number;
}

export interface Bill {
  id: number;
  billNo: string;
  totalItems: number;
  totalAmount: number;
  createdAt: string;
  items: BillItem[];
}

@Injectable({ providedIn: 'root' })
export class BillingService {
  private http = inject(HttpClient);
  private url = 'http://localhost:8080/api/billing';   // through api-gateway

  checkout() {
    return this.http.post<Bill>(this.url + '/checkout', null);
  }

  getAll() {
    return this.http.get<Bill[]>(this.url);
  }

  getById(id: number) {
    return this.http.get<Bill>(this.url + '/' + id);
  }
}
