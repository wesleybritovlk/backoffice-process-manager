import { HttpParams } from '@angular/common/http';
import { Injectable } from '@angular/core';

export type Direction = 'ASC' | 'DESC';

@Injectable({
  providedIn: 'root'
})
export class UtilsService {

  constructor() { }

  buildHttpParams(filters: { [key: string]: any }): HttpParams {
    const cleanedFilters = this.removeEmptyValues(filters);
    let params = new HttpParams();
    Object.entries(cleanedFilters).forEach(([key, value]) => {
      if (Array.isArray(value)) {
        value.forEach((val) => {
          params = params.append(key, val);
        });
      } else if (value !== null && value !== undefined) {
        params = params.set(key, value);
      }
    });
    return params;
  }

  private removeEmptyValues(filters: Record<string, any>): Record<string, any> {
    const cleaned: Record<string, any> = {};
    for (const key in filters) {
      if (!Object.prototype.hasOwnProperty.call(filters, key)) {
        continue;
      }
      const value = filters[key];
      if (Array.isArray(value)) {
        const filteredArr = value.filter((item: string) => item !== '');
        if (filteredArr.length > 0) {
          cleaned[key] = filteredArr;
        }
      } else if (value !== '' && value !== null && value !== undefined) {
        cleaned[key] = value;
      }
    }
    return cleaned;
  }
}
