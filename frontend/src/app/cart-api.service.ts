import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface Product {
  id: string;
  name: string;
  description: string;
  price: number;
  emoji: string;
}

export interface CartLine {
  productId: string;
  name: string;
  unitPrice: number;
  quantity: number;
  lineTotal: number;
}

export interface ShoppingCart {
  cartId: string;
  items: CartLine[];
  total: number;
}

@Injectable({ providedIn: 'root' })
export class CartApiService {
  private readonly http = inject(HttpClient);

  products(): Observable<Product[]> {
    return this.http.get<Product[]>('/api/products');
  }

  cart(cartId: string): Observable<ShoppingCart> {
    return this.http.get<ShoppingCart>(`/api/cart/${encodeURIComponent(cartId)}`);
  }

  add(cartId: string, productId: string, quantity = 1): Observable<ShoppingCart> {
    return this.http.post<ShoppingCart>(`/api/cart/${encodeURIComponent(cartId)}/items`, { productId, quantity });
  }

  setQuantity(cartId: string, productId: string, quantity: number): Observable<ShoppingCart> {
    return this.http.put<ShoppingCart>(
      `/api/cart/${encodeURIComponent(cartId)}/items/${encodeURIComponent(productId)}`,
      { quantity }
    );
  }

  remove(cartId: string, productId: string): Observable<ShoppingCart> {
    return this.http.delete<ShoppingCart>(
      `/api/cart/${encodeURIComponent(cartId)}/items/${encodeURIComponent(productId)}`
    );
  }
}
