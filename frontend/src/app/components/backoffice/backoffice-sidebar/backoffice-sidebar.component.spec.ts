import { ComponentFixture, TestBed } from '@angular/core/testing';
import { BackofficeSidebarComponent } from './backoffice-sidebar.component';
import { AuthService } from '../../../services/api/auth.service';
import { Router } from '@angular/router';

describe('BackofficeSidebarComponent', () => {
  let component: BackofficeSidebarComponent;
  let fixture: ComponentFixture<BackofficeSidebarComponent>;
  let authServiceMock: { logout: jest.Mock };
  let routerMock: { navigate: jest.Mock };

  beforeEach(async () => {
    authServiceMock = { logout: jest.fn() };
    routerMock = { navigate: jest.fn() };

    await TestBed.configureTestingModule({
      imports: [BackofficeSidebarComponent],
      providers: [
        { provide: AuthService, useValue: authServiceMock },
        { provide: Router, useValue: routerMock },
      ],
    })
      .overrideComponent(BackofficeSidebarComponent, {
        set: { imports: [], template: '' },
      })
      .compileComponents();

    fixture = TestBed.createComponent(BackofficeSidebarComponent);
    component = fixture.componentInstance;
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('logout should call authService.logout and router.navigate', () => {
    component.logout();
    expect(authServiceMock.logout).toHaveBeenCalled();
    expect(routerMock.navigate).toHaveBeenCalledWith(['/']);
  });
});
