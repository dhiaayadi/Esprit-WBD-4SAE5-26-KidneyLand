import { Component, inject } from '@angular/core';
import { ToastService } from '../core/services/toast.service';

@Component({
  selector: 'app-toasts',
  standalone: true,
  template: `
    <div class="toast-stack" aria-live="polite">
      @for (t of toast.messages(); track t.id) {
        <div class="toast" [class.toast--ok]="t.kind === 'ok'" [class.toast--err]="t.kind === 'err'" [class.toast--info]="t.kind === 'info'">
          <span>{{ t.text }}</span>
          <button type="button" class="toast__close" (click)="toast.dismiss(t.id)" aria-label="Fermer">×</button>
        </div>
      }
    </div>
  `,
  styles: [
    `
      .toast-stack {
        position: fixed;
        right: 1rem;
        bottom: 1rem;
        z-index: 9999;
        display: flex;
        flex-direction: column;
        gap: 0.5rem;
        max-width: min(420px, calc(100vw - 2rem));
      }
      .toast {
        display: flex;
        align-items: flex-start;
        justify-content: space-between;
        gap: 0.75rem;
        padding: 0.75rem 1rem;
        border-radius: 8px;
        font-size: 0.9rem;
        line-height: 1.35;
        box-shadow: 0 8px 24px rgba(0, 0, 0, 0.15);
        border: 1px solid transparent;
      }
      .toast--ok {
        background: #ecfdf5;
        border-color: #6ee7b7;
        color: #065f46;
      }
      .toast--err {
        background: #fef2f2;
        border-color: #fca5a5;
        color: #991b1b;
      }
      .toast--info {
        background: #eff6ff;
        border-color: #93c5fd;
        color: #1e3a8a;
      }
      .toast__close {
        flex-shrink: 0;
        border: none;
        background: transparent;
        font-size: 1.25rem;
        line-height: 1;
        cursor: pointer;
        opacity: 0.6;
      }
      .toast__close:hover {
        opacity: 1;
      }
    `,
  ],
})
export class AppToastsComponent {
  readonly toast = inject(ToastService);
}
