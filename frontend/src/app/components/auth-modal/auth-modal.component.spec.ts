import { ComponentFixture, TestBed } from '@angular/core/testing';
import { AuthModalComponent } from './auth-modal.component';
import { AuthService } from '../../services/api/auth.service';
import { Router } from '@angular/router';
import { ModalService } from '../../services/modal.service';
import { ToastService } from '../../services/toast.service';
import { of } from 'rxjs';

describe('AuthModalComponent', () => {
  let component: AuthModalComponent;
  let fixture: ComponentFixture<AuthModalComponent>;
  let authMock: { socialUrl: jest.Mock };
  let routerMock: { navigate: jest.Mock };
  let modalMock: { close: jest.Mock };
  let toastMock: { success: jest.Mock };

  beforeEach(async () => {
    authMock = { socialUrl: jest.fn() };
    routerMock = { navigate: jest.fn() };
    modalMock = { close: jest.fn() };
    toastMock = { success: jest.fn() };

    await TestBed.configureTestingModule({
      imports: [AuthModalComponent],
      providers: [
        { provide: AuthService, useValue: authMock },
        { provide: Router, useValue: routerMock },
        { provide: ModalService, useValue: modalMock },
        { provide: ToastService, useValue: toastMock },
      ],
    }).compileComponents();

    fixture = TestBed.createComponent(AuthModalComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should handle SOCIAL_AUTH_SUCCESS message', () => {
    component.ngOnInit();
    const event = new MessageEvent('message', {
      origin: globalThis.location.origin,
      data: { type: 'SOCIAL_AUTH_SUCCESS' },
    });
    globalThis.dispatchEvent(event);

    expect(modalMock.close).toHaveBeenCalledWith('auth');
    expect(routerMock.navigate).toHaveBeenCalledWith(['/backoffice/inicio']);
    expect(toastMock.success).toHaveBeenCalledWith('Login realizado com sucesso!');
  });

  it('should ignore messages from other origins', () => {
    component.ngOnInit();
    const event = new MessageEvent('message', {
      origin: 'https://malicious.com',
      data: { type: 'SOCIAL_AUTH_SUCCESS' },
    });
    globalThis.dispatchEvent(event);

    expect(modalMock.close).not.toHaveBeenCalled();
    expect(routerMock.navigate).not.toHaveBeenCalled();
    expect(toastMock.success).not.toHaveBeenCalled();
  });

  it('should call auth.socialUrl with GOOGLE and open window', () => {
    const url = 'http://google-auth';
    authMock.socialUrl.mockReturnValue(of(url));
    const openSpy = jest.spyOn(globalThis, 'open').mockImplementation(() => null);

    component.signInGoogle();

    expect(authMock.socialUrl).toHaveBeenCalledWith('GOOGLE');
    expect(openSpy).toHaveBeenCalledWith(url, 'oauthWindow', 'width=600,height=600');
    openSpy.mockRestore();
  });

  it('should call auth.socialUrl with MICROSOFT and open window', () => {
    const url = 'http://microsoft-auth';
    authMock.socialUrl.mockReturnValue(of(url));
    const openSpy = jest.spyOn(globalThis, 'open').mockImplementation(() => null);

    component.signInMicrosoft();

    expect(authMock.socialUrl).toHaveBeenCalledWith('MICROSOFT');
    expect(openSpy).toHaveBeenCalledWith(url, 'oauthWindow', 'width=600,height=600');
    openSpy.mockRestore();
  });
});
