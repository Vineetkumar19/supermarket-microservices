import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { HttpErrorResponse } from '@angular/common/http';
import { StockItem, StockService } from '../../services/stock-service';
import { Grocery, GroceryService } from '../../services/grocery-service';
import { errorText } from '../../services/error-text';

@Component({
  selector: 'app-stock',
  imports: [FormsModule],
  templateUrl: './stock.html',
  styleUrl: './stock.css',
})
export class Stock implements OnInit {
  private stockService = inject(StockService);
  private groceryService = inject(GroceryService);

  stocks = signal<StockItem[]>([]);
  groceries = signal<Grocery[]>([]);   // for dropdown + names
  found = signal<StockItem | null>(null);
  message = signal('');
  error = signal('');

  filterGroceryId: number | null = null;
  searchId: number | null = null;

  // form fields (editingId null = add mode)
  editingId: number | null = null;
  formOpen = false;   // side panel open or closed
  groceryId: number | null = null;
  location = '';
  quantity: number | null = null;

  // reduce box
  reduceId: number | null = null;
  reduceQuantity: number | null = null;
  reduceRow: StockItem | null = null;   // row shown in the reduce popup

  ngOnInit() {
    this.groceryService.getAll('').subscribe({
      next: (data) => this.groceries.set(data),
      error: (err) => this.showError(err),
    });
    this.loadStocks();
  }

  loadStocks() {
    this.stockService.getAll(this.filterGroceryId).subscribe({
      next: (data) => this.stocks.set(data),
      error: (err) => this.showError(err),
    });
  }

  // grocery id -> name for the table
  groceryName(id: number): string {
    let list = this.groceries();
    for (let i = 0; i < list.length; i++) {
      if (list[i].id === id) {
        return list[i].name;
      }
    }
    return '-';
  }

  findById() {
    if (!this.searchId) {
      return;
    }
    this.stockService.getById(this.searchId).subscribe({
      next: (data) => {
        this.found.set(data);
        this.error.set('');
      },
      error: (err) => {
        this.found.set(null);
        this.showError(err);
      },
    });
  }

  save() {
    let request = { groceryId: this.groceryId!, location: this.location, quantity: this.quantity! };

    if (this.editingId == null) {
      this.stockService.create(request).subscribe({
        next: () => this.afterChange('Stock added'),
        error: (err) => this.showError(err),
      });
    } else {
      this.stockService.update(this.editingId, request).subscribe({
        next: () => this.afterChange('Stock updated'),
        error: (err) => this.showError(err),
      });
    }
  }

  // + Add stock button
  openAdd() {
    this.clearForm();
    this.formOpen = true;
  }

  // Reduce link in the table
  openReduce(stock: StockItem) {
    this.error.set('');
    this.reduceRow = stock;
    this.reduceId = stock.id;
    this.reduceQuantity = null;
  }

  closeReduce() {
    this.reduceRow = null;
    this.reduceId = null;
  }

  edit(stock: StockItem) {
    this.formOpen = true;
    this.editingId = stock.id;
    this.groceryId = stock.groceryId;
    this.location = stock.location;
    this.quantity = stock.quantity;
  }

  reduce() {
    if (!this.reduceId || !this.reduceQuantity) {
      return;
    }
    this.stockService.reduce(this.reduceId, this.reduceQuantity).subscribe({
      next: (data) => {
        this.reduceId = null;
        this.reduceRow = null;
        this.reduceQuantity = null;
        this.afterChange('Reduced, now ' + data.quantity + ' left');
      },
      error: (err) => this.showError(err),
    });
  }

  delete(stock: StockItem) {
    this.stockService.delete(stock.id).subscribe({
      next: () => this.afterChange('Stock deleted'),
      error: (err) => this.showError(err),
    });
  }

  clearForm() {
    this.formOpen = false;
    this.editingId = null;
    this.groceryId = null;
    this.location = '';
    this.quantity = null;
  }

  private afterChange(text: string) {
    this.error.set('');
    this.message.set(text);
    setTimeout(() => this.message.set(''), 3000);   // hide the message after 3 seconds
    this.clearForm();
    this.loadStocks();
  }

  private showError(err: HttpErrorResponse) {
    this.message.set('');
    this.error.set(errorText(err));
  }
}
