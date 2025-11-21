import { ComponentFixture, TestBed } from '@angular/core/testing';
import { BackofficeSettingsPage } from './backoffice-settings.page';

describe('BackofficeSettingsPage', () => {
  let component: BackofficeSettingsPage;
  let fixture: ComponentFixture<BackofficeSettingsPage>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [BackofficeSettingsPage],
    }).overrideComponent(BackofficeSettingsPage, {
      set: { template: '' },
    }).compileComponents();

    fixture = TestBed.createComponent(BackofficeSettingsPage);
    component = fixture.componentInstance;
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
