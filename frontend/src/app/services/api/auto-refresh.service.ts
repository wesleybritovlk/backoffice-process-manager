import { Injectable } from '@angular/core';
import { Subscription, timer } from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class AutoRefreshService {
  private sub: Subscription | null = null;
  readonly skewMs = 30_000;

  arm(expiresInSeconds: number, callback: () => void) {
    this.cancel();
    const delay = Math.max(expiresInSeconds * 1000 - this.skewMs, 5000);
    this.sub = timer(delay).subscribe(callback);
  }

  cancel() {
    if (this.sub) {
      this.sub.unsubscribe();
      this.sub = null;
    }
  }

  cancelAll() {
    this.cancel();
  }
}
