import { TestBed } from '@angular/core/testing';
import { UserService, UpdateUser, UserParameters } from './user.service';
import { HttpClient } from '@angular/common/http';
import { UtilsService } from '../utils.service';

describe('UserService', () => {
  let service: UserService;
  let httpMock: { get: jest.Mock; put: jest.Mock; delete: jest.Mock };
  let utilsMock: { buildHttpParams: jest.Mock };

  beforeEach(() => {
    httpMock = {
      get: jest.fn(),
      put: jest.fn(),
      delete: jest.fn(),
    };
    utilsMock = {
      buildHttpParams: jest.fn().mockReturnValue({}),
    };

    TestBed.configureTestingModule({
      providers: [
        UserService,
        { provide: HttpClient, useValue: httpMock },
        { provide: UtilsService, useValue: utilsMock },
      ],
    });

    service = TestBed.inject(UserService);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });

  it('should call http.get on getUsers with params', () => {
    const filters: UserParameters = { page: 1, size: 10, direction: 'ASC' as any };
    service.getUsers(filters);
    expect(utilsMock.buildHttpParams).toHaveBeenCalledWith(filters);
    expect(httpMock.get).toHaveBeenCalledWith(
      `${service.apiUrl}${service.version}/users/all`,
      { params: {} }
    );
  });

  it('should call http.get on getOne', () => {
    service.getOne();
    expect(httpMock.get).toHaveBeenCalledWith(
      `${service.apiUrl}${service.version}/users`
    );
  });

  it('should call http.put on updateUser', () => {
    const body: UpdateUser = { full_name: 'John Doe' };
    service.updateUser(body);
    expect(httpMock.put).toHaveBeenCalledWith(
      `${service.apiUrl}${service.version}/users`,
      body
    );
  });

  it('should call http.delete on deleteUser', () => {
    service.deleteUser();
    expect(httpMock.delete).toHaveBeenCalledWith(
      `${service.apiUrl}${service.version}/users`
    );
  });
});
