import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ConfirmDeleteModalComponent } from './confirm-delete-modal.component';

describe('ConfirmDeleteModalComponent', () => {
  let component: ConfirmDeleteModalComponent;
  let fixture: ComponentFixture<ConfirmDeleteModalComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [ConfirmDeleteModalComponent],
    }).overrideComponent(ConfirmDeleteModalComponent, {
      set: { template: '' },
    }).compileComponents();

    fixture = TestBed.createComponent(ConfirmDeleteModalComponent);
    component = fixture.componentInstance;
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should have default inputs', () => {
    expect(component.target()).toBe('');
    expect(component.isLoading()).toBe(false);
  });

  it('should emit confirm', () => {
    const spy = jest.fn();
    component.confirm.subscribe(spy);
    component.confirm.emit();
    expect(spy).toHaveBeenCalled();
  });

  it('should emit cancel', () => {
    const spy = jest.fn();
    component.cancel.subscribe(spy);
    component.cancel.emit();
    expect(spy).toHaveBeenCalled();
  });
});
