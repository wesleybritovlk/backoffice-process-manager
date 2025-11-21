import { ComponentFixture, TestBed } from '@angular/core/testing';
import { of, throwError } from 'rxjs';
import { ProcessService } from '../../../services/api/process.service';
import { ModalService } from '../../../services/modal.service';
import { ToastService } from '../../../services/toast.service';
import { BackofficeProcessModalComponent } from './backoffice-process-modal.component';

describe('BackofficeProcessModalComponent', () => {
  let component: BackofficeProcessModalComponent;
  let fixture: ComponentFixture<BackofficeProcessModalComponent>;
  let processServiceMock: {
    getProcessById: jest.Mock;
    createProcess: jest.Mock;
    updateProcess: jest.Mock;
  };
  let modalMock: { close: jest.Mock };
  let toastMock: { success: jest.Mock; error: jest.Mock };

  beforeEach(async () => {
    processServiceMock = {
      getProcessById: jest.fn(),
      createProcess: jest.fn(),
      updateProcess: jest.fn(),
    };
    modalMock = { close: jest.fn() };
    toastMock = { success: jest.fn(), error: jest.fn() };

    await TestBed.configureTestingModule({
      imports: [BackofficeProcessModalComponent],
      providers: [
        { provide: ProcessService, useValue: processServiceMock },
        { provide: ModalService, useValue: modalMock },
        { provide: ToastService, useValue: toastMock },
      ],
    }).compileComponents();

    fixture = TestBed.createComponent(BackofficeProcessModalComponent);
    component = fixture.componentInstance;
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('onClose should call modal.close', () => {
    component.onClose();
    expect(modalMock.close).toHaveBeenCalledWith('process');
  });

  it('onSubmitCreate should create process and show success', () => {
    component.createForm.setValue({ title: 't', description: 'd', urgency: null });
    processServiceMock.createProcess.mockReturnValue(of({}));
    component.onSubmitCreate();
    expect(processServiceMock.createProcess).toHaveBeenCalled();
    expect(modalMock.close).toHaveBeenCalledWith('process');
    expect(toastMock.success).toHaveBeenCalledWith('Processo criado com sucesso!');
  });

  it('onSubmitCreate should handle error', () => {
    component.createForm.setValue({ title: 't', description: 'd', urgency: null });
    processServiceMock.createProcess.mockReturnValue(throwError(() => ({ error: { message: 'fail' } })));
    component.onSubmitCreate();
    expect(toastMock.error).toHaveBeenCalledWith('fail');
  });

  it('loadProcess should early return if processId is null', () => {
    jest.spyOn(component, 'processId').mockReturnValue(null);
    component.loadProcess();
    expect(processServiceMock.getProcessById).not.toHaveBeenCalled();
  });

  it('loadProcess should set process and patch updateForm', () => {
    jest.spyOn(component, 'processId').mockReturnValue('123');
    const data = { id: '123', status: 'CLOSED', urgency: 'HIGH' };
    processServiceMock.getProcessById.mockReturnValue(of({ data }));
    component.loadProcess();
    expect(component.process()).toEqual(data);
    expect(component.updateForm.value).toEqual({ status: 'CLOSED', urgency: 'HIGH' });
  });

  it('onSubmitCreate should early return if form invalid', () => {
    component.createForm.reset();
    component.onSubmitCreate();
    expect(processServiceMock.createProcess).not.toHaveBeenCalled();
  });

  it('onSubmitUpdate should early return if form invalid', () => {
    component.updateForm.reset();
    jest.spyOn(component, 'processId').mockReturnValue('123');
    component.onSubmitUpdate();
    expect(processServiceMock.updateProcess).not.toHaveBeenCalled();
  });

  it('onSubmitUpdate should early return if processId is null', () => {
    component.updateForm.setValue({ status: 'OPEN', urgency: null });
    jest.spyOn(component, 'processId').mockReturnValue(null);
    component.onSubmitUpdate();
    expect(processServiceMock.updateProcess).not.toHaveBeenCalled();
  });

  it('onSubmitUpdate should update process and show success', () => {
    component.updateForm.setValue({ status: 'OPEN', urgency: null });
    jest.spyOn(component, 'processId').mockReturnValue('123');
    processServiceMock.updateProcess.mockReturnValue(of({}));
    component.onSubmitUpdate();
    expect(processServiceMock.updateProcess).toHaveBeenCalledWith({ id: '123', status: 'OPEN', urgency: undefined });
    expect(modalMock.close).toHaveBeenCalledWith('process');
    expect(toastMock.success).toHaveBeenCalledWith('Processo atualizado com sucesso!');
  });

  it('onSubmitUpdate should handle error', () => {
    component.updateForm.setValue({ status: 'OPEN', urgency: null });
    jest.spyOn(component, 'processId').mockReturnValue('123');
    processServiceMock.updateProcess.mockReturnValue(throwError(() => ({ error: { message: 'update fail' } })));
    component.onSubmitUpdate();
    expect(toastMock.error).toHaveBeenCalledWith('update fail');
  });

  it('onDelete should early return if processId is null', () => {
    jest.spyOn(component, 'processId').mockReturnValue(null);
    component.onDelete();
    expect(modalMock.close).not.toHaveBeenCalled();
  });

  it('onDelete should emit delete and close modal', () => {
    jest.spyOn(component, 'processId').mockReturnValue('123');
    const spy = jest.spyOn(component.deleteEmit, 'emit');
    component.onDelete();
    expect(spy).toHaveBeenCalledWith('123');
    expect(modalMock.close).toHaveBeenCalledWith('process');
  });

});
