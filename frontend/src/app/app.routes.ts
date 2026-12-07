import { Routes } from '@angular/router';
import { Shop } from './pages/shop/shop';
import { ProductDetail } from './pages/product-detail/product-detail';
import { Groceries } from './pages/groceries/groceries';
import { Stock } from './pages/stock/stock';
import { Cart } from './pages/cart/cart';
import { Billing } from './pages/billing/billing';

export const routes: Routes = [
  { path: '', redirectTo: 'shop', pathMatch: 'full' },   // open site -> shop page
  { path: 'shop', component: Shop },
  { path: 'product/:id', component: ProductDetail },   // :id = grocery id from the url
  { path: 'cart', component: Cart },
  { path: 'orders', component: Billing },
  { path: 'admin/products', component: Groceries },
  { path: 'admin/stock', component: Stock },
];
