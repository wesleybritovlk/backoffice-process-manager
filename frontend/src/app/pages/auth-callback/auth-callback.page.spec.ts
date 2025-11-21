import { ComponentFixture, TestBed } from '@angular/core/testing';
import { AuthCallbackPage } from './auth-callback.page';
import { ActivatedRoute, Router } from '@angular/router';
import { AuthService } from '../../services/api/auth.service';
import { of, throwError } from 'rxjs';

describe('AuthCallbackPage', () => {
  let component: AuthCallbackPage;
  let fixture: ComponentFixture<AuthCallbackPage>;
  let authServiceMock: { socialAuthenticate: jest.Mock };
  let routerMock: { navigate: jest.Mock };
  let activatedRouteMock: { snapshot: { paramMap: Map<string, string> } };

  beforeEach(async () => {
    authServiceMock = { socialAuthenticate: jest.fn() };
    routerMock = { navigate: jest.fn() };
    activatedRouteMock = { snapshot: { paramMap: new Map([['provider', 'google']]) } };

    await TestBed.configureTestingModule({
      imports: [AuthCallbackPage],
      providers: [
        { provide: AuthService, useValue: authServiceMock },
        { provide: Router, useValue: routerMock },
        { provide: ActivatedRoute, useValue: activatedRouteMock },
      ],
    }).overrideComponent(AuthCallbackPage, {
      set: { template: '' },
    }).compileComponents();

    fixture = TestBed.createComponent(AuthCallbackPage);
    component = fixture.componentInstance;
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should call socialAuthenticate and navigate when no window.opener', () => {
    globalThis.location.hash = '#access_token=abc123';
    authServiceMock.socialAuthenticate.mockReturnValue(of({}));
    component.ngOnInit();
    expect(authServiceMock.socialAuthenticate).toHaveBeenCalledWith({
      token: 'abc123',
      provider: 'GOOGLE',
    });
    expect(routerMock.navigate).toHaveBeenCalledWith(['/backoffice/inicio']);
  });

  it('should handle error from socialAuthenticate', () => {
    globalThis.location.hash = '#access_token=abc123';
    authServiceMock.socialAuthenticate.mockReturnValue(throwError(() => new Error('fail')));
    const spy = jest.spyOn(console, 'error').mockImplementation(() => {});
    component.ngOnInit();
    expect(spy).toHaveBeenCalledWith('Erro ao autenticar', expect.any(Error));
    spy.mockRestore();
  });

  it('should do nothing if no accessToken', () => {
    globalThis.location.hash = '';
    component.ngOnInit();
    expect(authServiceMock.socialAuthenticate).not.toHaveBeenCalled();
  });

  it('should do nothing if no provider', () => {
    activatedRouteMock.snapshot.paramMap = new Map();
    globalThis.location.hash = '#access_token=abc123';
    component.ngOnInit();
    expect(authServiceMock.socialAuthenticate).not.toHaveBeenCalled();
  });
});
