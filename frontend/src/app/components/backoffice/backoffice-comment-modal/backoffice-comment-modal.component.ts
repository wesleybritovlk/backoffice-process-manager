import { ModalService } from './../../../services/modal.service';
import { DatePipe } from '@angular/common';
import { Component, input, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { CommentParameters, CommentResponse, CommentService } from '../../../services/api/comment.service';
import { ToastService } from '../../../services/toast.service';

@Component({
  selector: 'app-backoffice-comment-modal',
  templateUrl: './backoffice-comment-modal.component.html',
  styleUrl: './backoffice-comment-modal.component.scss',
  standalone: true,
  imports: [FormsModule, DatePipe]
})
export class BackofficeCommentModalComponent {
  comments = signal<CommentResponse[]>([]);

  processId = input<string | null>();

  page = 0;
  size = 10;
  hasMore = true;
  isLoading = false;
  newMessage = '';

  constructor(
    private readonly commentService: CommentService,
    private readonly modalService: ModalService,
    private readonly toastService: ToastService
  ) {
  }


  public loadComments(): void {
    if (this.isLoading || !this.hasMore) return;
    this.isLoading = true;
    const id = this.processId();
    if (!id) return;
    const params: CommentParameters = {
      page: this.page,
      size: this.size,
      direction: 'DESC',
      process_id: id
    };

    this.commentService.getComments(params).subscribe({
      next: ({ data, is_last }) => {
        this.comments.update((prev) => [...prev, ...data]);
        this.page++;
        this.hasMore = !is_last;
        this.isLoading = false;
      },
      error: () => {
        this.isLoading = false;
        this.toastService.error('Erro ao carregar comentários');
      }
    });
  }

  onScroll(event: Event): void {
    const el = event.target as HTMLElement;
    if (el.scrollTop === el.scrollHeight - el.clientHeight) {
      this.loadComments();
    }
  }

  sendComment(): void {
    if (!this.newMessage.trim()) return;
    const id = this.processId();
    if (!id) return;
    this.commentService.createComment({ message: this.newMessage, replied_to: '' }, id).subscribe({
      next: ({ data }) => {
        this.comments.update((prev) => [data, ...prev]);
        this.newMessage = '';
        this.toastService.success('Comentário enviado com sucesso!');
      },
      error: (err) => {
        this.toastService.error(err.error.message);
      }
    });
  }

  onClose(): void {
    this.modalService.close('comment');
  }
}
