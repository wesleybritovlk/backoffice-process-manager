import { TestBed } from '@angular/core/testing';
import { AutoRefreshService } from './auto-refresh.service';
import { jest } from '@jest/globals';

describe('AutoRefreshService', () => {
  let service: AutoRefreshService;

  beforeEach(() => {
    jest.useFakeTimers();
    TestBed.configureTestingModule({});
    service = TestBed.inject(AutoRefreshService);
  });

  afterEach(() => {
    jest.clearAllTimers();
    jest.useRealTimers();
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });

  it('should schedule callback with arm', () => {
    const callback = jest.fn();
    service.arm(10, callback);
    jest.advanceTimersByTime(5000);
    expect(callback).toHaveBeenCalled();
  });

  it('should use minimum delay of 5000ms when expiresInSeconds is very small', () => {
    const callback = jest.fn();
    service.arm(1, callback);
    jest.advanceTimersByTime(4000);
    expect(callback).not.toHaveBeenCalled();
    jest.advanceTimersByTime(1000);
    expect(callback).toHaveBeenCalled();
  });

  it('should cancel subscription', () => {
    const callback = jest.fn();
    service.arm(1, callback);
    service.cancel();
    jest.advanceTimersByTime(1000);
    expect(callback).not.toHaveBeenCalled();
  });

  it('should cancelAll subscription', () => {
    const callback = jest.fn();
    service.arm(1, callback);
    service.cancelAll();
    jest.advanceTimersByTime(1000);
    expect(callback).not.toHaveBeenCalled();
  });
});
