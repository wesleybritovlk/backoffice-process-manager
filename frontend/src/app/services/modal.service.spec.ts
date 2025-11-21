import { TestBed } from '@angular/core/testing';
import { ModalService } from './modal.service';

describe('ModalService', () => {
  let service: ModalService;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(ModalService);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });

  it('should ensure a new signal is created when key does not exist', () => {
    const signal1 = service.ensure('modal1');
    expect(signal1()).toBe(false);
    service.open('modal1');
    expect(signal1()).toBe(true);
  });

  it('should return the same signal for the same key', () => {
    const signal1 = service.ensure('modal2');
    const signal2 = service.ensure('modal2');
    expect(signal1).toBe(signal2);
  });

  it('should open a modal and set signal to true', () => {
    const state = service.visible('modal3');
    expect(state()).toBe(false);
    service.open('modal3');
    expect(state()).toBe(true);
  });

  it('should close a modal and set signal to false', () => {
    const state = service.visible('modal4');
    service.open('modal4');
    expect(state()).toBe(true);
    service.close('modal4');
    expect(state()).toBe(false);
  });

  it('should toggle open and close correctly', () => {
    const state = service.visible('modal5');
    service.open('modal5');
    expect(state()).toBe(true);
    service.close('modal5');
    expect(state()).toBe(false);
    service.open('modal5');
    expect(state()).toBe(true);
  });
});
