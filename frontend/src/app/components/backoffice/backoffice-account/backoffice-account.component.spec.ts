import { ComponentFixture, TestBed } from '@angular/core/testing';
import { BackofficeAccountComponent } from './backoffice-account.component';
import { UserService } from '../../../services/api/user.service';
import { ModalService } from '../../../services/modal.service';
import { ToastService } from '../../../services/toast.service';
import { of, throwError } from 'rxjs';

describe('BackofficeAccountComponent', () => {
  let component: BackofficeAccountComponent;
  let fixture: ComponentFixture<BackofficeAccountComponent>;
  let userServiceMock: {
    getOne: jest.Mock;
    updateUser: jest.Mock;
    deleteUser: jest.Mock;
  };
  let toastMock: { success: jest.Mock; error: jest.Mock };
  let modalMock: { visible: jest.Mock };

  beforeEach(async () => {
    userServiceMock = {
      getOne: jest.fn(),
      updateUser: jest.fn(),
      deleteUser: jest.fn(),
    };
    toastMock = { success: jest.fn(), error: jest.fn() };
    modalMock = { visible: jest.fn().mockReturnValue({ set: jest.fn() }) };

    await TestBed.configureTestingModule({
      imports: [BackofficeAccountComponent],
      providers: [
        { provide: UserService, useValue: userServiceMock },
        { provide: ToastService, useValue: toastMock },
        { provide: ModalService, useValue: modalMock },
      ],
    }).compileComponents();

    fixture = TestBed.createComponent(BackofficeAccountComponent);
    component = fixture.componentInstance;
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('ngOnInit should set user, fullName and imageBase64', () => {
    const mockUser = { data: { full_name: 'John Doe', image_url: 'img.jpg' } };
    userServiceMock.getOne.mockReturnValue(of(mockUser));

    component.ngOnInit();

    expect(component.user()).toEqual(mockUser.data);
    expect(component.fullName()).toBe('John Doe');
    expect(component.imageBase64()).toBe('img.jpg');
  });

  it('onFileSelected should show error if file is not jpeg', () => {
    const file = new File([''], 'file.png', { type: 'image/png' });
    const event = { target: { files: [file] } } as any;
    component.onFileSelected(event);
    expect(toastMock.error).toHaveBeenCalledWith('Apenas imagens JPG são permitidas');
  });

  it('save should show error if fullName is empty', () => {
    component.fullName.set('');
    component.save();
    expect(toastMock.error).toHaveBeenCalledWith('Nome não pode estar vazio');
  });

  it('save should update user and show success', () => {
    component.fullName.set('John Doe');
    userServiceMock.updateUser.mockReturnValue(of({ data: { full_name: 'John Doe' } }));

    component.save();

    expect(component.user()?.full_name).toBe('John Doe');
    expect(component.isLoading()).toBe(false);
    expect(toastMock.success).toHaveBeenCalledWith('Conta atualizada com sucesso!');
  });

  it('save should handle error and show toast', () => {
    component.fullName.set('John Doe');
    userServiceMock.updateUser.mockReturnValue(throwError(() => ({ error: { message: 'fail' } })));

    component.save();

    expect(component.isLoading()).toBe(false);
    expect(toastMock.error).toHaveBeenCalledWith('fail');
  });

  it('confirmDelete should delete user and show success', () => {
    userServiceMock.deleteUser.mockReturnValue(of({}));
    component.confirmDelete();
    expect(component.isLoading()).toBe(false);
    expect(toastMock.success).toHaveBeenCalledWith('Conta excluída com sucesso!');
  });

  it('confirmDelete should handle error and show toast', () => {
    userServiceMock.deleteUser.mockReturnValue(throwError(() => ({ error: { message: 'delete fail' } })));
    component.confirmDelete();
    expect(component.isLoading()).toBe(false);
    expect(toastMock.error).toHaveBeenCalledWith('delete fail');
  });
});
