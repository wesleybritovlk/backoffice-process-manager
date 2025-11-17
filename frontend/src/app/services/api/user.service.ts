import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { environment } from '../../../environments/environment';
import { Direction, UtilsService } from '../utils.service';
import { Response, ResponsePage } from './common.response';

export interface UpdateUser {
  full_name: string;
  image_url?: string;
}

export interface UserParameters {
  page: number;
  size: number;
  direction: Direction;
  search?: string;
}

export interface UserResponse {
  id: string;
  email: string;
  full_name: string;
  image_url: string;
  created_at: string;
  its_me: boolean
}

@Injectable({
  providedIn: 'root'
})
export class UserService {
  readonly apiUrl = environment.api_url;
  readonly http = inject(HttpClient);
  readonly utils = inject(UtilsService);
  readonly version = '/api/v1';
  readonly path = '/auth';

  constructor() { }

  getUsers(filters: UserParameters) {
    return this.http.get<ResponsePage<UserResponse>>(
      `${this.apiUrl}${this.version}/users/all`,
      { params: this.utils.buildHttpParams(filters) }
    );
  }

  getOne() {
    return this.http.get<Response<UserResponse>>(
      `${this.apiUrl}${this.version}/users`
    );
  }

  updateUser(body: UpdateUser) {
    return this.http.put<Response<UserResponse>>(
      `${this.apiUrl}${this.version}/users`,
      body
    );
  }

  deleteUser() {
    return this.http.delete<{ message: string }>(
      `${this.apiUrl}${this.version}/users`
    );
  }
}
