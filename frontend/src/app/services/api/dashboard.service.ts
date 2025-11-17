import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { environment } from '../../../environments/environment';
import { Response } from './common.response';

export interface DashboardResponse {
  total_employees: number;
  new_employees: number;
  total_processes: number;
  new_processes: number;
  completed_processes: number;
  open_processes: number;
}

@Injectable({
  providedIn: 'root'
})
export class DashboardService {
  readonly apiUrl = environment.api_url;
  readonly http = inject(HttpClient);
  readonly version = '/api/v1';
  readonly path = '/auth';

  constructor() { }

  getData() {
    return this.http.get<Response<DashboardResponse>>(
      `${this.apiUrl}${this.version}/dashboard`
    );
  }
}
