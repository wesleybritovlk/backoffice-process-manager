import { Injectable } from '@angular/core';

@Injectable({
  providedIn: 'root'
})
export class TokenService {
  private getKey(type: 'token' | 'exp'): string {
    return `access_${type}`;
  }

  setToken(token: string, expiresInSeconds: number) {
    const expiresAt = Date.now() + expiresInSeconds * 1000;
    localStorage.setItem(this.getKey('token'), token);
    localStorage.setItem(this.getKey('exp'), String(expiresAt));
  }

  getToken(): string | null {
    return localStorage.getItem(this.getKey('token'));
  }

  getExpiresAt(): number | null {
    const raw = localStorage.getItem(this.getKey('exp'));
    return raw ? Number(raw) : null;
  }

  hasValidToken(): boolean {
    const token = this.getToken();
    const exp = this.getExpiresAt();
    return !!token && typeof exp === 'number' && Date.now() < exp;
  }

  clearToken() {
    localStorage.removeItem(this.getKey('token'));
    localStorage.removeItem(this.getKey('exp'));
  }
}
