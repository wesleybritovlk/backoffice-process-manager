import { ComponentFixture, TestBed } from '@angular/core/testing';
import { BackofficeHomePage } from './backoffice-home.page';
import { DashboardService } from '../../services/api/dashboard.service';
import { ToastService } from '../../services/toast.service';
import { of, throwError } from 'rxjs';

describe('BackofficeHomePage', () => {
  let component: BackofficeHomePage;
  let fixture: ComponentFixture<BackofficeHomePage>;
  let dashboardServiceMock: { getData: jest.Mock };
  let toastServiceMock: { error: jest.Mock };

  beforeEach(async () => {
    dashboardServiceMock = { getData: jest.fn() };
    toastServiceMock = { error: jest.fn() };

    await TestBed.configureTestingModule({
      imports: [BackofficeHomePage],
      providers: [
        { provide: DashboardService, useValue: dashboardServiceMock },
        { provide: ToastService, useValue: toastServiceMock },
      ],
    }).overrideComponent(BackofficeHomePage, {
      set: { template: '' },
    }).compileComponents();

    fixture = TestBed.createComponent(BackofficeHomePage);
    component = fixture.componentInstance;
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('ngOnInit should set dashboard values on success', () => {
    const mockData = {
      data: {
        total_employees: 10,
        completed_processes: 5,
        open_processes: 2,
        total_processes: 7,
        new_processes: 3,
        new_employees: 4,
      },
    };
    dashboardServiceMock.getData.mockReturnValue(of(mockData));
    component.ngOnInit();
    expect(component.totalEmployees).toBe(10);
    expect(component.completedProcesses).toBe(5);
    expect(component.openProcesses).toBe(2);
    expect(component.totalProcesses).toBe(7);
    expect(component.newProcesses).toBe(3);
    expect(component.newEmployees).toBe(4);
  });

  it('ngOnInit should call toast.error on failure', () => {
    dashboardServiceMock.getData.mockReturnValue(throwError(() => new Error('fail')));
    component.ngOnInit();
    expect(toastServiceMock.error).toHaveBeenCalledWith('Erro ao carregar dashboard');
  });
});
