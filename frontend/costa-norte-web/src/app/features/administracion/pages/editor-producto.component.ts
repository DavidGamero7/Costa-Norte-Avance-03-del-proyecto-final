import { AfterViewInit, Component, ElementRef, OnDestroy, OnInit, ViewChild, inject, input, output, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { HttpErrorResponse } from '@angular/common/http';
import { AdministracionService } from '../../../core/api/administracion.service';
import { Producto } from '../../../core/api/operacion.models';
import { apiMessage } from '../../../core/api/api-error';

@Component({
  selector: 'app-editor-producto',
  imports: [ReactiveFormsModule],
  templateUrl: './editor-producto.component.html',
  styleUrl: './editor-producto.component.scss',
})
export class EditorProductoComponent implements OnInit, AfterViewInit, OnDestroy {
  readonly producto = input.required<Producto>();
  readonly cerrar = output<void>();
  readonly guardado = output<Producto>();
  @ViewChild('dialogo', { static: true }) dialogo!: ElementRef<HTMLDialogElement>;
  @ViewChild('archivo') archivo!: ElementRef<HTMLInputElement>;
  private readonly api = inject(AdministracionService);
  private original!: Producto;
  private foto?: File;
  readonly vistaPrevia = signal('');
  readonly trabajando = signal(false);
  readonly error = signal('');
  readonly conflicto = signal(false);
  readonly form = inject(FormBuilder).nonNullable.group({
    precio: [0, [Validators.required, Validators.min(0), Validators.max(99999999.99), Validators.pattern(/^\d+(\.\d{1,2})?$/)]],
    stock: [0, [Validators.required, Validators.min(0), Validators.max(2147483647), Validators.pattern(/^\d+$/)]],
    descripcion: ['', Validators.maxLength(500)],
  });

  ngOnInit() { this.cargar(this.producto()); }
  ngAfterViewInit() { this.dialogo.nativeElement.showModal(); }
  ngOnDestroy() { this.limpiarFoto(); }

  private valores(p: Producto) {
    return { precio: p.precio, stock: p.stock, descripcion: p.descripcion ?? '' };
  }

  private cargar(producto: Producto) {
    this.original = producto;
    this.form.reset(this.valores(producto));
    this.limpiarFoto();
    this.conflicto.set(false);
    this.error.set('');
  }

  fotoActual() { return this.vistaPrevia() || this.original.imagenUrl; }

  private limpiarFoto(borrarSeleccion = true) {
    if (this.vistaPrevia()) URL.revokeObjectURL(this.vistaPrevia());
    this.vistaPrevia.set('');
    this.foto = undefined;
    if (borrarSeleccion && this.archivo) this.archivo.nativeElement.value = '';
  }

  seleccionar(input: HTMLInputElement) {
    const archivo = input.files?.[0];
    if (!archivo) return;
    this.limpiarFoto(false);
    if (!['image/jpeg', 'image/png'].includes(archivo.type) || archivo.size > 5 * 1024 * 1024 || !archivo.size) {
      input.value = '';
      this.error.set('Selecciona una foto JPG o PNG de hasta 5 MB.');
      return;
    }
    this.error.set('');
    this.foto = archivo;
    this.vistaPrevia.set(URL.createObjectURL(archivo));
  }

  recargar() {
    this.trabajando.set(true);
    this.api.producto(this.original.id).subscribe({
      next: p => { this.cargar(p); this.trabajando.set(false); },
      error: e => { this.error.set(apiMessage(e, 'No se pudo actualizar la ficha.')); this.trabajando.set(false); },
    });
  }

  guardar() {
    if (this.trabajando() || this.conflicto() || this.form.invalid) return;
    const datos = new FormData();
    const cambios = { original: this.valores(this.original), nuevo: this.form.getRawValue(), fotoOriginal: this.original.imagenUrl ?? null };
    datos.append('cambios', new Blob([JSON.stringify(cambios)], { type: 'application/json' }));
    if (this.foto) datos.append('foto', this.foto);
    this.trabajando.set(true);
    this.error.set('');
    this.api.editarProducto(this.original.id, datos).subscribe({
      next: p => { this.trabajando.set(false); this.dialogo.nativeElement.close(); this.guardado.emit(p); },
      error: e => {
        this.conflicto.set(e instanceof HttpErrorResponse && e.status === 409);
        this.error.set(apiMessage(e, 'No se guardaron los cambios. Intenta nuevamente.'));
        this.trabajando.set(false);
      },
    });
  }

  cancelar(evento?: Event) {
    evento?.preventDefault();
    if (this.trabajando()) return;
    this.dialogo.nativeElement.close();
    this.cerrar.emit();
  }
}
