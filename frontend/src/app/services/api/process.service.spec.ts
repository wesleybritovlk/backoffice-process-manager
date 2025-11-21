import { TestBed } from '@angular/core/testing';
import { ProcessService, CreateProcess, UpdateProcess, ProcessParameters } from './process.service';
import { HttpClient } from '@angular/common/http';
import { UtilsService } from '../utils.service';

describe('ProcessService', () => {
  let service: ProcessService;
  let httpMock: { get: jest.Mock; post: jest.Mock; put: jest.Mock; delete: jest.Mock };
  let utilsMock: { buildHttpParams: jest.Mock };

  beforeEach(() => {
    httpMock = {
      get: jest.fn(),
      post: jest.fn(),
      put: jest.fn(),
      delete: jest.fn(),
    };
    utilsMock = {
      buildHttpParams: jest.fn().mockReturnValue({}),
    };

    TestBed.configureTestingModule({
      providers: [
        ProcessService,
        { provide: HttpClient, useValue: httpMock },
        { provide: UtilsService, useValue: utilsMock },
      ],
    });

    service = TestBed.inject(ProcessService);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });

  it('should call http.post on createProcess', () => {
    const body: CreateProcess = { title: 't', description: 'd' };
    service.createProcess(body);
    expect(httpMock.post).toHaveBeenCalledWith(
      `${service.apiUrl}${service.version}/processes`,
      body
    );
  });

  it('should call http.get on getProcesses with params', () => {
    const filters: ProcessParameters = { page: 1, size: 10, direction: 'ASC' as any };
    service.getProcesses(filters);
    expect(utilsMock.buildHttpParams).toHaveBeenCalledWith(filters);
    expect(httpMock.get).toHaveBeenCalledWith(
      `${service.apiUrl}${service.version}/processes`,
      { params: {} }
    );
  });

  it('should call http.get on getProcessById', () => {
    service.getProcessById('123');
    expect(httpMock.get).toHaveBeenCalledWith(
      `${service.apiUrl}${service.version}/processes/123`
    );
  });

  it('should call http.put on updateProcess', () => {
    const body: UpdateProcess = { id: '123', status: 'OPEN' };
    service.updateProcess(body);
    expect(httpMock.put).toHaveBeenCalledWith(
      `${service.apiUrl}${service.version}/processes`,
      body
    );
  });

  it('should call http.delete on deleteProcess', () => {
    service.deleteProcess('123');
    expect(httpMock.delete).toHaveBeenCalledWith(
      `${service.apiUrl}${service.version}/processes/123`
    );
  });
});
