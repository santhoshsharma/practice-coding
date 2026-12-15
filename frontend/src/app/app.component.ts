import { Component, OnInit, inject } from '@angular/core';
import { CurrencyPipe } from '@angular/common';
import { Observable } from 'rxjs';
import { CartApiService, Product, ShoppingCart } from './cart-api.service';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [CurrencyPipe],
  templateUrl: './app.component.html'
})
export class AppComponent implements OnInit {
  private readonly api = inject(CartApiService);
  readonly cartId = this.getCartId();
  products: Product[] = [];
  cart: ShoppingCart = { cartId: this.cartId, items: [], total: 0 };
  loading = true;
  error = '';
  notice = '';
  busyProduct = '';

  ngOnInit(): void {
    this.api.products().subscribe({
      next: (products) => {
        this.products = products;
        this.api.cart(this.cartId).subscribe({
          next: (cart) => { this.cart = cart; this.loading = false; },
          error: () => { this.error = 'Could not load your cart. Please refresh to try again.'; this.loading = false; }
        });
      },
      error: () => { this.error = 'The shop is temporarily unavailable. Please try again shortly.'; this.loading = false; }
    });
  }

  add(product: Product): void {
    this.mutate(product.id, this.api.add(this.cartId, product.id), 'Added to your cart');
  }

  changeQuantity(productId: string, quantity: number): void {
    this.mutate(productId, this.api.setQuantity(this.cartId, productId, quantity), 'Cart updated');
  }

  remove(productId: string): void {
    this.mutate(productId, this.api.remove(this.cartId, productId), 'Item removed');
  }

  quantityFor(productId: string): number {
    return this.cart.items.find((item) => item.productId === productId)?.quantity ?? 0;
  }

  productEmoji(productId: string): string {
    return this.products.find((product) => product.id === productId)?.emoji ?? '✳';
  }

  private mutate(productId: string, request: Observable<ShoppingCart>, success: string): void {
    this.busyProduct = productId;
    this.error = '';
    this.notice = '';
    request.subscribe({
      next: (cart) => { this.cart = cart; this.busyProduct = ''; this.notice = success; },
      error: () => { this.busyProduct = ''; this.error = 'That change could not be saved. Please try again.'; }
    });
  }

  private getCartId(): string {
    const key = 'cartful-cart-id';
    const existing = localStorage.getItem(key);
    if (existing) return existing;
    const created = crypto.randomUUID();
    localStorage.setItem(key, created);
    return created;
  }
}
