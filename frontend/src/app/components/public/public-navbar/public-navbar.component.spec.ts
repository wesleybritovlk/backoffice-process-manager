import { ComponentFixture, TestBed } from '@angular/core/testing';
import { PublicNavbarComponent } from './public-navbar.component';
import { ModalService } from '../../../services/modal.service';

describe('PublicNavbarComponent', () => {
  let component: PublicNavbarComponent;
  let fixture: ComponentFixture<PublicNavbarComponent>;
  let modalServiceMock: { open: jest.Mock };

  beforeEach(async () => {
    modalServiceMock = { open: jest.fn() };

    await TestBed.configureTestingModule({
      imports: [PublicNavbarComponent],
      providers: [
        { provide: ModalService, useValue: modalServiceMock },
      ],
    }).overrideComponent(PublicNavbarComponent, {
      set: { template: '' },
    }).compileComponents();

    fixture = TestBed.createComponent(PublicNavbarComponent);
    component = fixture.componentInstance;
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('openAuthModal should call modal.open with "auth"', () => {
    component.openAuthModal();
    expect(modalServiceMock.open).toHaveBeenCalledWith('auth');
  });
});
