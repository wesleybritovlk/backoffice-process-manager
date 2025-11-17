import { ComponentFixture, TestBed } from '@angular/core/testing';

import { BackofficeSettingsPage } from './backoffice-settings.page';

describe('BackofficeSettingsPage', () => {
  let component: BackofficeSettingsPage;
  let fixture: ComponentFixture<BackofficeSettingsPage>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [BackofficeSettingsPage]
    })
    .compileComponents();

    fixture = TestBed.createComponent(BackofficeSettingsPage);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
