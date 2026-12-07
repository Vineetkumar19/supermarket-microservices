import { Component, OnInit, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { CartService } from './services/cart-service';

@Component({
  selector: 'app-root',
  imports: [RouterOutlet, RouterLink, RouterLinkActive, FormsModule],
  templateUrl: './app.html',
  styleUrl: './app.css',
})
export class App implements OnInit {
  private router = inject(Router);
  cartService = inject(CartService);   // template reads count() for badge

  searchText = '';

  ngOnInit() {
    this.cartService.refreshCount();
  }

  // navbar search -> shop page with ?q=
  search() {
    this.router.navigate(['/shop'], { queryParams: { q: this.searchText } });
  }
}
