import { ComponentFixture, TestBed } from '@angular/core/testing';
import { PublicHomePage } from './public-home.page';
import { ModalService } from '../../services/modal.service';

describe('PublicHomePage', () => {
  let component: PublicHomePage;
  let fixture: ComponentFixture<PublicHomePage>;
  let modalServiceMock: { open: jest.Mock };

  beforeEach(async () => {
    modalServiceMock = { open: jest.fn() };

    await TestBed.configureTestingModule({
      imports: [PublicHomePage],
      providers: [
        { provide: ModalService, useValue: modalServiceMock },
      ],
    }).overrideComponent(PublicHomePage, {
      set: { template: '' },
    }).compileComponents();

    fixture = TestBed.createComponent(PublicHomePage);
    component = fixture.componentInstance;
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('openAuthModal should call modal.open with "auth"', () => {
    component.openAuthModal();
    expect(modalServiceMock.open).toHaveBeenCalledWith('auth');
  });

  it('features should contain 4 items', () => {
    expect(component.features.length).toBe(4);
  });

  it('workflow should contain 4 items', () => {
    expect(component.workflow.length).toBe(4);
  });

  it('stats should contain 3 items', () => {
    expect(component.stats.length).toBe(3);
  });
});
