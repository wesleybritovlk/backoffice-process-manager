import { ComponentFixture, TestBed } from '@angular/core/testing';

import { BackofficeProcessTableComponent } from './backoffice-process-table.component';

describe('BackofficeProcessTableComponent', () => {
  let component: BackofficeProcessTableComponent;
  let fixture: ComponentFixture<BackofficeProcessTableComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [BackofficeProcessTableComponent]
    })
    .compileComponents();

    fixture = TestBed.createComponent(BackofficeProcessTableComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
