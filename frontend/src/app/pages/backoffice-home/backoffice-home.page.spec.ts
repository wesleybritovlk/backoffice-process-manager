import { ComponentFixture, TestBed } from '@angular/core/testing';

import { BackofficeHomePage } from './backoffice-home.page';

describe('BackofficeHomePage', () => {
  let component: BackofficeHomePage;
  let fixture: ComponentFixture<BackofficeHomePage>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [BackofficeHomePage]
    })
    .compileComponents();

    fixture = TestBed.createComponent(BackofficeHomePage);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
