# Costa Norte

Este directorio concentra la continuidad del proyecto Costa Norte.

- El plan de trabajo está en `PLAN_MAESTRO_COSTA_NORTE.md` y su versión PDF.
- `database/snapshots` conserva respaldos fechados de la base MySQL `ejemplo`.
- `database/migrations` recibirá solamente migraciones incrementales; no se deben usar dumps destructivos durante el desarrollo.
- `backend` será la copia de trabajo del proyecto Spring Boot una vez preparada para la Fase 1.
- `frontend` será el proyecto Angular nuevo.

No se deben versionar archivos `.env` con contraseñas, claves JWT u otros secretos. Cada componente debe entregar un `.env.example` sin valores sensibles.
