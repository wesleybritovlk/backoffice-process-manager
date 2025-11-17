import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { environment } from '../../../environments/environment';
import { Direction, UtilsService } from '../utils.service';
import { Response, ResponsePage } from './common.response';

export interface CreateComment {
  message: string;
  replied_to?: string;
}

export interface UpdateComment {
  id: string;
  message: string;
}

export interface CommentParameters {
  page: number;
  size: number;
  direction: Direction;
  processId?: string;
}

export interface CommentResponse {
  id: string;
  process_id: string;
  created_by: string;
  created_by_name: string;
  message: string;
  replied_to: string;
  replied_to_name: string;
  seen_at: string;
  created_at: string;
  updated_at: string;
  its_me: boolean;
}

@Injectable({
  providedIn: 'root'
})
export class CommentService {
  readonly apiUrl = environment.api_url;
  readonly http = inject(HttpClient);
  readonly utils = inject(UtilsService);
  readonly version = '/api/v1';
  readonly path = '/auth';

  constructor() { }

  createComment(body: CreateComment, processId: string) {
    return this.http.post<Response<CommentResponse>>(
      `${this.apiUrl}${this.version}/comments/${processId}`,
      body
    );
  }

  getComments(filters: CommentParameters) {
    return this.http.get<ResponsePage<CommentResponse>>(
      `${this.apiUrl}${this.version}/comments`,
      { params: this.utils.buildHttpParams(filters) }
    );
  }

  getCommentById(id: string) {
    return this.http.get<Response<CommentResponse>>(
      `${this.apiUrl}${this.version}/comments/${id}`
    );
  }

  updateComment(body: UpdateComment) {
    return this.http.put<Response<CommentResponse>>(
      `${this.apiUrl}${this.version}/comments`,
      body
    );
  }

  deleteComment(id: string) {
    return this.http.delete<{ message: string }>(
      `${this.apiUrl}${this.version}/comments/${id}`
    );
  }
}
