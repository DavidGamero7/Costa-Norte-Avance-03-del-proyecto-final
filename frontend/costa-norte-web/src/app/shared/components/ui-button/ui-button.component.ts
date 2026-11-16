import { Component, input } from '@angular/core';

@Component({
  selector: 'app-ui-button',
  template: `<button [attr.type]="type()" [disabled]="disabled()" [class]="'button button--' + variant()">
    <ng-content />
  </button>`,
  styleUrl: './ui-button.component.scss',
})
export class UiButtonComponent {
  readonly variant = input<'primary' | 'secondary' | 'ghost'>('primary');
  readonly type = input<'button' | 'submit'>('button');
  readonly disabled = input(false);
}
