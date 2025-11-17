import { ComponentFixture, TestBed } from '@angular/core/testing';

import { BackofficeCommentModalComponent } from './backoffice-comment-modal.component';

describe('BackofficeCommentModalComponent', () => {
  let component: BackofficeCommentModalComponent;
  let fixture: ComponentFixture<BackofficeCommentModalComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [BackofficeCommentModalComponent]
    })
    .compileComponents();

    fixture = TestBed.createComponent(BackofficeCommentModalComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
