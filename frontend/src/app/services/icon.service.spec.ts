import { TestBed } from '@angular/core/testing';
import { IconService } from './icon.service';
import { MatIconRegistry } from '@angular/material/icon';
import { DomSanitizer } from '@angular/platform-browser';

describe('IconService', () => {
  let service: IconService;
  let registryMock: { addSvgIcon: jest.Mock };
  let sanitizerMock: { bypassSecurityTrustResourceUrl: jest.Mock };

  beforeEach(() => {
    registryMock = { addSvgIcon: jest.fn() };
    sanitizerMock = { bypassSecurityTrustResourceUrl: jest.fn((url: string) => url) };

    TestBed.configureTestingModule({
      providers: [
        IconService,
        { provide: MatIconRegistry, useValue: registryMock },
        { provide: DomSanitizer, useValue: sanitizerMock },
      ],
    });

    service = TestBed.inject(IconService);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });

  it('should register icon with correct path', () => {
    const iconName = 'test-icon';
    service.registerIcon(iconName);

    expect(sanitizerMock.bypassSecurityTrustResourceUrl).toHaveBeenCalledWith(
      `assets/icons/${iconName}.svg`
    );
    expect(registryMock.addSvgIcon).toHaveBeenCalledWith(
      iconName,
      `assets/icons/${iconName}.svg`
    );
  });

  it('should call addSvgIcon once per registerIcon call', () => {
    service.registerIcon('icon1');
    service.registerIcon('icon2');
    expect(registryMock.addSvgIcon).toHaveBeenCalledTimes(2);
  });
});
