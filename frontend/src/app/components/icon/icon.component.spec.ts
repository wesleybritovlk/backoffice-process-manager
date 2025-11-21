import { ComponentFixture, TestBed } from '@angular/core/testing';
import { IconComponent } from './icon.component';
import { IconService } from '../../services/icon.service';

describe('IconComponent', () => {
  let component: IconComponent;
  let fixture: ComponentFixture<IconComponent>;
  let iconServiceMock: { registerIcon: jest.Mock };

  beforeEach(async () => {
    iconServiceMock = { registerIcon: jest.fn() };

    await TestBed.configureTestingModule({
      imports: [IconComponent],
      providers: [
        { provide: IconService, useValue: iconServiceMock },
      ],
    }).overrideComponent(IconComponent, {
      set: { template: '' },
    }).compileComponents();

    fixture = TestBed.createComponent(IconComponent);
    component = fixture.componentInstance;
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should have default inputs', () => {
    expect(component.icon()).toBe('');
    expect(component.size()).toBe('24');
    expect(component.alt()).toBe('');
  });

  it('ngOnInit should call registerIcon when icon is set', () => {
    jest.spyOn(component, 'icon').mockReturnValue('home');
    component.ngOnInit();
    expect(iconServiceMock.registerIcon).toHaveBeenCalledWith('home');
  });

  it('ngOnInit should not call registerIcon when icon is empty', () => {
    jest.spyOn(component, 'icon').mockReturnValue('');
    component.ngOnInit();
    expect(iconServiceMock.registerIcon).not.toHaveBeenCalled();
  });
});
