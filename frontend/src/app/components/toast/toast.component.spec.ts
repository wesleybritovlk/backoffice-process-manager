import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ToastComponent } from './toast.component';
import { ToastService } from '../../services/toast.service';

describe('ToastComponent', () => {
  let component: ToastComponent;
  let fixture: ComponentFixture<ToastComponent>;
  let toastServiceMock: { error: jest.Mock; success: jest.Mock; info: jest.Mock };

  beforeEach(async () => {
    toastServiceMock = {
      error: jest.fn(),
      success: jest.fn(),
      info: jest.fn(),
    };

    await TestBed.configureTestingModule({
      imports: [ToastComponent],
      providers: [
        { provide: ToastService, useValue: toastServiceMock },
      ],
    }).overrideComponent(ToastComponent, {
      set: { template: '' },
    }).compileComponents();

    fixture = TestBed.createComponent(ToastComponent);
    component = fixture.componentInstance;
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should expose toastService', () => {
    expect(component.toastService).toBe(toastServiceMock);
  });

  it('should call toastService.error', () => {
    component.toastService.error('error message');
    expect(toastServiceMock.error).toHaveBeenCalledWith('error message');
  });

  it('should call toastService.success', () => {
    component.toastService.success('success message');
    expect(toastServiceMock.success).toHaveBeenCalledWith('success message');
  });

  it('should call toastService.info', () => {
    component.toastService.info('info message');
    expect(toastServiceMock.info).toHaveBeenCalledWith('info message');
  });
});
