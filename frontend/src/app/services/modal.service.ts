import { Injectable, signal, WritableSignal } from '@angular/core';

@Injectable({
  providedIn: 'root'
})
export class ModalService {
  private readonly states = new Map<string, WritableSignal<boolean>>();

  ensure(key: string): WritableSignal<boolean> {
    if (!this.states.has(key)) {
      this.states.set(key, signal(false));
    }
    return this.states.get(key)!;
  }

  visible(key: string): WritableSignal<boolean> {
    return this.ensure(key);
  }

  open(key: string): void {
    this.ensure(key).set(true);
  }

  close(key: string): void {
    this.ensure(key).set(false);
  }
}