import { TestBed } from '@angular/core/testing';
import { TokenService } from './token.service';

describe('TokenService', () => {
  let service: TokenService;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(TokenService);
    localStorage.clear();
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });

  it('should set and get token correctly', () => {
    service.setToken('abc123', 60);
    expect(service.getToken()).toBe('abc123');
    const exp = service.getExpiresAt();
    expect(typeof exp).toBe('number');
    expect(exp).toBeGreaterThan(Date.now());
  });

  it('should return null when no token is set', () => {
    expect(service.getToken()).toBeNull();
    expect(service.getExpiresAt()).toBeNull();
  });

  it('should validate token correctly when not expired', () => {
    service.setToken('abc123', 60);
    expect(service.hasValidToken()).toBe(true);
  });

  it('should invalidate token when expired', () => {
    const pastExp = Date.now() - 1000;
    localStorage.setItem('access_token', 'abc123');
    localStorage.setItem('access_exp', String(pastExp));
    expect(service.hasValidToken()).toBe(false);
  });

  it('should clear token and expiration', () => {
    service.setToken('abc123', 60);
    service.clearToken();
    expect(service.getToken()).toBeNull();
    expect(service.getExpiresAt()).toBeNull();
  });
});
