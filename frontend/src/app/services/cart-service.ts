import { Injectable, inject, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';

export interface CartItem {
  id: number;
  groceryId: number;
  groceryName: string;
  quantity: number;
  unitPrice: number;
  totalPrice: number;
}

export interface CartResponse {
  items: CartItem[];
  cartTotal: number;
}

@Injectable({ providedIn: 'root' })
export class CartService {
  private http = inject(HttpClient);
  private url = 'http://localhost:8080/api/cart';   // through api-gateway

  count = signal(0);   // items in cart, shown on navbar badge

  // ask backend again and update the badge
  refreshCount() {
    this.getCart().subscribe({
      next: (data) => {
        let total = 0;
        for (let i = 0; i < data.items.length; i++) {
          total = total + data.items[i].quantity;
        }
        this.count.set(total);
      },
      error: () => this.count.set(0),
    });
  }

  getCart() {
    return this.http.get<CartResponse>(this.url);
  }

  addItem(groceryId: number, quantity: number) {
    return this.http.post<CartItem>(this.url, { groceryId: groceryId, quantity: quantity });
  }

  updateQuantity(id: number, quantity: number) {
    return this.http.put<CartItem>(this.url + '/' + id, { quantity: quantity });
  }

  removeItem(id: number) {
    return this.http.delete<void>(this.url + '/' + id);
  }

  clearCart() {
    return this.http.delete<void>(this.url);
  }
}
