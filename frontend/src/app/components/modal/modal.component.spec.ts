import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ModalComponent } from './modal.component';

describe('ModalComponent ', () => {
  let component: ModalComponent;
  let fixture: ComponentFixture<ModalComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [ModalComponent],
    }).overrideComponent(ModalComponent, {
      set: { template: '' },
    }).compileComponents();

    fixture = TestBed.createComponent(ModalComponent);
    component = fixture.componentInstance;
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should have default inputs', () => {
    expect(component.isModalOpen()).toBe(false);
    expect(component.title()).toBe('');
    expect(component.showHeader()).toBe(true);
    expect(component.size()).toBe('base');
  });

  it('close should set isModalOpen to false', () => {
    component.isModalOpen.set(true);
    component.close();
    expect(component.isModalOpen()).toBe(false);
  });
});
