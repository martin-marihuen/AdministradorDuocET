CREATE DATABASE IF NOT EXISTS administrador_duoc_et
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE administrador_duoc_et;

CREATE TABLE IF NOT EXISTS computador_eft (
                                              id_computador   INT          NOT NULL AUTO_INCREMENT,
                                              codigo          VARCHAR(30)  NOT NULL,
    ubicacion       VARCHAR(120) NOT NULL,
    tipo_computador VARCHAR(20)  NOT NULL,
    estado_bloqueo  VARCHAR(15)  NOT NULL,
    motivo_bloqueo  VARCHAR(30)  NULL,
    numero_sala     INT          NULL,
    area_asignada   VARCHAR(60)  NULL,
    CONSTRAINT pk_computador_eft PRIMARY KEY (id_computador),
    CONSTRAINT un_computador_eft_codigo UNIQUE (codigo),
    CONSTRAINT chk_comp_tipo CHECK (tipo_computador IN ('LABORATORIO', 'ADMINISTRATIVO')),
    CONSTRAINT chk_comp_estado CHECK (estado_bloqueo IN ('BLOQUEADO', 'DESBLOQUEADO')),
    CONSTRAINT chk_comp_motivo CHECK (
                                         motivo_bloqueo IS NULL
                                         OR motivo_bloqueo IN ('USO_DE_IA', 'PAGINA_NO_SOLICITADA')
    ),
    CONSTRAINT chk_comp_admin_sin_bloqueo CHECK (
                                                    tipo_computador <> 'ADMINISTRATIVO'
                                                    OR (estado_bloqueo = 'DESBLOQUEADO' AND motivo_bloqueo IS NULL)
    )
    );

INSERT INTO computador_eft (codigo, ubicacion, tipo_computador, estado_bloqueo, motivo_bloqueo, numero_sala, area_asignada)
VALUES ('PC-LAB-01', 'Edificio A Piso 2', 'LABORATORIO', 'BLOQUEADO', 'USO_DE_IA', 201, NULL);

INSERT INTO computador_eft (codigo, ubicacion, tipo_computador, estado_bloqueo, motivo_bloqueo, numero_sala, area_asignada)
VALUES ('PC-ADM-03', 'Edificio B Piso 1', 'ADMINISTRATIVO', 'DESBLOQUEADO', NULL, NULL, 'Coordinación');

INSERT INTO computador_eft (codigo, ubicacion, tipo_computador, estado_bloqueo, motivo_bloqueo, numero_sala, area_asignada)
VALUES ('PC-LAB-02', 'Edificio A Piso 2', 'LABORATORIO', 'DESBLOQUEADO', NULL, 202, NULL);