-- Costa Norte · Fase 6
-- Mantiene los pedidos históricos sin caja asociada y habilita la trazabilidad
-- de los cobros nuevos hacia el turno de caja correspondiente.
ALTER TABLE pedidos
    ADD COLUMN cierre_caja_id BIGINT NULL,
    ADD INDEX idx_pedidos_cierre_caja (cierre_caja_id),
    ADD CONSTRAINT fk_pedidos_cierre_caja
        FOREIGN KEY (cierre_caja_id) REFERENCES cierres_caja (id);
