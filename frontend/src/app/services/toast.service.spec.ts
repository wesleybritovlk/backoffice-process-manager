import { TestBed } from '@angular/core/testing';
import { ToastService } from './toast.service';
import { jest } from '@jest/globals';

describe('ToastService', () => {
  let service: ToastService;

  beforeEach(() => {
    jest.useFakeTimers();
    TestBed.configureTestingModule({});
    service = TestBed.inject(ToastService);
    service.toasts.set([]);
  });

  afterEach(() => {
    jest.clearAllTimers();
    jest.useRealTimers();
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });

  it('should add a toast when show is called', () => {
    service.show('success', 'Operation successful');
    const toasts = service.toasts();
    expect(toasts.length).toBe(1);
    expect(toasts[0].type).toBe('success');
    expect(toasts[0].text).toBe('Operation successful');
  });

  it('should remove toast after timeout', () => {
    service.show('error', 'Something went wrong');
    expect(service.toasts().length).toBe(1);
    jest.advanceTimersByTime(4000);
    expect(service.toasts().length).toBe(0);
  });

  it('should add toast using success shortcut', () => {
    service.success('Success message');
    expect(service.toasts()[0].type).toBe('success');
  });

  it('should add toast using error shortcut', () => {
    service.error('Error message');
    expect(service.toasts()[0].type).toBe('error');
  });

  it('should add toast using info shortcut', () => {
    service.info('Info message');
    expect(service.toasts()[0].type).toBe('info');
  });

  it('should add toast using warning shortcut', () => {
    service.warning('Warning message');
    expect(service.toasts()[0].type).toBe('warning');
  });

  it('should remove toast by id', () => {
    service.show('success', 'Message');
    const id = service.toasts()[0].id;
    service.remove(id);
    expect(service.toasts().length).toBe(0);
  });
});
