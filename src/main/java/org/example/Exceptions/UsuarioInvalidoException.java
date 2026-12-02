package org.example.Exceptions;

public class UsuarioInvalidoException extends RegraDoJogoException {
    public UsuarioInvalidoException() {
        super("E-mail ou senha incorretos.");
    }
}
