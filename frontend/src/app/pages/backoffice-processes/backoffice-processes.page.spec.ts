import { ComponentFixture, TestBed } from '@angular/core/testing';
import { BackofficeProcessesPage } from './backoffice-processes.page';

describe('BackofficeProcessesPage', () => {
  let component: BackofficeProcessesPage;
  let fixture: ComponentFixture<BackofficeProcessesPage>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [BackofficeProcessesPage],
    }).overrideComponent(BackofficeProcessesPage, {
      set: { template: '' },
    }).compileComponents();

    fixture = TestBed.createComponent(BackofficeProcessesPage);
    component = fixture.componentInstance;
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
