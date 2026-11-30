package br.com.consultorio.common.constants;

/** Limites e regras de negócio compartilhados entre entidades, DTOs e validações. */
public final class BusinessConstants {

  public static final int NOME_MIN_LENGTH = 3;
  public static final int NOME_MAX_LENGTH = 150;
  public static final int EMAIL_MAX_LENGTH = 150;
  public static final int RG_MAX_LENGTH = 20;
  public static final int ENDERECO_MAX_LENGTH = 255;
  public static final int MOTIVO_CONSULTA_MAX_LENGTH = 2000;
  public static final int DETALHES_CLINICOS_MAX_LENGTH = 500;

  public static final int QUESTIONARIO_TITULO_MAX_LENGTH = 150;
  public static final int QUESTIONARIO_CONTEUDO_MAX_LENGTH = 10000;

  public static final int CPF_DIGITOS = 11;
  public static final int TELEFONE_MIN_DIGITOS = 10;
  public static final int TELEFONE_MAX_DIGITOS = 11;

  public static final int IDADE_MAIORIDADE = 18;

  public static final int DEFAULT_PAGE_SIZE = 20;
  public static final int MAX_PAGE_SIZE = 100;

  private BusinessConstants() {}
}
