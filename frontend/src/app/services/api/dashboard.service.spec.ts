import { TestBed } from '@angular/core/testing';
import { DashboardService, DashboardResponse } from './dashboard.service';
import { HttpClient } from '@angular/common/http';
import { of } from 'rxjs';

describe('DashboardService', () => {
  let service: DashboardService;
  let httpClientMock: { get: jest.Mock };

  beforeEach(() => {
    httpClientMock = { get: jest.fn() };

    TestBed.configureTestingModule({
      providers: [
        DashboardService,
        { provide: HttpClient, useValue: httpClientMock },
      ],
    });

    service = TestBed.inject(DashboardService);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });

  it('should call http.get with the correct URL', () => {
    const expectedUrl = `${service.apiUrl}${service.version}/dashboard`;
    service.getData();
    expect(httpClientMock.get).toHaveBeenCalledWith(expectedUrl);
  });

  it('should return dashboard data from http.get', done => {
    const mockResponse = {
      data: {
        total_employees: 100,
        new_employees: 10,
        total_processes: 50,
        new_processes: 5,
        completed_processes: 30,
        open_processes: 20,
      } as DashboardResponse,
    };
    httpClientMock.get.mockReturnValue(of(mockResponse));

    service.getData().subscribe(res => {
      expect(res).toEqual(mockResponse);
      done();
    });
  });

  it('should call http.get only once per invocation', () => {
    httpClientMock.get.mockReturnValue(of({ data: {} }));
    service.getData().subscribe();
    expect(httpClientMock.get).toHaveBeenCalledTimes(1);
  });
});
