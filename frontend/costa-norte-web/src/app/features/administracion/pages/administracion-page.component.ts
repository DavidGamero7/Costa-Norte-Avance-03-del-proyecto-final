import { CurrencyPipe, DatePipe } from '@angular/common';
import { Component, OnInit, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { Observable, forkJoin } from 'rxjs';
import { AdministracionService } from '../../../core/api/administracion.service';
import { apiMessage } from '../../../core/api/api-error';
import {
  ArqueoCaja,
  Auditoria,
  Categoria,
  CierreCaja,
  MovimientoCaja,
  MovimientoCajaRequest,
  Usuario,
} from '../../../core/api/administracion.models';
import { Mozo, Producto } from '../../../core/api/operacion.models';
import { PageHeaderComponent } from '../../../shared/components/page-header/page-header.component';
import { StatusBadgeComponent } from '../../../shared/components/status-badge/status-badge.component';
import { UiButtonComponent } from '../../../shared/components/ui-button/ui-button.component';

type AdminScreen = 'personal' | 'productos' | 'caja' | 'usuarios';

@Component({
  selector: 'app-administracion-page',
  imports: [
    ReactiveFormsModule,
    CurrencyPipe,
    DatePipe,
    PageHeaderComponent,
    StatusBadgeComponent,
    UiButtonComponent,
  ],
  templateUrl: './administracion-page.component.html',
  styleUrl: './administracion-page.component.scss',
})
export class AdministracionPageComponent implements OnInit {
  private readonly api = inject(AdministracionService);
  private readonly formBuilder = inject(FormBuilder);
  readonly screen = inject(ActivatedRoute).snapshot.data['screen'] as AdminScreen;
  readonly loading = signal(true);
  readonly saving = signal(false);
  readonly error = signal<string | null>(null);
  readonly mozos = signal<Mozo[]>([]);
  readonly productos = signal<Producto[]>([]);
  readonly categorias = signal<Categoria[]>([]);
  readonly cajaActual = signal<CierreCaja | null>(null);
  readonly cierres = signal<CierreCaja[]>([]);
  readonly movimientos = signal<MovimientoCaja[]>([]);
  readonly arqueo = signal<ArqueoCaja | null>(null);
  readonly usuarios = signal<Usuario[]>([]);
  readonly actividad = signal<Auditoria[]>([]);

  readonly mozoForm = this.formBuilder.nonNullable.group({
    nombre: ['', Validators.required],
    apellido: ['', Validators.required],
    codigo: ['', Validators.required],
    telefono: [''],
  });
  readonly productoForm = this.formBuilder.nonNullable.group({
    nombre: ['', Validators.required],
    descripcion: [''],
    precio: [0, [Validators.required, Validators.min(0.01)]],
    stock: [0, [Validators.required, Validators.min(0)]],
    categoriaId: [0, Validators.min(1)],
    imagenUrl: [''],
  });
  readonly abrirCajaForm = this.formBuilder.nonNullable.group({
    montoInicial: [0, [Validators.required, Validators.min(0)]],
    observaciones: [''],
  });
  readonly movimientoForm = this.formBuilder.nonNullable.group({
    tipoMovimiento: ['INGRESO'],
    monto: [0, [Validators.required, Validators.min(0.01)]],
    motivo: ['', Validators.required],
  });
  readonly cerrarCajaForm = this.formBuilder.nonNullable.group({
    montoFinal: [0, [Validators.required, Validators.min(0)]],
    observaciones: [''],
  });

  ngOnInit() {
    this.refresh();
  }

  refresh() {
    this.loading.set(true);
    this.error.set(null);
    if (this.screen === 'personal') {
      this.api.mozos().subscribe({
        next: (data) => this.finish(() => this.mozos.set(data)),
        error: (e: unknown) => this.fail(e),
      });
      return;
    }
    if (this.screen === 'productos') {
      forkJoin({ productos: this.api.productos(), categorias: this.api.categorias() }).subscribe({
        next: (data) =>
          this.finish(() => {
            this.productos.set(data.productos);
            this.categorias.set(data.categorias);
          }),
        error: (e: unknown) => this.fail(e),
      });
      return;
    }
    if (this.screen === 'caja') {
      forkJoin({
        actual: this.api.cajaActual(),
        cierres: this.api.cierres(),
        movimientos: this.api.movimientos(),
      }).subscribe({
        next: (data) => {
          this.cajaActual.set(data.actual);
          this.cierres.set(data.cierres);
          this.movimientos.set(data.movimientos);
          this.loading.set(false);
          if (data.actual)
            this.api
              .arqueo(data.actual.id)
              .subscribe({ next: (arqueo) => this.arqueo.set(arqueo) });
          else this.arqueo.set(null);
        },
        error: (e: unknown) => this.fail(e),
      });
      return;
    }
    forkJoin({ usuarios: this.api.usuarios(), actividad: this.api.auditoria() }).subscribe({
      next: (data) =>
        this.finish(() => {
          this.usuarios.set(data.usuarios);
          this.actividad.set(data.actividad);
        }),
      error: (e: unknown) => this.fail(e),
    });
  }

  createMozo() {
    if (this.mozoForm.invalid) return this.mozoForm.markAllAsTouched();
    this.save(this.api.crearMozo({ ...this.mozoForm.getRawValue(), activo: true }), () => {
      this.mozoForm.reset({ nombre: '', apellido: '', codigo: '', telefono: '' });
    });
  }

  createProducto() {
    if (this.productoForm.invalid) return this.productoForm.markAllAsTouched();
    const value = this.productoForm.getRawValue();
    this.save(
      this.api.crearProducto({
        nombre: value.nombre,
        descripcion: value.descripcion,
        precio: value.precio,
        stock: value.stock,
        disponible: true,
        imagenUrl: value.imagenUrl || null,
        categoria: { id: value.categoriaId },
      }),
      () =>
        this.productoForm.reset({
          nombre: '',
          descripcion: '',
          precio: 0,
          stock: 0,
          categoriaId: 0,
          imagenUrl: '',
        }),
    );
  }

  abrirCaja() {
    if (this.abrirCajaForm.invalid) return this.abrirCajaForm.markAllAsTouched();
    const value = this.abrirCajaForm.getRawValue();
    this.save(this.api.abrirCaja(value), () => {});
  }

  createMovimiento() {
    if (!this.cajaActual())
      return this.error.set('Primero abre una caja para registrar movimientos.');
    if (this.movimientoForm.invalid) return this.movimientoForm.markAllAsTouched();
    const value = this.movimientoForm.getRawValue();
    this.save(
      this.api.crearMovimiento({
        ...value,
        tipoMovimiento: value.tipoMovimiento as MovimientoCajaRequest['tipoMovimiento'],
        metodoPago: 'EFECTIVO',
      }),
      () => {
        this.movimientoForm.reset({ tipoMovimiento: 'INGRESO', monto: 0, motivo: '' });
      },
    );
  }

  cerrarCaja() {
    const caja = this.cajaActual();
    if (!caja) return;
    if (this.cerrarCajaForm.invalid) return this.cerrarCajaForm.markAllAsTouched();
    const value = this.cerrarCajaForm.getRawValue();
    this.save(this.api.cerrarCaja(caja.id, value), () => {});
  }

  private save(request: Observable<unknown>, afterSave: () => void) {
    this.saving.set(true);
    this.error.set(null);
    request.subscribe({
      next: () => {
        afterSave();
        this.saving.set(false);
        this.refresh();
      },
      error: (e: unknown) => {
        this.error.set(apiMessage(e, 'No fue posible guardar la información.'));
        this.saving.set(false);
      },
    });
  }

  private finish(update: () => void) {
    update();
    this.loading.set(false);
  }
  private fail(error: unknown) {
    this.error.set(apiMessage(error, 'No se pudieron cargar los datos.'));
    this.loading.set(false);
  }
}
