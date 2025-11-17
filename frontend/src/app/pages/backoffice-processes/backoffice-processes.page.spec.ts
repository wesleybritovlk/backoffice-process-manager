import { ComponentFixture, TestBed } from '@angular/core/testing';

import { BackofficeProcessesPage } from './backoffice-processes.page';

describe('BackofficeProcessesPage', () => {
  let component: BackofficeProcessesPage;
  let fixture: ComponentFixture<BackofficeProcessesPage>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [BackofficeProcessesPage]
    })
    .compileComponents();

    fixture = TestBed.createComponent(BackofficeProcessesPage);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
