import { DatePipe, LowerCasePipe } from '@angular/common';
import { Component, OnInit, signal, viewChild, HostListener } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { StatusLabelPipe } from '../../../pipes/status-label.pipe';
import { UrgencyLabelPipe } from '../../../pipes/urgency-label.pipe';
import { ModalService } from '../../../services/modal.service';
import { ToastService } from '../../../services/toast.service';
import { Direction } from '../../../services/utils.service';
import { IconComponent } from "../../icon/icon.component";
import { ModalComponent } from "../../modal/modal.component";
import { SpinnerComponent } from "../../spinner/spinner.component";
import { BackofficeCommentModalComponent } from '../backoffice-comment-modal/backoffice-comment-modal.component';
import { BackofficeProcessModalComponent } from "../backoffice-process-modal/backoffice-process-modal.component";
import { ProcessParameters, ProcessResponse, ProcessService, Status, Urgency } from './../../../services/api/process.service';
import { ConfirmDeleteModalComponent } from "../../confirm-delete-modal/confirm-delete-modal.component";
import { MatTableModule } from '@angular/material/table';

@Component({
  selector: 'app-backoffice-process-table',
  imports: [MatTableModule, LowerCasePipe, DatePipe, FormsModule, StatusLabelPipe, UrgencyLabelPipe, ModalComponent, BackofficeProcessModalComponent, SpinnerComponent, IconComponent, BackofficeCommentModalComponent, ConfirmDeleteModalComponent],
  templateUrl: './backoffice-process-table.component.html',
  styleUrl: './backoffice-process-table.component.scss'
})
export class BackofficeProcessTableComponent implements OnInit {
  backofficeProcessModalComponent = viewChild(BackofficeProcessModalComponent);
  backofficeCommentModalComponent = viewChild(BackofficeCommentModalComponent);
  processes = signal<ProcessResponse[]>([]);
  statusFilter: Status | null = null;
  urgencyFilter: Urgency | null = null;
  searchFilter: string = '';
  directionFilter: Direction = 'DESC';
  page: number = 0;
  size: number = 10;
  currentPage = 0;
  totalPages = 0;
  pageSize = 10;
  isFirstPage = true;
  isLastPage = false;
  isLoading = signal<boolean>(false);
  selectedProcessId = signal<string | null>(null);
  type: 'create' | 'update' = 'create';
  isMobile = false;
  displayedColumns = [
    'title',
    'status',
    'urgency',
    'created_by',
    'updated_by',
    'created_at',
    'updated_at',
    'actions'
  ];

  constructor(
    private readonly processService: ProcessService,
    public readonly modal: ModalService,
    private readonly toast: ToastService
  ) { }

  ngOnInit(): void {
    this.detectMobile();
    if (this.isMobile) {
      this.pageSize = 3;
    }
    this.loadProcesses();
  }

  @HostListener('window:resize')
  onResize() {
    this.detectMobile();
    if (this.isMobile) {
      this.pageSize = 3;
    }
  }

  detectMobile(): void {
    this.isMobile = window.innerWidth <= 768;
  }

  loadProcesses(): void {
    const filters: ProcessParameters = {
      page: this.currentPage,
      size: this.pageSize,
      direction: this.directionFilter,
      ...(this.statusFilter ? { status: this.statusFilter } : {}),
      ...(this.urgencyFilter ? { urgency: this.urgencyFilter } : {}),
      ...(this.searchFilter.trim() ? { search: this.searchFilter.trim() } : {}),
    };
    this.isLoading.set(true);
    this.processService.getProcesses(filters).subscribe({
      next: (response) => {
        this.processes.set(response.data);
        this.totalPages = response.total_pages;
        this.isFirstPage = response.is_first;
        this.isLastPage = response.is_last;
        this.currentPage = response.current_page;
        this.isLoading.set(false);
      },
      error: (err) => {
        this.isLoading.set(false);
        const message = err?.error?.message || 'Ocorreu um erro inesperado. Tente novamente mais tarde.';
        this.toast.error(message);
      }
    });
  }

  goToPreviousPage(): void {
    if (this.currentPage > 0) {
      this.currentPage--;
      this.loadProcesses();
    }
  }

  goToNextPage(): void {
    if (!this.isLastPage) {
      this.currentPage++;
      this.loadProcesses();
    }
  }

  onPageSizeChange(): void {
    this.currentPage = 0;
    this.loadProcesses();
  }

  onCreate() {
    this.selectedProcessId.set(null);
    this.type = 'create';
    this.modal.visible('process').set(true);
  }

  onUpdate(processId: string) {
    this.selectedProcessId.set(processId);
    this.type = 'update';
    setTimeout(() => {
      this.backofficeProcessModalComponent()?.loadProcess();
      this.modal.visible('process').set(true);
    })
  }

  openConfirmDelete(processId: string): void {
    this.selectedProcessId.set(processId);
    this.modal.visible('confirm-del-process').set(true);
  }

  confirmDelete(): void {
    const processId = this.selectedProcessId();
    if (!processId || this.isLoading()) return;
    this.isLoading.set(true);
    this.processService.deleteProcess(processId).subscribe({
      next: () => {
        this.isLoading.set(false);
        this.modal.visible('confirm-del-process').set(false);
        this.toast.success('Processo excluído com sucesso!');
        this.loadProcesses();
      },
      error: (err) => {
        this.isLoading.set(false);
        this.toast.error(err.error?.message ?? 'Erro ao excluir processo');
      }
    });
  }

  onComment(processId: string) {
    this.selectedProcessId.set(processId);
    setTimeout(() => {
      const child = this.backofficeCommentModalComponent();
      child?.resetComments();
      child?.loadComments();
      this.modal.visible('comment').set(true);
    })
  }
}
