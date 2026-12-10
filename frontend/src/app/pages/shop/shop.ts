import { Component, OnInit, inject, signal } from '@angular/core';
import { CurrencyPipe } from '@angular/common';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { HttpErrorResponse } from '@angular/common/http';
import { Grocery, GroceryService } from '../../services/grocery-service';
import { StockItem, StockService } from '../../services/stock-service';
import { CartService } from '../../services/cart-service';
import { errorText } from '../../services/error-text';
import { productImage } from '../../services/product-images';

@Component({
  selector: 'app-shop',
  imports: [CurrencyPipe, RouterLink],
  templateUrl: './shop.html',
  styleUrl: './shop.css',
})
export class Shop implements OnInit {
  private groceryService = inject(GroceryService);
  private stockService = inject(StockService);
  private cartService = inject(CartService);
  private route = inject(ActivatedRoute);

  groceries = signal<Grocery[]>([]);
  stocks = signal<StockItem[]>([]);
  query = signal('');              // text from navbar search
  selectedCategory = signal('');   // '' = all
  message = signal('');
  error = signal('');

  ngOnInit() {
    // read ?q= every time navbar search changes it
    this.route.queryParamMap.subscribe((params) => {
      let q = params.get('q');
      if (q) {
        this.query.set(q);
      } else {
        this.query.set('');
      }
    });

    this.groceryService.getAll('').subscribe({
      next: (data) => this.groceries.set(data),
      error: (err) => this.showError(err),
    });
    this.stockService.getAll(null).subscribe({
      next: (data) => this.stocks.set(data),
      error: (err) => this.showError(err),
    });
  }

  // unique categories for the filter chips
  categories(): string[] {
    let list: string[] = [];
    let all = this.groceries();
    for (let i = 0; i < all.length; i++) {
      if (!list.includes(all[i].category)) {
        list.push(all[i].category);
      }
    }
    return list;
  }

  // groceries after search + category filter
  visibleGroceries(): Grocery[] {
    let result: Grocery[] = [];
    let all = this.groceries();
    let q = this.query().toLowerCase();

    for (let i = 0; i < all.length; i++) {
      let g = all[i];
      let matchText = g.name.toLowerCase().includes(q) || g.category.toLowerCase().includes(q);
      let matchCategory = this.selectedCategory() === '' || g.category === this.selectedCategory();
      if (matchText && matchCategory) {
        result.push(g);
      }
    }
    return result;
  }

  // total quantity of this grocery in all locations
  available(groceryId: number): number {
    let total = 0;
    let all = this.stocks();
    for (let i = 0; i < all.length; i++) {
      if (all[i].groceryId === groceryId) {
        total = total + all[i].quantity;
      }
    }
    return total;
  }

  image(groceryId: number): string {
    return productImage(groceryId);
  }

  // icon when product has no photo
  icon(category: string): string {
    let c = category.toLowerCase();
    if (c.includes('dairy')) {
      return '🥛';
    } else if (c.includes('fruit')) {
      return '🍎';
    } else if (c.includes('veg')) {
      return '🥦';
    } else if (c.includes('grain') || c.includes('rice')) {
      return '🌾';
    } else if (c.includes('bakery') || c.includes('bread')) {
      return '🍞';
    } else if (c.includes('drink') || c.includes('beverage')) {
      return '🧃';
    } else if (c.includes('pulse') || c.includes('dal')) {
      return '🫘';
    } else if (c.includes('oil')) {
      return '🫒';
    }
    return '🛍️';
  }

  pickCategory(category: string) {
    this.selectedCategory.set(category);
  }

  clearSearch() {
    this.query.set('');
  }

  addToCart(grocery: Grocery) {
    this.cartService.addItem(grocery.id, 1).subscribe({
      next: (item) => {
        this.error.set('');
        this.message.set(grocery.name + ' added to cart (qty ' + item.quantity + ')');
        setTimeout(() => this.message.set(''), 3000);   // hide the message after 3 seconds
        this.cartService.refreshCount();
      },
      error: (err) => this.showError(err),
    });
  }

  private showError(err: HttpErrorResponse) {
    this.message.set('');
    this.error.set(errorText(err));
  }
}
