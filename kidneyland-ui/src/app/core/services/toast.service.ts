import { Injectable, signal } from '@angular/core';

export type ToastKind = 'ok' | 'err' | 'info';

export interface ToastItem {
  id: number;
  text: string;
  kind: ToastKind;
}

@Injectable({ providedIn: 'root' })
export class ToastService {
  private seq = 0;
  readonly messages = signal<ToastItem[]>([]);

  show(text: string, kind: ToastKind = 'info'): void {
    const id = ++this.seq;
    this.messages.update((list) => [...list, { id, text, kind }]);
    setTimeout(() => this.dismiss(id), 6000);
  }

  success(text: string): void {
    this.show(text, 'ok');
  }

  error(text: string): void {
    this.show(text, 'err');
  }

  dismiss(id: number): void {
    this.messages.update((list) => list.filter((t) => t.id !== id));
  }
}
