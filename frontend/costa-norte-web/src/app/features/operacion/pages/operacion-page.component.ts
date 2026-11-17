import { CurrencyPipe, DatePipe } from '@angular/common';
import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { forkJoin } from 'rxjs';
import { OperacionService } from '../../../core/api/operacion.service';
import { apiMessage } from '../../../core/api/api-error';
import { Cliente, Mesa, Pedido, Producto } from '../../../core/api/operacion.models';
import { PageHeaderComponent } from '../../../shared/components/page-header/page-header.component';
import { StatusBadgeComponent } from '../../../shared/components/status-badge/status-badge.component';
import { UiButtonComponent } from '../../../shared/components/ui-button/ui-button.component';

type Screen = 'carta' | 'mesas' | 'pedidos' | 'clientes';
interface CartItem {
  producto: Producto;
  cantidad: number;
}

@Component({
  selector: 'app-operacion-page',
  imports: [
    ReactiveFormsModule,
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
  private readonly formBuilder = inject(FormBuilder);
  readonly screen = inject(ActivatedRoute).snapshot.data['screen'] as Screen;
  readonly products = signal<Producto[]>([]);
  readonly tables = signal<Mesa[]>([]);
  readonly orders = signal<Pedido[]>([]);
  readonly clients = signal<Cliente[]>([]);
  readonly waiters = signal<any[]>([]);
  readonly cart = signal<CartItem[]>([]);
  readonly loading = signal(true);
  readonly error = signal<string | null>(null);
  readonly saving = signal(false);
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
  refresh() {
    this.loading.set(true);
    this.error.set(null);
    forkJoin({
      productos: this.api.productos(),
      mesas: this.api.mesas(),
      mozos: this.api.mozos(),
      clientes: this.api.clientes(),
      pedidos: this.api.pedidos(),
    }).subscribe({
      next: (data) => {
        this.products.set(data.productos);
        this.tables.set(data.mesas);
        this.waiters.set(data.mozos.filter((mozo) => mozo.activo));
        this.clients.set(data.clientes);
        this.orders.set(data.pedidos.sort((a, b) => b.id - a.id));
        this.loading.set(false);
      },
      error: (e: unknown) => {
        this.error.set(apiMessage(e, 'No se pudieron cargar los datos operativos.'));
        this.loading.set(false);
      },
    });
  }
  add(producto: Producto) {
    if (!producto.disponible || producto.stock < 1) return;
    const found = this.cart().find((item) => item.producto.id === producto.id);
    if (found) this.changeQuantity(producto.id, 1);
    else this.cart.update((items) => [...items, { producto, cantidad: 1 }]);
  }
  productImage(producto: Producto) {
    const nombre = producto.nombre.toLowerCase();
    if (nombre.includes('lomo')) return '/images/menu/lomo-saltado.png';
    if (nombre.includes('ceviche')) return '/images/menu/ceviche-mixto.png';
    if (nombre.includes('pisco')) return '/images/menu/pisco-sour.png';
    if (nombre.includes('suspiro')) return '/images/menu/suspiro-limeno.png';
    if (nombre.includes('jalea')) return '/images/menu/jalea-mixta.png';
    if (nombre.includes('arroz') && nombre.includes('marisco')) return '/images/menu/arroz-mariscos.png';
    if (nombre.includes('causa')) return '/images/menu/causa-langostinos.png';
    if (producto.imagenUrl?.trim()) return producto.imagenUrl;
    return '/images/menu/ceviche-mixto.png';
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
  submitOrder() {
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
    const estado = (event.target as HTMLSelectElement).value;
    this.api.estadoMesa(table.id, estado).subscribe({
      next: () => this.refresh(),
      error: (e: unknown) => this.error.set(apiMessage(e, 'No se pudo actualizar la mesa.')),
    });
  }
  nextState(order: Pedido) {
    const next: Record<string, string> = {
      PENDIENTE: 'EN_PREPARACION',
      EN_PREPARACION: 'SERVIDO',
      SERVIDO: 'COBRADO',
    };
    const estado = next[order.estado];
    if (!estado) return;
    this.api
      .estadoPedido(order.id, estado, estado === 'COBRADO' ? 'EFECTIVO' : undefined)
      .subscribe({
        next: () => this.refresh(),
        error: (e: unknown) => this.error.set(apiMessage(e, 'No se pudo cambiar el estado.')),
      });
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
}
