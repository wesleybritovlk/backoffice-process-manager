import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { environment } from '../../../environments/environment';
import { Direction, UtilsService } from '../utils.service';
import { Response, ResponsePage } from './common.response';

export type Urgency = 'LOW' | 'MEDIUM' | 'HIGH' | 'CRITICAL';
export type Status = 'OPEN' | 'IN_PROGRESS' | 'COMPLETED' | 'CANCELLED' | 'EXPIRED';

export interface CreateProcess {
  title: string;
  description: string;
  urgency?: Urgency;
  expires_at?: string;
}

export interface UpdateProcess {
  id: string;
  status: Status;
  urgency?: Urgency;
  expires_at?: string;
}

export interface ProcessParameters {
  page: number;
  size: number;
  status?: Status;
  urgency?: Urgency;
  search?: string;
  direction: Direction;
}

export interface ProcessResponse {
  id: string;
  created_by: string;
  created_by_name: string;
  updated_by: string;
  updated_by_name: string;
  title: string;
  description: string;
  status: Status;
  urgency: Urgency;
  expires_at: string;
  created_at: string;
  updated_at: string;
}

@Injectable({
  providedIn: 'root'
})
export class ProcessService {
  readonly apiUrl = environment.api_url;
  readonly http = inject(HttpClient);
  readonly utils = inject(UtilsService);
  readonly version = '/api/v1';
  readonly path = '/auth';

  constructor() { }

  createProcess(body: CreateProcess) {
    return this.http.post<Response<ProcessResponse>>(
      `${this.apiUrl}${this.version}/processes`,
      body
    );
  }

  getProcesses(filters: ProcessParameters) {
    return this.http.get<ResponsePage<ProcessResponse>>(
      `${this.apiUrl}${this.version}/processes`,
      { params: this.utils.buildHttpParams(filters) }
    );
  }

  getProcessById(id: string) {
    return this.http.get<Response<ProcessResponse>>(
      `${this.apiUrl}${this.version}/processes/${id}`
    );
  }

  updateProcess(body: UpdateProcess) {
    return this.http.put<Response<ProcessResponse>>(
      `${this.apiUrl}${this.version}/processes`,
      body
    );
  }

  deleteProcess(id: string) {
    return this.http.delete<{ message: string }>(
      `${this.apiUrl}${this.version}/processes/${id}`
    );
  }
}
