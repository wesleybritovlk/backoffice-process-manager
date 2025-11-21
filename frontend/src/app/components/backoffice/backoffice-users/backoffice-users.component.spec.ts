import { ComponentFixture, TestBed } from '@angular/core/testing';
import { BackofficeUsersComponent } from './backoffice-users.component';
import { UserService } from '../../../services/api/user.service';
import { ToastService } from '../../../services/toast.service';
import { of, throwError } from 'rxjs';

describe('BackofficeUsersComponent', () => {
  let component: BackofficeUsersComponent;
  let fixture: ComponentFixture<BackofficeUsersComponent>;
  let userServiceMock: { getUsers: jest.Mock };
  let toastMock: { error: jest.Mock };

  beforeEach(async () => {
    userServiceMock = { getUsers: jest.fn() };
    toastMock = { error: jest.fn() };

    await TestBed.configureTestingModule({
      imports: [BackofficeUsersComponent],
      providers: [
        { provide: UserService, useValue: userServiceMock },
        { provide: ToastService, useValue: toastMock },
      ],
    }).compileComponents();

    fixture = TestBed.createComponent(BackofficeUsersComponent);
    component = fixture.componentInstance;
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('loadUsers should set users and totalPages', () => {
    const mockResponse = { data: [{ id: '1' }], total_pages: 3 };
    userServiceMock.getUsers.mockReturnValue(of(mockResponse));
    component.loadUsers();
    expect(component.users()[0].id).toBe('1');
    expect(component.totalPages()).toBe(3);
    expect(component.isLoading()).toBe(false);
  });

  it('loadUsers should handle error', () => {
    userServiceMock.getUsers.mockReturnValue(throwError(() => ({})));
    component.loadUsers();
    expect(component.isLoading()).toBe(false);
    expect(toastMock.error).toHaveBeenCalledWith('Ocorreu um erro ao carregar os usuários');
  });

  it('goToPreviousPage should decrement currentPage and reload', () => {
    component.currentPage.set(1);
    const spy = jest.spyOn(component, 'loadUsers').mockImplementation(() => {});
    component.goToPreviousPage();
    expect(component.currentPage()).toBe(0);
    expect(spy).toHaveBeenCalled();
  });

  it('goToNextPage should increment currentPage and reload', () => {
    component.currentPage.set(0);
    component.totalPages.set(2);
    const spy = jest.spyOn(component, 'loadUsers').mockImplementation(() => {});
    component.goToNextPage();
    expect(component.currentPage()).toBe(1);
    expect(spy).toHaveBeenCalled();
  });

  it('goToPreviousPage should not go below 0', () => {
    component.currentPage.set(0);
    const spy = jest.spyOn(component, 'loadUsers').mockImplementation(() => {});
    component.goToPreviousPage();
    expect(component.currentPage()).toBe(0);
    expect(spy).not.toHaveBeenCalled();
  });

  it('goToNextPage should not exceed totalPages - 1', () => {
    component.currentPage.set(1);
    component.totalPages.set(2);
    const spy = jest.spyOn(component, 'loadUsers').mockImplementation(() => {});
    component.goToNextPage();
    expect(component.currentPage()).toBe(1);
    expect(spy).not.toHaveBeenCalled();
  });
});
