import { ComponentFixture, TestBed } from '@angular/core/testing';

import { PublicFooterInfoComponent } from './public-footer-info.component';

describe('PublicFooterInfoComponent', () => {
  let component: PublicFooterInfoComponent;
  let fixture: ComponentFixture<PublicFooterInfoComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [PublicFooterInfoComponent]
    })
    .compileComponents();

    fixture = TestBed.createComponent(PublicFooterInfoComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
