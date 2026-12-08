import { CurrencyPipe, DatePipe } from '@angular/common';
import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { Observable, Subscription, forkJoin, of, switchMap } from 'rxjs';
import { AdministracionService } from '../../../core/api/administracion.service';
import { apiMessage } from '../../../core/api/api-error';
import {
  ArqueoCaja,
  Auditoria,
  Categoria,
  CierreCaja,
  ApunteCaja,
  MovimientoCajaRequest,
  Usuario,
} from '../../../core/api/administracion.models';
import { Mozo, Producto } from '../../../core/api/operacion.models';
import { PageHeaderComponent } from '../../../shared/components/page-header/page-header.component';
import { EditorProductoComponent } from './editor-producto.component';
import { StatusBadgeComponent } from '../../../shared/components/status-badge/status-badge.component';
import { UiButtonComponent } from '../../../shared/components/ui-button/ui-button.component';

import { CatalogoComponent } from '../../../shared/components/catalogo/catalogo.component';
import { coincide, iniciales } from '../../../shared/directorio';
import { LibroCajaComponent } from './libro-caja.component';

type CajaTab = 'Turno actual' | 'Operaciones' | 'Reportes';
type AdminScreen = 'personal' | 'productos' | 'caja' | 'usuarios';

@Component({
  selector: 'app-administracion-page',
  imports: [
    ReactiveFormsModule,
    LibroCajaComponent,
    CatalogoComponent,
    EditorProductoComponent,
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
  readonly cargaFallida = signal(false);
  readonly saving = signal(false);
  readonly error = signal<string | null>(null);
  readonly mozos = signal<Mozo[]>([]);
  readonly productos = signal<Producto[]>([]);
  readonly categorias = signal<Categoria[]>([]);
  readonly productoEnEdicion = signal<Producto | null>(null);
  readonly avisoProducto = signal('');
  actualizarFicha(p: Producto) {
    this.productos.update(lista => lista.map(anterior => anterior.id === p.id ? p : anterior));
    this.productoEnEdicion.set(null);
    this.avisoProducto.set('Cambios guardados en ' + p.nombre + '.');
  }
  readonly cajaCargada = signal(false);
  readonly cajaActual = signal<CierreCaja | null>(null);
  readonly cierres = signal<CierreCaja[]>([]);
  readonly tabs: CajaTab[] = ['Turno actual', 'Operaciones', 'Reportes'];
  readonly tab = signal<CajaTab>('Turno actual');
  readonly movimientos = signal<ApunteCaja[]>([]);
  readonly fecha = signal(new Intl.DateTimeFormat('sv-SE', { timeZone: 'America/Lima' }).format(new Date()));
  readonly diario = signal<ApunteCaja[]>([]);
  readonly reporteEstado = signal<'cargando' | 'listo' | 'error'>('cargando');
  readonly exportando = signal(false);
  private consultaDia?: Subscription;
  readonly historialId = signal<number | null>(null);
  readonly historial = signal<ApunteCaja[]>([]);
  readonly historialEstado = signal<'cargando' | 'listo' | 'error'>('listo');
  private consultaHistorial?: Subscription;
  readonly arqueo = signal<ArqueoCaja | null>(null);
  readonly usuarios = signal<Usuario[]>([]);
  readonly actividad = signal<Auditoria[]>([]);

  readonly vistaEquipo = signal<'usuarios' | 'actividad'>('usuarios');
  readonly consultaUsuario = signal('');
  readonly modulo = signal('');
  readonly iniciales = iniciales;
  readonly perfiles: Record<string,string> = {
    ROLE_ADMIN: 'Administrador', ROLE_USER: 'Personal operativo', ROLE_MOZO: 'Mozo', ROLE_CAJA: 'Caja',
  };
  readonly usuariosVisibles = computed(() => this.usuarios().filter(u =>
    coincide(this.consultaUsuario(), u.firstName, u.lastName, u.email, ...u.roles.map(r => this.perfiles[r] ?? r))
  ).sort((a,b) => a.firstName.localeCompare(b.firstName, 'es') || a.lastName.localeCompare(b.lastName, 'es')));
  readonly modulos = computed(() => [...new Set(this.actividad().map(e => e.modulo))].sort());
  readonly eventosVisibles = computed(() => this.actividad().filter(e => !this.modulo() || e.modulo === this.modulo())
    .sort((a,b) => b.fechaHora.localeCompare(a.fechaHora) || b.id - a.id));
  textoEvento(valor: string) {
    const nombres: Record<string,string> = { CREAR: 'Registro creado', COBRO: 'Cobro registrado', ACTUALIZAR: 'Actualización', ELIMINAR: 'Registro eliminado', CIERRE_CAJA: 'Cierre de caja', MOVIMIENTO_CAJA: 'Movimiento de caja' };
    return nombres[valor] ?? valor.slice(0,1).toUpperCase() + valor.slice(1).toLowerCase().replaceAll('_', ' ');
  }

  readonly panelPersonal = signal<'salon' | 'accesos'>('salon');
  readonly busquedaPersonal = signal('');
  readonly estadoPersonal = signal('');
  readonly rolesOperativos = [
    { clave: 'ROLE_ADMIN', nombre: 'ADMIN', detalle: 'Administración del restaurante' },
    { clave: 'ROLE_CAJA', nombre: 'CAJA', detalle: 'Cobros y turnos de caja' },
    { clave: 'ROLE_MOZO', nombre: 'MOZO', detalle: 'Mesas, clientes y comandas' },
  ];
  readonly rolPersonal = signal('ROLE_ADMIN');
  readonly equipoVisible = computed(() => this.mozos()
    .filter(m => coincide(this.busquedaPersonal(), m.nombre, m.apellido, m.codigo, m.telefono))
    .filter(m => !this.estadoPersonal() || m.activo === (this.estadoPersonal() === 'activo'))
    .sort((a, b) => a.apellido.localeCompare(b.apellido, 'es')));
  readonly cuentasDelRol = computed(() => this.usuarios().filter(u => u.roles.includes(this.rolPersonal()))
    .sort((a, b) => a.lastName.localeCompare(b.lastName, 'es')));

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
    montoFinal: this.formBuilder.control<number | null>(null, [Validators.required, Validators.min(0)]),
    observaciones: [''],
  });

  ngOnInit() {
    this.refresh();
  }

  refresh() {
    this.cargaFallida.set(false);
    this.loading.set(true);
    this.error.set(null);
    if (this.screen === 'personal') {
      forkJoin({ mozos: this.api.mozos(), usuarios: this.api.usuarios() }).subscribe({
        next: ({ mozos, usuarios }) => this.finish(() => {
          this.mozos.set(mozos);
          this.usuarios.set(usuarios);
        }),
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
      this.cajaCargada.set(false);
      forkJoin({
        actual: this.api.cajaActual(),
        cierres: this.api.cierres(),
      }).pipe(switchMap(({ actual, cierres }) => forkJoin({
        actual: of(actual),
        cierres: of(cierres),
        movimientos: actual ? this.api.movimientosDeTurno(actual.id) : of([]),
        arqueo: actual ? this.api.arqueo(actual.id) : of(null),
      }))).subscribe({
        next: (data) => {
          this.cajaCargada.set(true);
          this.cajaActual.set(data.actual);
          this.cierres.set(data.cierres.filter(c => c.estado === 'CERRADA').sort((a,b) => b.id - a.id));
          this.movimientos.set(data.movimientos);
          this.arqueo.set(data.arqueo);
          this.loading.set(false);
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
    this.save(this.api.abrirCaja(value), () => this.tab.set('Turno actual'));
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
        this.tab.set('Turno actual');
        this.movimientoForm.reset({ tipoMovimiento: 'INGRESO', monto: 0, motivo: '' });
      },
    );
  }

  cerrarCaja() {
    const caja = this.cajaActual();
    if (!caja) return;
    if (this.cerrarCajaForm.invalid) return this.cerrarCajaForm.markAllAsTouched();
    const value = this.cerrarCajaForm.getRawValue();
    if (value.montoFinal === null || !this.arqueo()) return;
    this.save(this.api.cerrarCaja(caja.id, { ...value, montoFinal: value.montoFinal }), () => {
      this.tab.set('Turno actual');
      this.cerrarCajaForm.reset();
      this.verHistorial(null);
    });
  }

  diferenciaContada() {
    const esperado = this.arqueo()?.montoEsperado;
    const contado = this.cerrarCajaForm.controls.montoFinal;
    if (esperado == null || contado.invalid || contado.value == null) return null;
    return (Math.round(contado.value * 100) - Math.round(esperado * 100)) / 100;
  }

  verHistorial(id: number | null) {
    this.consultaHistorial?.unsubscribe();
    this.historialId.set(id);
    this.historial.set([]);
    if (!id) return;
    this.historialEstado.set('cargando');
    this.consultaHistorial = this.api.movimientosDeTurno(id).subscribe({
      next: (movimientos) => {
        this.historial.set(movimientos);
        this.historialEstado.set('listo');
      },
      error: () => this.historialEstado.set('error'),
    });
  }

  seleccionarTab(tab: CajaTab) {
    this.tab.set(tab);
    if (tab === 'Reportes') this.consultarDia(this.fecha());
  }

  consultarDia(fecha: string) {
    this.consultaDia?.unsubscribe();
    this.fecha.set(fecha);
    this.diario.set([]);
    this.reporteEstado.set('cargando');
    if (!fecha) return;
    this.consultaDia = this.api.reporteDiario(fecha).subscribe({
      next: filas => { this.diario.set(filas); this.reporteEstado.set('listo'); },
      error: () => this.reporteEstado.set('error'),
    });
  }

  async descargarPdf() {
    if (this.exportando() || this.reporteEstado() !== 'listo' || !this.diario().length) return;
    const fecha = this.fecha(), filas = this.diario();
    this.exportando.set(true);
    try {
      const { exportarReporte } = await import('./reporte-caja');
      exportarReporte(fecha, filas);
    } catch {
      this.error.set('No se pudo generar el PDF. Vuelve a intentarlo.');
    } finally {
      this.exportando.set(false);
    }
  }

  ngOnDestroy() {
    this.consultaDia?.unsubscribe();
    this.consultaHistorial?.unsubscribe();
  }

  private save(request: Observable<unknown>, afterSave: () => void) {
    if (this.saving()) return;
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
    this.cargaFallida.set(true);
    this.error.set(apiMessage(error, 'No se pudieron cargar los datos.'));
    this.loading.set(false);
  }
}
