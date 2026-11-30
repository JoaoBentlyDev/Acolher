package br.com.consultorio.common.constants;

/** Constantes de contrato HTTP da API. */
public final class ApiConstants {

  public static final String API_BASE_PATH = "/api/v1";
  public static final String AUTH_PATH = API_BASE_PATH + "/auth";
  public static final String AUTH_LOGIN_PATH = AUTH_PATH + "/login";
  public static final String PACIENTES_PATH = API_BASE_PATH + "/pacientes";

  public static final String BEARER_PREFIX = "Bearer ";
  public static final String TOKEN_TYPE = "Bearer";

  /** Base dos URIs de tipo usados nas respostas RFC 7807 (apenas identificadores). */
  public static final String PROBLEM_TYPE_BASE = "https://consultorio.com.br/problemas/";

  private ApiConstants() {}
}
