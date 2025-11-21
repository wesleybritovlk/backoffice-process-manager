import { ComponentFixture, TestBed } from '@angular/core/testing';
import { BackofficeLayout } from './backoffice.layout';

describe('BackofficeLayout', () => {
  let component: BackofficeLayout;
  let fixture: ComponentFixture<BackofficeLayout>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [BackofficeLayout],
    }).overrideComponent(BackofficeLayout, {
      set: { template: '' },
    }).compileComponents();

    fixture = TestBed.createComponent(BackofficeLayout);
    component = fixture.componentInstance;
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('toggleSidebar should invert isCollapsed', () => {
    expect(component.isCollapsed).toBe(false);
    component.toggleSidebar();
    expect(component.isCollapsed).toBe(true);
    component.toggleSidebar();
    expect(component.isCollapsed).toBe(false);
  });
});
