import { Component, OnInit, inject, signal } from '@angular/core';
import { CurrencyPipe } from '@angular/common';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { HttpErrorResponse } from '@angular/common/http';
import { Grocery, GroceryService } from '../../services/grocery-service';
import { StockService } from '../../services/stock-service';
import { CartService } from '../../services/cart-service';
import { errorText } from '../../services/error-text';
import { productImage } from '../../services/product-images';

// one product page: opens when a card on Shop is clicked (url /product/5)
@Component({
  selector: 'app-product-detail',
  imports: [CurrencyPipe, RouterLink],
  templateUrl: './product-detail.html',
  styleUrl: './product-detail.css',
})
export class ProductDetail implements OnInit {
  private route = inject(ActivatedRoute);
  private router = inject(Router);
  private groceryService = inject(GroceryService);
  private stockService = inject(StockService);
  private cartService = inject(CartService);

  product = signal<Grocery | null>(null);
  available = signal(0);      // total stock in all locations
  quantity = signal(1);       // chosen with - / +
  message = signal('');
  error = signal('');

  ngOnInit() {
    // id comes from the url, /product/5 -> 5
    let id = Number(this.route.snapshot.paramMap.get('id'));

    // GET /api/groceries/{id}
    this.groceryService.getById(id).subscribe({
      next: (data) => this.product.set(data),
      error: (err) => this.showError(err),
    });

    // GET /api/stocks?groceryId={id} -> add up all locations
    this.stockService.getAll(id).subscribe({
      next: (stocks) => {
        let total = 0;
        for (let i = 0; i < stocks.length; i++) {
          total = total + stocks[i].quantity;
        }
        this.available.set(total);
      },
      error: (err) => this.showError(err),
    });
  }

  image(groceryId: number): string {
    return productImage(groceryId);
  }

  // quantity cannot go below 1 or above stock
  increase() {
    if (this.quantity() < this.available()) {
      this.quantity.set(this.quantity() + 1);
    }
  }

  decrease() {
    if (this.quantity() > 1) {
      this.quantity.set(this.quantity() - 1);
    }
  }

  addToCart() {
    this.addThen(false);
  }

  // Buy Now = add to cart, then go straight to cart page
  buyNow() {
    this.addThen(true);
  }

  private addThen(goToCart: boolean) {
    let p = this.product();
    if (!p) {
      return;
    }
    this.cartService.addItem(p.id, this.quantity()).subscribe({
      next: (item) => {
        this.cartService.refreshCount();   // update navbar badge
        if (goToCart) {
          this.router.navigate(['/cart']);
        } else {
          this.error.set('');
          this.message.set('Added to cart, quantity in cart: ' + item.quantity);
        }
      },
      error: (err) => this.showError(err),
    });
  }

  private showError(err: HttpErrorResponse) {
    this.message.set('');
    this.error.set(errorText(err));
  }
}
