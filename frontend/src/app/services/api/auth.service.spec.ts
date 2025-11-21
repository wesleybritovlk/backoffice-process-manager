import { TestBed } from '@angular/core/testing';
import { AuthService, AuthResponse, SocialRequest } from './auth.service';
import { HttpClient } from '@angular/common/http';
import { TokenService } from './token.service';
import { AutoRefreshService } from './auto-refresh.service';
import { of } from 'rxjs';

describe('AuthService', () => {
  let service: AuthService;
  let httpMock: { get: jest.Mock; post: jest.Mock };
  let tokenServiceMock: {
    clearToken: jest.Mock;
    setToken: jest.Mock;
    getToken: jest.Mock;
    hasValidToken: jest.Mock;
  };
  let autoRefreshMock: { arm: jest.Mock; cancel: jest.Mock };

  beforeEach(() => {
    httpMock = {
      get: jest.fn(),
      post: jest.fn(),
    };
    tokenServiceMock = {
      clearToken: jest.fn(),
      setToken: jest.fn(),
      getToken: jest.fn(),
      hasValidToken: jest.fn(),
    };
    autoRefreshMock = {
      arm: jest.fn(),
      cancel: jest.fn(),
    };

    TestBed.configureTestingModule({
      providers: [
        AuthService,
        { provide: HttpClient, useValue: httpMock },
        { provide: TokenService, useValue: tokenServiceMock },
        { provide: AutoRefreshService, useValue: autoRefreshMock },
      ],
    });

    service = TestBed.inject(AuthService);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });

  it('should call http.get on socialUrl and return data', done => {
    httpMock.get.mockReturnValue(of({ data: 'url' }));
    service.socialUrl('GOOGLE').subscribe(res => {
      expect(res).toBe('url');
      expect(httpMock.get).toHaveBeenCalled();
      done();
    });
  });

  it('should clear token and call http.post on socialAuthenticate', done => {
    const body: SocialRequest = { provider: 'GOOGLE', token: 't' };
    const response: AuthResponse = { access_token: 'abc', expires_in: 100 };
    httpMock.post.mockReturnValue(of({ data: response }));
    service.socialAuthenticate(body).subscribe(res => {
      expect(tokenServiceMock.clearToken).toHaveBeenCalled();
      expect(httpMock.post).toHaveBeenCalled();
      expect(tokenServiceMock.setToken).toHaveBeenCalledWith('abc', 100);
      expect(autoRefreshMock.arm).toHaveBeenCalled();
      expect(res).toEqual(response);
      done();
    });
  });

  it('should call http.get on refreshToken and update token', done => {
    tokenServiceMock.getToken.mockReturnValue('abc');
    const response: AuthResponse = { access_token: 'xyz', expires_in: 200 };
    httpMock.get.mockReturnValue(of({ data: response }));
    service.refreshToken().subscribe(res => {
      expect(httpMock.get).toHaveBeenCalled();
      expect(tokenServiceMock.setToken).toHaveBeenCalledWith('xyz', 200);
      expect(autoRefreshMock.arm).toHaveBeenCalled();
      expect(res).toEqual(response);
      done();
    });
  });

  it('should clear token and cancel autoRefresh on logout', () => {
    service.logout();
    expect(tokenServiceMock.clearToken).toHaveBeenCalled();
    expect(autoRefreshMock.cancel).toHaveBeenCalled();
  });

  it('should return isLoggedIn from tokenService', () => {
    tokenServiceMock.hasValidToken.mockReturnValue(true);
    expect(service.isLoggedIn()).toBe(true);
  });
});
