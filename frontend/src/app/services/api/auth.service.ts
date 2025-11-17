import { HttpClient, HttpHeaders } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { map, Observable, tap } from 'rxjs';
import { environment } from '../../../environments/environment';
import { Response } from './common.response';
import { TokenService } from './token.service';
import { AutoRefreshService } from './auto-refresh.service';



export interface AuthResponse {
  access_token: string;
  expires_in: number;
}

export interface SocialRequest {
  provider: 'GOOGLE' | 'MICROSOFT';
  token: string;
}

export interface AuthRequest {
  full_name: string;
  email: string;
  password: string;
  image_url: string;
  provider: string;
}

@Injectable({
  providedIn: 'root'
})
export class AuthService {
  readonly tokens = inject(TokenService);
  readonly autoRefreshs = inject(AutoRefreshService);
  readonly apiUrl = environment.api_url;
  readonly http = inject(HttpClient);
  readonly version = '/api/v1';
  readonly path = '/auth';

  constructor() { }

  socialUrl(provider: 'GOOGLE' | 'MICROSOFT'): Observable<string> {
    const callbackUrl = `${globalThis.location.origin}/oauth/${provider.toLowerCase()}`;
    return this.http.get<{ data: string }>(
      `${this.apiUrl}${this.version}${this.path}/social`,
      { params: { provider, callbackUrl } }
    ).pipe(
      map(res => res.data)
    );
  }

  socialAuthenticate(body: SocialRequest): Observable<AuthResponse> {
    this.tokens.clearToken();
    return this.http.post<Response<AuthResponse>>(`${this.apiUrl}${this.version}${this.path}/social`, body)
      .pipe(
        map(res => res.data),
        tap(token => {
          this.tokens.setToken(token.access_token, token.expires_in);
          this.autoRefreshs.arm(token.expires_in, () => this.refreshToken().subscribe());
        })
      );
  }

  refreshToken(): Observable<AuthResponse> {
    const current = this.tokens.getToken();
    const headers = current
      ? new HttpHeaders({ Authorization: `Bearer ${current}` })
      : new HttpHeaders();
    return this.http.get<Response<AuthResponse>>(`${this.apiUrl}${this.version}${this.path}/refresh`, { headers })
      .pipe(
        map(res => res.data),
        tap(token => {
          this.tokens.setToken(token.access_token, token.expires_in);
          this.autoRefreshs.arm(token.expires_in, () => this.refreshToken().subscribe());
        })
      );
  }

  logout(): void {
    this.tokens.clearToken();
    this.autoRefreshs.cancel();
  }

  isLoggedIn(): boolean {
    return this.tokens.hasValidToken();
  }
}
