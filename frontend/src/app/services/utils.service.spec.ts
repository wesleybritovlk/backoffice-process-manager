import { TestBed } from '@angular/core/testing';
import { UtilsService } from './utils.service';

describe('UtilsService', () => {
  let service: UtilsService;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(UtilsService);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });

  it('should build HttpParams with simple key-value pairs', () => {
    const filters = { name: 'John', age: 30 };
    const params = service.buildHttpParams(filters);
    expect(params.get('name')).toBe('John');
    expect(params.get('age')).toBe('30');
  });

  it('should ignore empty string, null, and undefined values', () => {
    const filters = { name: '', age: null, city: undefined, country: 'Brazil' };
    const params = service.buildHttpParams(filters);
    expect(params.get('country')).toBe('Brazil');
    expect(params.get('name')).toBeNull();
    expect(params.get('age')).toBeNull();
    expect(params.get('city')).toBeNull();
  });

  it('should handle arrays and append multiple values', () => {
    const filters = { tags: ['angular', 'jest', ''] };
    const params = service.buildHttpParams(filters);
    const values = params.getAll('tags');
    expect(values).toEqual(['angular', 'jest']);
  });

  it('should return empty HttpParams when all values are empty', () => {
    const filters = { a: '', b: null, c: undefined, d: [] };
    const params = service.buildHttpParams(filters);
    expect(params.keys().length).toBe(0);
  });

  it('should overwrite non-array values with set', () => {
    const filters = { key: 'first' };
    let params = service.buildHttpParams(filters);
    expect(params.get('key')).toBe('first');

    const filters2 = { key: 'second' };
    params = service.buildHttpParams(filters2);
    expect(params.get('key')).toBe('second');
  });
});
