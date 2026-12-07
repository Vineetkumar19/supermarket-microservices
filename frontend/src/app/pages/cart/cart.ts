import { Component, OnInit, inject, signal } from '@angular/core';
import { CurrencyPipe } from '@angular/common';
import { RouterLink } from '@angular/router';
import { HttpErrorResponse } from '@angular/common/http';
import { CartItem, CartService } from '../../services/cart-service';
import { Bill, BillingService } from '../../services/billing-service';
import { errorText } from '../../services/error-text';
import { productImage } from '../../services/product-images';

@Component({
  selector: 'app-cart',
  imports: [CurrencyPipe, RouterLink],
  templateUrl: './cart.html',
  styleUrl: './cart.css',
})
export class Cart implements OnInit {
  private cartService = inject(CartService);
  private billingService = inject(BillingService);

  items = signal<CartItem[]>([]);
  cartTotal = signal(0);
  placedBill = signal<Bill | null>(null);   // set after checkout
  error = signal('');

  ngOnInit() {
    this.loadCart();
  }

  loadCart() {
    this.cartService.getCart().subscribe({
      next: (data) => {
        this.items.set(data.items);
        this.cartTotal.set(data.cartTotal);
        this.cartService.refreshCount();
      },
      error: (err) => this.showError(err),
    });
  }

  image(groceryId: number): string {
    return productImage(groceryId);
  }

  totalQuantity(): number {
    let total = 0;
    let list = this.items();
    for (let i = 0; i < list.length; i++) {
      total = total + list[i].quantity;
    }
    return total;
  }

  increase(item: CartItem) {
    this.changeQuantity(item, item.quantity + 1);
  }

  // going below 1 removes the item
  decrease(item: CartItem) {
    if (item.quantity <= 1) {
      this.removeItem(item);
    } else {
      this.changeQuantity(item, item.quantity - 1);
    }
  }

  private changeQuantity(item: CartItem, quantity: number) {
    this.cartService.updateQuantity(item.id, quantity).subscribe({
      next: () => this.afterChange(),
      error: (err) => this.showError(err),
    });
  }

  removeItem(item: CartItem) {
    this.cartService.removeItem(item.id).subscribe({
      next: () => this.afterChange(),
      error: (err) => this.showError(err),
    });
  }

  clearCart() {
    this.cartService.clearCart().subscribe({
      next: () => this.afterChange(),
      error: (err) => this.showError(err),
    });
  }

  checkout() {
    this.billingService.checkout().subscribe({
      next: (bill) => {
        this.placedBill.set(bill);
        this.afterChange();
      },
      error: (err) => this.showError(err),
    });
  }

  private afterChange() {
    this.error.set('');
    this.loadCart();
  }

  private showError(err: HttpErrorResponse) {
    this.error.set(errorText(err));
  }
}
