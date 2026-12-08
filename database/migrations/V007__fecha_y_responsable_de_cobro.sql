-- El importe y el medio siguen perteneciendo al pedido ya cobrado.
ALTER TABLE pedidos
    ADD COLUMN fecha_cobro DATETIME(6) NULL,
    ADD COLUMN cobrado_por VARCHAR(100) NULL,
    ADD INDEX idx_pedidos_fecha_cobro (fecha_cobro);

-- Recuperar únicamente cobros que la auditoría identifica por pedido y turno.
UPDATE pedidos p
JOIN (
    SELECT p0.id AS pedido_id, MIN(a.id) AS auditoria_id
    FROM pedidos p0 JOIN auditorias a
      ON a.modulo = 'CAJA' AND a.accion = 'COBRO'
     AND LOCATE(CONCAT('Pedido ', p0.numero_pedido, ' cobrado en caja ', p0.cierre_caja_id, ' por '), a.detalles) = 1
    WHERE p0.estado = 'COBRADO' AND p0.fecha_cobro IS NULL
    GROUP BY p0.id
) eventos ON eventos.pedido_id = p.id
JOIN auditorias a ON a.id = eventos.auditoria_id
SET p.fecha_cobro = a.fecha_hora, p.cobrado_por = a.usuario
WHERE p.fecha_cobro IS NULL;
