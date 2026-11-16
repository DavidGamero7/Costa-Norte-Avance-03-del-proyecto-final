import { Routes } from '@angular/router';
import { LoginPageComponent } from './pages/login-page.component';
import { guestGuard } from '../../core/auth/auth.guards';

export const AUTH_ROUTES: Routes = [
  { path: '', component: LoginPageComponent, canActivate: [guestGuard] },
];
