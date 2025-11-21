import { TestBed } from '@angular/core/testing';
import { HttpRequest } from '@angular/common/http';
import { of, throwError } from 'rxjs';
import { Router } from '@angular/router';
import { TokenService } from '../services/api/token.service';
import { authInterceptor } from './auth-interceptor';

describe('authInterceptor', () => {
  let tokenServiceMock: { getToken: jest.Mock; clearToken: jest.Mock };
  let routerMock: { navigateByUrl: jest.Mock };

  const runInterceptor = (req: HttpRequest<any>, next: any) =>
    TestBed.runInInjectionContext(() => authInterceptor(req, next));

  beforeEach(() => {
    tokenServiceMock = {
      getToken: jest.fn(),
      clearToken: jest.fn(),
    };
    routerMock = {
      navigateByUrl: jest.fn(),
    };

    TestBed.configureTestingModule({
      providers: [
        { provide: TokenService, useValue: tokenServiceMock },
        { provide: Router, useValue: routerMock },
      ],
    });
  });

  it('should be created', () => {
    const interceptor = (req: HttpRequest<any>, next: any) =>
      TestBed.runInInjectionContext(() => authInterceptor(req, next));
    expect(interceptor).toBeTruthy();
  });

  it('should add Authorization header when token exists', done => {
    tokenServiceMock.getToken.mockReturnValue('abc123');
    const req = new HttpRequest('GET', '/test');
    const next = jest.fn().mockReturnValue(of({}));

    runInterceptor(req, next).subscribe(() => {
      const calledReq = next.mock.calls[0][0];
      expect(calledReq.headers.get('Authorization')).toBe('Bearer abc123');
      done();
    });
  });

  it('should not add Authorization header when no token', done => {
    tokenServiceMock.getToken.mockReturnValue(null);
    const req = new HttpRequest('GET', '/test');
    const next = jest.fn().mockReturnValue(of({}));

    runInterceptor(req, next).subscribe(() => {
      const calledReq = next.mock.calls[0][0];
      expect(calledReq.headers.has('Authorization')).toBe(false);
      done();
    });
  });

  it('should clear token and navigate on 401 error', done => {
    tokenServiceMock.getToken.mockReturnValue('abc123');
    const req = new HttpRequest('GET', '/test');
    const next = jest.fn().mockReturnValue(throwError(() => ({ status: 401 })));

    runInterceptor(req, next).subscribe({
      error: () => {
        expect(tokenServiceMock.clearToken).toHaveBeenCalled();
        expect(routerMock.navigateByUrl).toHaveBeenCalledWith('/');
        done();
      },
    });
  });

  it('should rethrow non-401 errors', done => {
    tokenServiceMock.getToken.mockReturnValue('abc123');
    const req = new HttpRequest('GET', '/test');
    const next = jest.fn().mockReturnValue(throwError(() => ({ status: 500 })));

    runInterceptor(req, next).subscribe({
      error: (err) => {
        expect(err.status).toBe(500);
        expect(tokenServiceMock.clearToken).not.toHaveBeenCalled();
        expect(routerMock.navigateByUrl).not.toHaveBeenCalled();
        done();
      },
    });
  });
});
