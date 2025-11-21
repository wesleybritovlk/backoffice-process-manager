import { DatePipe } from '@angular/common';
import { AfterViewInit, Component, ElementRef, input, signal, viewChild } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { CommentParameters, CommentResponse, CommentService } from '../../../services/api/comment.service';
import { ToastService } from '../../../services/toast.service';
import { IconComponent } from "../../icon/icon.component";
import { SpinnerComponent } from "../../spinner/spinner.component";
import { ModalComponent } from "../../modal/modal.component";
import { ModalService } from '../../../services/modal.service';

@Component({
  selector: 'app-backoffice-comment-modal',
  templateUrl: './backoffice-comment-modal.component.html',
  styleUrl: './backoffice-comment-modal.component.scss',
  standalone: true,
  imports: [FormsModule, DatePipe, IconComponent, SpinnerComponent, ModalComponent]
})
export class BackofficeCommentModalComponent implements AfterViewInit {
  listRef = viewChild<ElementRef<HTMLElement>>('listRef');
  topSentinel = viewChild<ElementRef<HTMLElement>>('topSentinel');

  comments = signal<CommentResponse[]>([]);
  processId = input<string | null>();
  selectedComment = signal<CommentResponse | null>(null);

  page = 0;
  size = 10;
  hasMore = true;
  isLoading = false;
  newMessage = '';
  repliedTo = signal<string | undefined>(undefined);
  repliedToName = signal<string | undefined>(undefined);

  private observer?: IntersectionObserver;

  constructor(
    private readonly commentService: CommentService,
    private readonly toast: ToastService,
    public readonly modal: ModalService
  ) { }

  ngAfterViewInit(): void {
    const listEl = this.listRef()?.nativeElement;
    const sentinelEl = this.topSentinel()?.nativeElement;

    if (listEl && sentinelEl) {
      this.observer = new IntersectionObserver(entries => {
        if (entries[0].isIntersecting && !this.isLoading && this.hasMore) {
          this.loadComments();
        }
      }, { root: listEl, threshold: 0.1 });

      this.observer.observe(sentinelEl);
    }
  }

  public resetComments() {
    this.comments.set([]);
    this.page = 0;
    this.hasMore = true;
    this.isLoading = false;
  }

  public loadComments(): void {
    if (this.isLoading || !this.hasMore) return;
    const id = this.processId();
    if (!id) return;
    this.isLoading = true;
    const params: CommentParameters = {
      page: this.page,
      size: this.size,
      direction: 'DESC',
      processId: id
    };
    const listEl = this.listRef()?.nativeElement;
    const oldHeight = listEl?.scrollHeight ?? 0;
    const oldTop = listEl?.scrollTop ?? 0;
    this.commentService.getComments(params).subscribe({
      next: ({ data, is_last }) => {
        this.comments.update(prev => [...prev, ...data]);
        this.page++;
        this.hasMore = !is_last;
        this.isLoading = false;

        setTimeout(() => {
          const newHeight = listEl?.scrollHeight ?? oldHeight;
          if (listEl) listEl.scrollTop = newHeight - oldHeight + oldTop;
        });
      },
      error: () => {
        this.isLoading = false;
        this.toast.error('Erro ao carregar comentários');
      }
    });
  }

  sendComment(): void {
    if (!this.newMessage.trim()) return;
    const id = this.processId();
    if (!id) return;
    this.commentService.createComment({ message: this.newMessage, replied_to: this.repliedTo() }, id).subscribe({
      next: ({ data }) => {
        this.comments.update(prev => [data, ...prev]);
        this.newMessage = '';
        this.repliedTo.set(undefined);
        this.repliedToName.set(undefined);
        setTimeout(() => {
          const el = this.listRef()?.nativeElement;
          if (el) el.scrollTop = 0;
        });
        this.toast.success('Comentário enviado com sucesso!');
      },
      error: (err) => {
        const message = err?.error?.message || 'Ocorreu um erro inesperado. Tente novamente mais tarde.';
        this.toast.error(message);
      }
    });
  }

  onReplyComment(comment: CommentResponse) {
    if (this.repliedTo() === comment.id) {
      this.repliedTo.set(undefined);
      this.repliedToName.set(undefined);
    } else {
      this.repliedTo.set(comment.id);
      this.repliedToName.set(comment.created_by_name);
    }
  }

  openConfirmDelete(comment: CommentResponse) {
    this.selectedComment.set(comment);
    this.modal.visible('confirm-del-comment').set(true);
  }

  confirmDelete(): void {
    const comment = this.selectedComment();
    if (!comment || this.isLoading) return;

    this.isLoading = true;
    this.commentService.deleteComment(comment.id).subscribe({
      next: () => {
        this.comments.update(prev => prev.filter(c => c.id !== comment.id));
        this.modal.visible('confirm-del-comment').set(false);
        this.selectedComment.set(null);
        this.isLoading = false;
        this.toast.success('Comentário excluído com sucesso!');
      },
      error: (err) => {
        this.isLoading = false;
        const message = err?.error?.message || 'Ocorreu um erro inesperado. Tente novamente mais tarde.';
        this.toast.error(message);
      }
    });
  }

}
