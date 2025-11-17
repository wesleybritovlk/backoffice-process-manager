import { ComponentFixture, TestBed } from '@angular/core/testing';

import { BackofficeEmployeesPage } from './backoffice-employees.page';

describe('BackofficeEmployeesPage', () => {
  let component: BackofficeEmployeesPage;
  let fixture: ComponentFixture<BackofficeEmployeesPage>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [BackofficeEmployeesPage]
    })
    .compileComponents();

    fixture = TestBed.createComponent(BackofficeEmployeesPage);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
