import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';

export interface StockItem {
  id: number;
  groceryId: number;
  location: string;
  quantity: number;
  lastUpdated: string;
}

// body for create / update
export interface StockRequest {
  groceryId: number;
  location: string;
  quantity: number;
}

@Injectable({ providedIn: 'root' })
export class StockService {
  private http = inject(HttpClient);
  private url = 'http://localhost:8080/api/stocks';   // through api-gateway

  getAll(groceryId: number | null) {
    if (groceryId) {
      return this.http.get<StockItem[]>(this.url + '?groceryId=' + groceryId);
    }
    return this.http.get<StockItem[]>(this.url);
  }

  getById(id: number) {
    return this.http.get<StockItem>(this.url + '/' + id);
  }

  create(request: StockRequest) {
    return this.http.post<StockItem>(this.url, request);
  }

  update(id: number, request: StockRequest) {
    return this.http.put<StockItem>(this.url + '/' + id, request);
  }

  reduce(id: number, quantity: number) {
    return this.http.patch<StockItem>(this.url + '/' + id + '/reduce?quantity=' + quantity, null);
  }

  delete(id: number) {
    return this.http.delete<void>(this.url + '/' + id);
  }
}
