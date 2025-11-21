import { ComponentFixture, TestBed } from '@angular/core/testing';
import { PublicFooterComponent } from './public-footer.component';

describe('PublicFooterComponent ', () => {
  let component: PublicFooterComponent;
  let fixture: ComponentFixture<PublicFooterComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [PublicFooterComponent],
    }).overrideComponent(PublicFooterComponent, {
      set: { template: '' },
    }).compileComponents();

    fixture = TestBed.createComponent(PublicFooterComponent);
    component = fixture.componentInstance;
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('year should be current year', () => {
    const currentYear = new Date().getFullYear();
    expect(component.year).toBe(currentYear);
  });
});
