import { ComponentFixture, TestBed } from '@angular/core/testing';
import { BackofficeCommentModalComponent } from './backoffice-comment-modal.component';
import { CommentService } from '../../../services/api/comment.service';
import { ToastService } from '../../../services/toast.service';
import { ModalService } from '../../../services/modal.service';
import { of, throwError } from 'rxjs';

describe('BackofficeCommentModalComponent', () => {
  let component: BackofficeCommentModalComponent;
  let fixture: ComponentFixture<BackofficeCommentModalComponent>;
  let commentServiceMock: {
    getComments: jest.Mock;
    createComment: jest.Mock;
    deleteComment: jest.Mock;
  };
  let toastMock: { success: jest.Mock; error: jest.Mock };
  let modalMock: { visible: jest.Mock };

  beforeEach(async () => {
    commentServiceMock = {
      getComments: jest.fn(),
      createComment: jest.fn(),
      deleteComment: jest.fn(),
    };
    toastMock = { success: jest.fn(), error: jest.fn() };
    modalMock = { visible: jest.fn().mockReturnValue({ set: jest.fn() }) };

    await TestBed.configureTestingModule({
      imports: [BackofficeCommentModalComponent],
      providers: [
        { provide: CommentService, useValue: commentServiceMock },
        { provide: ToastService, useValue: toastMock },
        { provide: ModalService, useValue: modalMock },
      ],
    }).compileComponents();

    fixture = TestBed.createComponent(BackofficeCommentModalComponent);
    component = fixture.componentInstance;
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('resetComments should clear state', () => {
    component.comments.set([{ id: '1' } as any]);
    component.page = 5;
    component.hasMore = false;
    component.isLoading = true;

    component.resetComments();

    expect(component.comments().length).toBe(0);
    expect(component.page).toBe(0);
    expect(component.hasMore).toBe(true);
    expect(component.isLoading).toBe(false);
  });

  it('onReplyComment should toggle reply state', () => {
    const comment = { id: 'c3', created_by_name: 'User' } as any;
    component.onReplyComment(comment);
    expect(component.repliedTo()).toBe('c3');
    expect(component.repliedToName()).toBe('User');

    component.onReplyComment(comment);
    expect(component.repliedTo()).toBeUndefined();
    expect(component.repliedToName()).toBeUndefined();
  });

  it('openConfirmDelete should set selectedComment and open modal', () => {
    const comment = { id: 'c4' } as any;
    component.openConfirmDelete(comment);
    expect(component.selectedComment()).toBe(comment);
    expect(modalMock.visible).toHaveBeenCalledWith('confirm-del-comment');
  });

  it('confirmDelete should delete comment and show success', () => {
    const comment = { id: 'c5' } as any;
    component.selectedComment.set(comment);
    commentServiceMock.deleteComment.mockReturnValue(of({}));

    component.confirmDelete();

    expect(component.comments().find(c => c.id === 'c5')).toBeUndefined();
    expect(component.selectedComment()).toBeNull();
    expect(component.isLoading).toBe(false);
    expect(toastMock.success).toHaveBeenCalledWith('Comentário excluído com sucesso!');
  });

  it('confirmDelete should handle error', () => {
    const comment = { id: 'c6' } as any;
    component.selectedComment.set(comment);
    commentServiceMock.deleteComment.mockReturnValue(throwError(() => ({ error: { message: 'delete fail' } })));

    component.confirmDelete();

    expect(component.isLoading).toBe(false);
    expect(toastMock.error).toHaveBeenCalledWith('delete fail');
  });

  it('loadComments should early return if processId is null', () => {
    jest.spyOn(component, 'processId').mockReturnValue(null);
    component.loadComments();
    expect(commentServiceMock.getComments).not.toHaveBeenCalled();
  });

  it('loadComments success should update comments and page', () => {
    jest.spyOn(component, 'processId').mockReturnValue('123');
    commentServiceMock.getComments.mockReturnValue(of({ data: [{ id: 'c1' }], is_last: false }));
    component.loadComments();
    expect(component.comments()[0].id).toBe('c1');
    expect(component.page).toBe(1);
    expect(component.hasMore).toBe(true);
  });

  it('sendComment should early return if processId is null', () => {
    component.newMessage = 'hello';
    jest.spyOn(component, 'processId').mockReturnValue(null);
    component.sendComment();
    expect(commentServiceMock.createComment).not.toHaveBeenCalled();
  });

  it('sendComment success should add comment and reset fields', () => {
    component.newMessage = 'hello';
    jest.spyOn(component, 'processId').mockReturnValue('123');
    commentServiceMock.createComment.mockReturnValue(of({ data: { id: 'c7' } }));
    component.sendComment();
    expect(component.comments()[0].id).toBe('c7');
    expect(component.newMessage).toBe('');
    expect(toastMock.success).toHaveBeenCalledWith('Comentário enviado com sucesso!');
  });

  it('sendComment error should call toast.error with custom message', () => {
    component.newMessage = 'hello';
    jest.spyOn(component, 'processId').mockReturnValue('123');
    commentServiceMock.createComment.mockReturnValue(throwError(() => ({ error: { message: 'fail send' } })));
    component.sendComment();
    expect(toastMock.error).toHaveBeenCalledWith('fail send');
  });

  it('loadComments should handle error and call toast.error', () => {
    jest.spyOn(component, 'processId').mockReturnValue('123');
    commentServiceMock.getComments.mockReturnValue(throwError(() => new Error('fail')));
    component.loadComments();
    expect(toastMock.error).toHaveBeenCalledWith('Erro ao carregar comentários');
    expect(component.isLoading).toBe(false);
  });

  it('confirmDelete should early return if no selectedComment', () => {
    component.selectedComment.set(null);
    const spy = jest.spyOn(commentServiceMock, 'deleteComment');
    component.confirmDelete();
    expect(spy).not.toHaveBeenCalled();
  });

  it('confirmDelete should early return if isLoading is true', () => {
    const comment = { id: 'c10' } as any;
    component.selectedComment.set(comment);
    component.isLoading = true;
    const spy = jest.spyOn(commentServiceMock, 'deleteComment');
    component.confirmDelete();
    expect(spy).not.toHaveBeenCalled();
  });

});
