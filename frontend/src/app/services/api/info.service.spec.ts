import { TestBed } from '@angular/core/testing';
import { InfoService, Info } from './info.service';
import { HttpClient } from '@angular/common/http';
import { of } from 'rxjs';

describe('InfoService', () => {
  let service: InfoService;
  let httpMock: { get: jest.Mock };

  beforeEach(() => {
    httpMock = { get: jest.fn() };

    TestBed.configureTestingModule({
      providers: [
        InfoService,
        { provide: HttpClient, useValue: httpMock },
      ],
    });

    service = TestBed.inject(InfoService);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });

  it('should call http.get on getInfo and return data', done => {
    const mockResponse = {
      data: {
        name: 'API',
        version: '1.0',
        description: 'Test API',
        documentation_swagger: 'swagger-url',
        documentation_redoc: 'redoc-url',
        api: 'UP',
        database: 'UP',
      } as Info,
    };
    httpMock.get.mockReturnValue(of(mockResponse));

    service.getInfo().subscribe(res => {
      expect(httpMock.get).toHaveBeenCalledWith(`${service.apiUrl}`);
      expect(res).toEqual(mockResponse);
      done();
    });
  });
});
