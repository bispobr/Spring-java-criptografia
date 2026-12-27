-- Alinha o tipo físico do identificador ao Long utilizado pela entidade JPA.
-- A alteração preserva a coluna identity criada na V1 e evita divergência com Hibernate ddl-auto=validate.
ALTER TABLE tb_dados_sensivel
    ALTER COLUMN id BIGINT;
