import { ComponentFixture, TestBed } from '@angular/core/testing';
import { PublicFooterInfoComponent } from './public-footer-info.component';
import { InfoService } from '../../../services/api/info.service';
import { of, throwError } from 'rxjs';

describe('PublicFooterInfoComponent', () => {
  let component: PublicFooterInfoComponent;
  let fixture: ComponentFixture<PublicFooterInfoComponent>;
  let infoServiceMock: { getInfo: jest.Mock };

  beforeEach(async () => {
    infoServiceMock = { getInfo: jest.fn() };

    await TestBed.configureTestingModule({
      imports: [PublicFooterInfoComponent],
      providers: [
        { provide: InfoService, useValue: infoServiceMock },
      ],
    }).overrideComponent(PublicFooterInfoComponent, {
      set: { template: '' },
    }).compileComponents();

    fixture = TestBed.createComponent(PublicFooterInfoComponent);
    component = fixture.componentInstance;
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('ngOnInit should set apiStatus UP and dbStatus UP when response database is UP', () => {
    infoServiceMock.getInfo.mockReturnValue(of({ data: { database: 'UP' } }));
    component.ngOnInit();
    expect(component.apiStatus()).toBe('UP');
    expect(component.dbStatus()).toBe('UP');
  });

  it('ngOnInit should set apiStatus UP and dbStatus DOWN when response database is not UP', () => {
    infoServiceMock.getInfo.mockReturnValue(of({ data: { database: 'DOWN' } }));
    component.ngOnInit();
    expect(component.apiStatus()).toBe('UP');
    expect(component.dbStatus()).toBe('DOWN');
  });

  it('ngOnInit should set apiStatus DOWN and dbStatus DOWN on error', () => {
    infoServiceMock.getInfo.mockReturnValue(throwError(() => ({})));
    component.ngOnInit();
    expect(component.apiStatus()).toBe('DOWN');
    expect(component.dbStatus()).toBe('DOWN');
  });
});
