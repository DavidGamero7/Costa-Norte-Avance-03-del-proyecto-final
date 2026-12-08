import { Component, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { HttpErrorResponse } from '@angular/common/http';
import { UiButtonComponent } from '../../../shared/components/ui-button/ui-button.component';
import { AuthService } from '../../../core/auth/auth.service';

@Component({
  selector: 'app-login-page',
  imports: [ReactiveFormsModule, UiButtonComponent],
  templateUrl: './login-page.component.html',
  styleUrl: './login-page.component.scss',
})
export class LoginPageComponent {
  readonly isSubmitting = signal(false);
  readonly errorMessage = signal<string | null>(null);
  readonly form;

  constructor(
    private readonly formBuilder: FormBuilder,
    private readonly auth: AuthService,
    private readonly router: Router,
    private readonly route: ActivatedRoute,
  ) {
    if (this.route.snapshot.queryParamMap.get('expired') === 'true') {
      this.errorMessage.set('Tu sesión terminó. Ingresa de nuevo para continuar.');
    }
    this.form = this.formBuilder.nonNullable.group({
      user: ['', [Validators.required]],
      password: ['', Validators.required],
    });
  }

  submit() {
    if (this.form.invalid || this.isSubmitting()) {
      this.form.markAllAsTouched();
      return;
    }
    this.errorMessage.set(null);
    this.isSubmitting.set(true);
    this.auth.login(this.form.getRawValue()).subscribe({
      next: () => {
        const returnUrl = this.route.snapshot.queryParamMap.get('returnUrl');
        this.router.navigateByUrl(
          returnUrl?.startsWith('/') ? returnUrl : '/operacion/carta-pedido',
        );
      },
      error: (error: unknown) => {
        this.errorMessage.set(this.messageFor(error));
        this.isSubmitting.set(false);
      },
    });
  }

  private messageFor(error: unknown) {
    if (error instanceof HttpErrorResponse) {
      if (error.status === 0)
        return 'No se pudo conectar con el servidor. Verifica que Costa Norte esté iniciado.';
      if (error.status === 401) return 'Usuario o contraseña incorrectos.';
      return error.error?.message ?? error.error?.error ?? 'No fue posible iniciar sesión.';
    }
    return 'No fue posible iniciar sesión.';
  }
}
