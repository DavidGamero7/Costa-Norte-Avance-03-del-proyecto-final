# Costa Norte Web

Frontend Angular del POS Costa Norte. Sustituirá al paquete React/Vite heredado y consumirá exclusivamente el backend Spring Boot estabilizado.

## Inicio local

Primero inicia el backend en `http://localhost:8081`. Luego, desde esta carpeta:

```powershell
npm start
```

Abre `http://localhost:4200`.

## Validaciones

```powershell
npm run lint
npm run build
npm test
```

## Estructura

- `core`: configuración transversal y servicios de infraestructura.
- `shared`: componentes reutilizables.
- `features/auth`: autenticación y acceso.
- `features/operacion`: carta, pedidos, mesas y clientes.
- `features/administracion`: personal, productos, caja y usuarios.
- `environments`: URL de backend por ambiente.

La base de rutas, sistema visual, autenticación JWT y operación diaria están creados. La siguiente etapa implementará administración de personal, carta, caja, usuarios y actividad.
