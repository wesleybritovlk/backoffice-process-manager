import { provideHttpClient, withInterceptorsFromDi } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { of, throwError } from 'rxjs';
import { ProcessService } from '../../../services/api/process.service';
import { ModalService } from '../../../services/modal.service';
import { ToastService } from '../../../services/toast.service';
import { BackofficeProcessTableComponent } from './backoffice-process-table.component';

describe('BackofficeProcessTableComponent', () => {
  let component: BackofficeProcessTableComponent;
  let fixture: ComponentFixture<BackofficeProcessTableComponent>;
  let processServiceMock: { getProcesses: jest.Mock; deleteProcess: jest.Mock };
  let modalMock: { visible: jest.Mock };
  let toastMock: { success: jest.Mock; error: jest.Mock };

  beforeEach(async () => {
    processServiceMock = {
      getProcesses: jest.fn(),
      deleteProcess: jest.fn(),
    };
    modalMock = { visible: jest.fn().mockReturnValue({ set: jest.fn() }) };
    toastMock = { success: jest.fn(), error: jest.fn() };

    await TestBed.configureTestingModule({
      imports: [BackofficeProcessTableComponent],
      providers: [
        provideHttpClient(withInterceptorsFromDi()),
        provideHttpClientTesting(),
        { provide: ProcessService, useValue: processServiceMock },
        { provide: ModalService, useValue: modalMock },
        { provide: ToastService, useValue: toastMock },
      ],
    }).compileComponents();

    fixture = TestBed.createComponent(BackofficeProcessTableComponent);
    component = fixture.componentInstance;
  });

  beforeEach(() => {
    jest.useFakeTimers();
  });

  afterEach(() => {
    jest.clearAllTimers();
    jest.useRealTimers();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('detectMobile should set isMobile true when width <= 768', () => {
    (globalThis as any).innerWidth = 500;
    component.detectMobile();
    expect(component.isMobile).toBe(true);
  });

  it('loadProcesses should set processes and pagination info', () => {
    const mockResponse = {
      data: [{ id: '1' }],
      total_pages: 2,
      is_first: true,
      is_last: false,
      current_page: 0,
    };
    processServiceMock.getProcesses.mockReturnValue(of(mockResponse));
    component.loadProcesses();
    expect(component.processes()[0].id).toBe('1');
    expect(component.totalPages).toBe(2);
    expect(component.isFirstPage).toBe(true);
    expect(component.isLastPage).toBe(false);
    expect(component.currentPage).toBe(0);
    expect(component.isLoading()).toBe(false);
  });

  it('loadProcesses should handle error', () => {
    processServiceMock.getProcesses.mockReturnValue(throwError(() => ({ error: { message: 'fail' } })));
    component.loadProcesses();
    expect(component.isLoading()).toBe(false);
    expect(toastMock.error).toHaveBeenCalledWith('fail');
  });

  it('goToPreviousPage should decrement currentPage and reload', () => {
    component.currentPage = 1;
    const spy = jest.spyOn(component, 'loadProcesses').mockImplementation(() => { });
    component.goToPreviousPage();
    expect(component.currentPage).toBe(0);
    expect(spy).toHaveBeenCalled();
  });

  it('goToNextPage should increment currentPage and reload', () => {
    component.isLastPage = false;
    const spy = jest.spyOn(component, 'loadProcesses').mockImplementation(() => { });
    component.goToNextPage();
    expect(component.currentPage).toBe(1);
    expect(spy).toHaveBeenCalled();
  });

  it('onPageSizeChange should reset currentPage and reload', () => {
    component.currentPage = 5;
    const spy = jest.spyOn(component, 'loadProcesses').mockImplementation(() => { });
    component.onPageSizeChange();
    expect(component.currentPage).toBe(0);
    expect(spy).toHaveBeenCalled();
  });

  it('onCreate should reset selectedProcessId and open modal', () => {
    component.onCreate();
    expect(component.selectedProcessId()).toBeNull();
    expect(component.type).toBe('create');
    expect(modalMock.visible).toHaveBeenCalledWith('process');
  });

  it('onUpdate should set selectedProcessId and type', () => {
    const spyModal = jest.spyOn(modalMock, 'visible').mockReturnValue({ set: jest.fn() });
    const spyChild = jest.spyOn(component, 'backofficeProcessModalComponent').mockReturnValue({ loadProcess: jest.fn() } as any);
    component.onUpdate('123');
    expect(component.selectedProcessId()).toBe('123');
    expect(component.type).toBe('update');
    jest.runAllTimers();
    expect(spyChild).toHaveBeenCalled();
    expect(spyModal).toHaveBeenCalledWith('process');
  });

  it('openConfirmDelete should set selectedProcessId and open modal', () => {
    component.openConfirmDelete('123');
    expect(component.selectedProcessId()).toBe('123');
    expect(modalMock.visible).toHaveBeenCalledWith('confirm-del-process');
  });

  it('confirmDelete should delete process and show success', () => {
    component.selectedProcessId.set('123');
    processServiceMock.deleteProcess.mockReturnValue(of({}));
    const spyLoad = jest.spyOn(component, 'loadProcesses').mockImplementation(() => { });
    component.confirmDelete();
    expect(component.isLoading()).toBe(false);
    expect(toastMock.success).toHaveBeenCalledWith('Processo excluído com sucesso!');
    expect(spyLoad).toHaveBeenCalled();
  });

  it('confirmDelete should handle error', () => {
    component.selectedProcessId.set('123');
    processServiceMock.deleteProcess.mockReturnValue(throwError(() => ({ error: { message: 'delete fail' } })));
    component.confirmDelete();
    expect(component.isLoading()).toBe(false);
    expect(toastMock.error).toHaveBeenCalledWith('delete fail');
  });

  it('onComment should set selectedProcessId and open modal', () => {
    const spyChild = jest.spyOn(component, 'backofficeCommentModalComponent').mockReturnValue({
      resetComments: jest.fn(),
      loadComments: jest.fn(),
    } as any);
    component.onComment('123');
    expect(component.selectedProcessId()).toBe('123');
    jest.runAllTimers();
    expect(spyChild).toHaveBeenCalled();
    expect(modalMock.visible).toHaveBeenCalledWith('comment');
  });

  it('goToPreviousPage should not decrement when currentPage is 0', () => {
    component.currentPage = 0;
    const spy = jest.spyOn(component, 'loadProcesses').mockImplementation(() => { });
    component.goToPreviousPage();
    expect(component.currentPage).toBe(0);
    expect(spy).not.toHaveBeenCalled();
  });

  it('goToNextPage should not increment when isLastPage is true', () => {
    component.currentPage = 0;
    component.isLastPage = true;
    const spy = jest.spyOn(component, 'loadProcesses').mockImplementation(() => { });
    component.goToNextPage();
    expect(component.currentPage).toBe(0);
    expect(spy).not.toHaveBeenCalled();
  });

  it('confirmDelete should early return if no selectedProcessId', () => {
    component.selectedProcessId.set(null);
    const spy = jest.spyOn(processServiceMock, 'deleteProcess');
    component.confirmDelete();
    expect(spy).not.toHaveBeenCalled();
  });

  it('confirmDelete should early return if isLoading is true', () => {
    component.selectedProcessId.set('123');
    component.isLoading.set(true);
    const spy = jest.spyOn(processServiceMock, 'deleteProcess');
    component.confirmDelete();
    expect(spy).not.toHaveBeenCalled();
  });

  it('onResize should set pageSize to 3 when isMobile is true', () => {
    (globalThis as any).innerWidth = 500;
    component.onResize();
    expect(component.pageSize).toBe(3);
  });

});
