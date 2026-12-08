import { CurrencyPipe, DatePipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { forkJoin } from 'rxjs';
import { AuthService } from '../../../core/auth/auth.service';
import { OperacionService } from '../../../core/api/operacion.service';
import { apiMessage } from '../../../core/api/api-error';
import { Cliente, Mesa, Mozo, Pedido, Producto } from '../../../core/api/operacion.models';
import { PageHeaderComponent } from '../../../shared/components/page-header/page-header.component';
import { StatusBadgeComponent } from '../../../shared/components/status-badge/status-badge.component';
import { UiButtonComponent } from '../../../shared/components/ui-button/ui-button.component';

import { CatalogoComponent } from '../../../shared/components/catalogo/catalogo.component';
import { coincide, iniciales } from '../../../shared/directorio';

type Screen = 'carta' | 'mesas' | 'pedidos' | 'clientes';
interface CartItem {
  producto: Producto;
  cantidad: number;
  notas?: string;
}

@Component({
  selector: 'app-operacion-page',
  imports: [
    ReactiveFormsModule,
    CatalogoComponent,
    CurrencyPipe,
    DatePipe,
    PageHeaderComponent,
    StatusBadgeComponent,
    UiButtonComponent,
  ],
  templateUrl: './operacion-page.component.html',
  styleUrl: './operacion-page.component.scss',
})
export class OperacionPageComponent implements OnInit {
  private readonly api = inject(OperacionService);
  private readonly auth = inject(AuthService);
  readonly puedeCobrar = computed(() => this.auth.hasAnyRole(['ROLE_ADMIN', 'ROLE_CAJA']));
  private readonly formBuilder = inject(FormBuilder);
  readonly screen = inject(ActivatedRoute).snapshot.data['screen'] as Screen;
  readonly products = signal<Producto[]>([]);
  readonly tables = signal<Mesa[]>([]);
  readonly orders = signal<Pedido[]>([]);
  readonly filtro = signal('ACTIVOS');
  readonly filtros = [
    { valor: 'ACTIVOS', nombre: 'Activos' }, { valor: 'PENDIENTE', nombre: 'Pendientes' },
    { valor: 'EN_PREPARACION', nombre: 'En preparación' }, { valor: 'SERVIDO', nombre: 'Servidos' },
    { valor: 'HISTORIAL', nombre: 'Historial' },
  ];
  readonly pedidosVisibles = computed(() => {
    const filtro = this.filtro();
    const historial = filtro === 'HISTORIAL';
    return this.orders().filter(p => {
      const cerrado = p.estado === 'COBRADO' || p.estado === 'CANCELADO';
      return historial ? cerrado : filtro === 'ACTIVOS' ? !cerrado : p.estado === filtro;
    }).sort((a, b) => {
      const orden = a.fechaHora.localeCompare(b.fechaHora) || a.id - b.id;
      return historial ? -orden : orden;
    });
  });
  readonly clients = signal<Cliente[]>([]);
  readonly filtroMesa = signal<Mesa['estado'] | ''>('');
  readonly estadosMesa: Record<Mesa['estado'], string> = {
    LIBRE: 'Libre', OCUPADA: 'Ocupada', RESERVADA: 'Reservada', MANTENIMIENTO: 'Mantenimiento',
  };
  readonly estados = Object.keys(this.estadosMesa) as Mesa['estado'][];
  readonly mesaPendiente = signal<number | null>(null);
  readonly avisoMesa = signal('');
  readonly zonas = computed(() => {
    const grupo = new Map<string, Mesa[]>();
    const mesas = this.tables().filter(m => !this.filtroMesa() || m.estado === this.filtroMesa());
    for (const mesa of mesas.sort((a,b) => a.numero.localeCompare(b.numero, 'es', { numeric: true }))) {
      const zona = mesa.ubicacion === 'SALON_PRINCIPAL' ? 'Salón principal'
        : mesa.ubicacion === 'TERRAZA' ? 'Terraza' : mesa.ubicacion.replaceAll('_', ' ');
      if (!grupo.has(zona)) grupo.set(zona, []);
      grupo.get(zona)!.push(mesa);
    }
    return Array.from(grupo, ([nombre, mesas]) => ({ nombre, mesas }));
  });
  readonly consultaCliente = signal('');
  readonly iniciales = iniciales;
  readonly clientesVisibles = computed(() => this.clients().filter(c =>
    coincide(this.consultaCliente(), c.nombre, c.tipoDocumento, c.numeroDocumento, c.telefono, c.email)
  ).sort((a,b) => a.nombre.localeCompare(b.nombre, 'es')));
  readonly waiters = signal<Pick<Mozo, 'id' | 'nombre'>[]>([]);
  readonly cart = signal<CartItem[]>([]);
  readonly loading = signal(true);
  readonly cargaFallida = signal(false);
  readonly error = signal<string | null>(null);
  readonly saving = signal(false);
  readonly updatingOrderId = signal<number | null>(null);
  readonly paymentOrderId = signal<number | null>(null);
  readonly cashOpen = signal<boolean | null>(null);
  readonly paymentMethod = this.formBuilder.nonNullable.control('', Validators.required);
  readonly paymentOptions = ['EFECTIVO', 'TARJETA', 'YAPE', 'PLIN', 'TRANSFERENCIA', 'OTRO'];

  startPayment(order: Pedido) {
    if (!this.puedeCobrar() || !this.cashOpen()) return;
    this.paymentMethod.reset('');
    this.paymentOrderId.set(order.id);
  }
  readonly total = computed(() =>
    this.cart().reduce((sum, item) => sum + item.producto.precio * item.cantidad, 0),
  );
  readonly orderForm = this.formBuilder.nonNullable.group({
    tipoPedido: ['COMEDOR'],
    mesaId: [0],
    mozoId: [0],
    clienteId: [0],
  });
  readonly clientForm = this.formBuilder.nonNullable.group({
    nombre: ['', Validators.required],
    tipoDocumento: ['DNI'],
    numeroDocumento: [''],
    telefono: [''],
    email: [''],
    direccion: [''],
  });

  ngOnInit() {
    this.refresh();
  }
  refresh(message: string | null = null) {
    this.cargaFallida.set(false);
    this.loading.set(true);
    this.error.set(message);
    if (this.screen === 'carta') {
      forkJoin({
        productos: this.api.productos(),
        mesas: this.api.mesas(),
        mozos: this.api.mozos(),
        clientes: this.api.clientes(),
      }).subscribe({
        next: (data) => {
          this.products.set(data.productos);
          this.tables.set(data.mesas);
          this.waiters.set(data.mozos);
          this.clients.set(data.clientes);
          this.loading.set(false);
        },
        error: (e: unknown) => this.loadError(e),
      });
      return;
    }

    if (this.screen === 'mesas') {
      this.api.mesas().subscribe({
        next: (mesas) => {
          this.tables.set(mesas);
          this.loading.set(false);
        },
        error: (e: unknown) => this.loadError(e),
      });
      return;
    }

    if (this.screen === 'pedidos') {
      this.cashOpen.set(null);
      this.api.cajaAbierta().subscribe({
        next: (open) => this.cashOpen.set(open),
        error: () => this.error.set('No se pudo consultar la jornada de caja. Actualiza antes de cobrar.'),
      });
      this.api.pedidos().subscribe({
        next: (pedidos) => {
          this.orders.set(pedidos);
          this.loading.set(false);
        },
        error: (e: unknown) => this.loadError(e),
      });
      return;
    }

    this.api.clientes().subscribe({
      next: (clientes) => {
        this.clients.set(clientes);
        this.loading.set(false);
      },
      error: (e: unknown) => this.loadError(e),
    });
  }
  add(producto: Producto) {
    if (!producto.disponible || producto.stock < 1) return;
    const found = this.cart().find((item) => item.producto.id === producto.id);
    if (found) this.changeQuantity(producto.id, 1);
    else this.cart.update((items) => [...items, { producto, cantidad: 1 }]);
  }
  changeQuantity(productId: number, delta: number) {
    this.cart.update((items) =>
      items.flatMap((item) =>
        item.producto.id !== productId
          ? [item]
          : item.cantidad + delta <= 0
            ? []
            : [{ ...item, cantidad: Math.min(item.producto.stock, item.cantidad + delta) }],
      ),
    );
  }
  setKitchenNote(productId: number, notas: string) {
    this.cart.update(items => items.map(item => item.producto.id === productId ? { ...item, notas } : item));
  }

  submitOrder() {
    if (this.saving()) return;
    if (
      this.cart().length === 0 ||
      this.orderForm.invalid ||
      !this.orderForm.value.mozoId ||
      (this.orderForm.value.tipoPedido === 'COMEDOR' && !this.orderForm.value.mesaId)
    ) {
      this.error.set('Completa mozo, mesa de salón y al menos un producto.');
      return;
    }
    const value = this.orderForm.getRawValue();
    const client = this.clients().find((item) => item.id === value.clienteId);
    this.saving.set(true);
    this.error.set(null);
    this.api
      .crearPedido({
        tipoPedido: value.tipoPedido,
        mesa: value.tipoPedido === 'COMEDOR' ? { id: value.mesaId } : null,
        mozo: { id: value.mozoId },
        cliente: client?.nombre ?? null,
        detalles: this.cart().map((item) => ({
          producto: { id: item.producto.id },
          cantidad: item.cantidad,
          notas: item.notas?.trim() || undefined,
        })),
      })
      .subscribe({
        next: () => {
          this.cart.set([]);
          this.orderForm.patchValue({ mesaId: 0, clienteId: 0 });
          this.saving.set(false);
          this.refresh();
        },
        error: (e: unknown) => {
          this.error.set(apiMessage(e, 'No fue posible registrar la comanda.'));
          this.saving.set(false);
        },
      });
  }
  updateTable(table: Mesa, event: Event) {
    const select = event.target as HTMLSelectElement;
    const estado = select.value;
    if (this.mesaPendiente() !== null || estado === table.estado) return;
    this.mesaPendiente.set(table.id);
    this.error.set(null);
    this.avisoMesa.set('');
    this.api.estadoMesa(table.id, estado).subscribe({
      next: actualizada => {
        this.tables.update(mesas => mesas.map(m => m.id === actualizada.id ? actualizada : m));
        this.mesaPendiente.set(null);
        this.avisoMesa.set(actualizada.numero + ' · ' + this.estadosMesa[actualizada.estado]);
      },
      error: (e: unknown) => {
        select.value = table.estado;
        this.mesaPendiente.set(null);
        this.error.set(apiMessage(e, 'No se pudo actualizar la mesa.'));
      },
    });
  }
  nextState(order: Pedido) {
    const next: Record<string, string> = {
      PENDIENTE: 'EN_PREPARACION',
      EN_PREPARACION: 'SERVIDO',
      SERVIDO: 'COBRADO',
    };
    const estado = next[order.estado];
    if (!estado || this.updatingOrderId() !== null) return;
    const method = estado === 'COBRADO' ? this.paymentMethod.value : undefined;
    if (estado === 'COBRADO' && (!this.puedeCobrar() || !this.cashOpen() || this.paymentOrderId() !== order.id || !method)) return;
    this.updatingOrderId.set(order.id);
    this.api
      .estadoPedido(order.id, estado, method)
      .subscribe({
        next: () => {
          this.updatingOrderId.set(null);
          this.paymentOrderId.set(null);
          this.refresh();
        },
        error: (e: unknown) => {
          this.updatingOrderId.set(null);
          const message = apiMessage(e, 'No se pudo cambiar el estado.');
          if (e instanceof HttpErrorResponse && e.status === 409) {
            this.paymentOrderId.set(null);
            this.refresh(message);
          } else {
            this.error.set(message);
          }
        },
      });
  }
  isUpdatingOrder(order: Pedido) {
    return this.updatingOrderId() === order.id;
  }
  nextStateLabel(order: Pedido) {
    return (
      {
        PENDIENTE: 'Iniciar preparación',
        EN_PREPARACION: 'Marcar como servido',
        SERVIDO: 'Cobrar pedido',
      }[order.estado] ?? 'Estado actualizado'
    );
  }
  createClient() {
    if (this.clientForm.invalid) {
      this.clientForm.markAllAsTouched();
      return;
    }
    this.api.crearCliente(this.clientForm.getRawValue()).subscribe({
      next: () => {
        this.clientForm.reset({
          nombre: '',
          tipoDocumento: 'DNI',
          numeroDocumento: '',
          telefono: '',
          email: '',
          direccion: '',
        });
        this.refresh();
      },
      error: (e: unknown) => this.error.set(apiMessage(e, 'No se pudo registrar el cliente.')),
    });
  }
  tone(status: string): 'success' | 'warning' | 'neutral' | 'danger' {
    return status === 'LIBRE' || status === 'COBRADO' || status === 'SERVIDO'
      ? 'success'
      : status === 'CANCELADO' || status === 'MANTENIMIENTO'
        ? 'danger'
        : status === 'RESERVADA'
          ? 'warning'
          : 'neutral';
  }
  private loadError(error: unknown) {
    this.cargaFallida.set(true);
    this.error.set(apiMessage(error, 'No se pudieron cargar los datos operativos.'));
    this.loading.set(false);
  }
}
