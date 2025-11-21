import { TestBed } from '@angular/core/testing';
import { CommentService, CreateComment, UpdateComment, CommentParameters } from './comment.service';
import { HttpClient } from '@angular/common/http';
import { UtilsService } from '../utils.service';

describe('CommentService', () => {
  let service: CommentService;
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
        CommentService,
        { provide: HttpClient, useValue: httpMock },
        { provide: UtilsService, useValue: utilsMock },
      ],
    });

    service = TestBed.inject(CommentService);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });

  it('should call http.post on createComment', () => {
    const body: CreateComment = { message: 'Hello' };
    service.createComment(body, 'process123');
    expect(httpMock.post).toHaveBeenCalledWith(
      `${service.apiUrl}${service.version}/comments/process123`,
      body
    );
  });

  it('should call http.get on getComments with params', () => {
    const filters: CommentParameters = { page: 1, size: 10, direction: 'ASC' as any };
    service.getComments(filters);
    expect(utilsMock.buildHttpParams).toHaveBeenCalledWith(filters);
    expect(httpMock.get).toHaveBeenCalledWith(
      `${service.apiUrl}${service.version}/comments`,
      { params: {} }
    );
  });

  it('should call http.get on getCommentById', () => {
    service.getCommentById('comment123');
    expect(httpMock.get).toHaveBeenCalledWith(
      `${service.apiUrl}${service.version}/comments/comment123`
    );
  });

  it('should call http.put on updateComment', () => {
    const body: UpdateComment = { id: 'comment123', message: 'Updated message' };
    service.updateComment(body);
    expect(httpMock.put).toHaveBeenCalledWith(
      `${service.apiUrl}${service.version}/comments`,
      body
    );
  });

  it('should call http.delete on deleteComment', () => {
    service.deleteComment('comment123');
    expect(httpMock.delete).toHaveBeenCalledWith(
      `${service.apiUrl}${service.version}/comments/comment123`
    );
  });
});
