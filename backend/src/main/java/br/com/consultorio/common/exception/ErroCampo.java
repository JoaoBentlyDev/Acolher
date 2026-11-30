package br.com.consultorio.common.exception;

/** Par campo/mensagem usado no array "erros" das respostas de validação. */
public record ErroCampo(String campo, String mensagem) {}
