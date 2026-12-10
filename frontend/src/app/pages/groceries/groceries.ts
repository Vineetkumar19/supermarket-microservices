import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { HttpErrorResponse } from '@angular/common/http';
import { Grocery, GroceryService } from '../../services/grocery-service';
import { errorText } from '../../services/error-text';

@Component({
  selector: 'app-groceries',
  imports: [FormsModule],
  templateUrl: './groceries.html',
  styleUrl: './groceries.css',
})
export class Groceries implements OnInit {
  private groceryService = inject(GroceryService);

  groceries = signal<Grocery[]>([]);
  categories = signal<string[]>([]);   // for the filter dropdown
  found = signal<Grocery | null>(null);
  message = signal('');
  error = signal('');

  // filter and search boxes
  filterCategory = '';
  searchId: number | null = null;

  // form fields (editingId null = add mode)
  editingId: number | null = null;
  formOpen = false;   // side panel open or closed
  name = '';
  category = '';
  price: number | null = null;
  unit = 'KG';
  units = ['KG', 'G', 'L', 'ML', 'PCS'];

  ngOnInit() {
    this.loadGroceries();
  }

  loadGroceries() {
    this.groceryService.getAll(this.filterCategory).subscribe({
      next: (data) => {
        this.groceries.set(data);
        // full list only when no filter, so dropdown keeps all categories
        if (!this.filterCategory) {
          this.categories.set(this.uniqueCategories(data));
        }
      },
      error: (err) => this.showError(err),
    });
  }

  private uniqueCategories(list: Grocery[]): string[] {
    let result: string[] = [];
    for (let i = 0; i < list.length; i++) {
      if (!result.includes(list[i].category)) {
        result.push(list[i].category);
      }
    }
    return result;
  }

  findById() {
    if (!this.searchId) {
      return;
    }
    this.groceryService.getById(this.searchId).subscribe({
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
    let request = { name: this.name, category: this.category, price: this.price!, unit: this.unit };

    if (this.editingId == null) {
      this.groceryService.create(request).subscribe({
        next: (data) => this.afterSave('Added ' + data.name),
        error: (err) => this.showError(err),
      });
    } else {
      this.groceryService.update(this.editingId, request).subscribe({
        next: (data) => this.afterSave('Updated ' + data.name),
        error: (err) => this.showError(err),
      });
    }
  }

  // fill the form with this row
  // + Add product button
  openAdd() {
    this.clearForm();
    this.formOpen = true;
  }

  edit(grocery: Grocery) {
    this.formOpen = true;
    this.editingId = grocery.id;
    this.name = grocery.name;
    this.category = grocery.category;
    this.price = grocery.price;
    this.unit = grocery.unit;
  }

  delete(grocery: Grocery) {
    this.groceryService.delete(grocery.id).subscribe({
      next: () => {
        this.showMessage('Deleted ' + grocery.name);
        this.loadGroceries();
      },
      error: (err) => this.showError(err),
    });
  }

  clearForm() {
    this.formOpen = false;
    this.editingId = null;
    this.name = '';
    this.category = '';
    this.price = null;
    this.unit = 'KG';
  }

  private afterSave(text: string) {
    this.showMessage(text);
    this.clearForm();
    this.loadGroceries();
  }

  private showMessage(text: string) {
    this.error.set('');
    this.message.set(text);
    setTimeout(() => this.message.set(''), 3000);   // hide the message after 3 seconds
  }

  private showError(err: HttpErrorResponse) {
    this.message.set('');
    this.error.set(errorText(err));
  }
}
