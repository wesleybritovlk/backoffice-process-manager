import { ComponentFixture, TestBed } from '@angular/core/testing';

import { BackofficeProcessModalComponent } from './backoffice-process-modal.component';

describe('BackofficeProcessModalComponent', () => {
  let component: BackofficeProcessModalComponent;
  let fixture: ComponentFixture<BackofficeProcessModalComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [BackofficeProcessModalComponent]
    })
    .compileComponents();

    fixture = TestBed.createComponent(BackofficeProcessModalComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
