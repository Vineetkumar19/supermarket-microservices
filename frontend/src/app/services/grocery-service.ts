import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';

export interface Grocery {
  id: number;
  name: string;
  category: string;
  price: number;
  unit: string;
}

// body for create / update
export interface GroceryRequest {
  name: string;
  category: string;
  price: number;
  unit: string;
}

@Injectable({ providedIn: 'root' })
export class GroceryService {
  private http = inject(HttpClient);
  private url = 'http://localhost:8080/api/groceries';   // through api-gateway

  getAll(category: string) {
    if (category) {
      return this.http.get<Grocery[]>(this.url + '?category=' + category);
    }
    return this.http.get<Grocery[]>(this.url);
  }

  getById(id: number) {
    return this.http.get<Grocery>(this.url + '/' + id);
  }

  create(request: GroceryRequest) {
    return this.http.post<Grocery>(this.url, request);
  }

  update(id: number, request: GroceryRequest) {
    return this.http.put<Grocery>(this.url + '/' + id, request);
  }

  delete(id: number) {
    return this.http.delete<void>(this.url + '/' + id);
  }
}
