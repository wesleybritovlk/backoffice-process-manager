import { ComponentFixture, TestBed } from '@angular/core/testing';
import { BackofficeEmployeesPage } from './backoffice-employees.page';

describe('BackofficeEmployeesPage', () => {
  let component: BackofficeEmployeesPage;
  let fixture: ComponentFixture<BackofficeEmployeesPage>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [BackofficeEmployeesPage],
    }).overrideComponent(BackofficeEmployeesPage, {
      set: { template: '' },
    }).compileComponents();

    fixture = TestBed.createComponent(BackofficeEmployeesPage);
    component = fixture.componentInstance;
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
