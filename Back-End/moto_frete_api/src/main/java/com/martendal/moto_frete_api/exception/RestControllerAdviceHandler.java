package com.martendal.moto_frete_api.exception;

import com.martendal.moto_frete_api.exception.autenticacao.LoginJaExisteException;
import com.martendal.moto_frete_api.exception.autenticacao.RoleInvalidaException;
import com.martendal.moto_frete_api.exception.autenticacao.TokenInvalidoException;
import com.martendal.moto_frete_api.exception.entities.*;
import com.martendal.moto_frete_api.exception.entities.frete.*;
import com.martendal.moto_frete_api.exception.entities.motoboy.DadosVeiculoInvalidosException;
import com.martendal.moto_frete_api.exception.entities.motoboy.LocalizacaoMotoboyNaoInformadaException;
import com.martendal.moto_frete_api.exception.response.FieldErrorResponse;
import com.martendal.moto_frete_api.exception.response.ResponseException;
import com.martendal.moto_frete_api.exception.rota.EnderecoNaoEncontradoException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Arrays;
import java.util.Date;
import java.util.List;

@RestControllerAdvice
public class RestControllerAdviceHandler {

    @ExceptionHandler(DataDeNascimentoInvalidaException.class)
    public ResponseEntity<ResponseException> handlerBadRequest(DataDeNascimentoInvalidaException ex)   {
        FieldErrorResponse fieldError = new FieldErrorResponse("dtNascimento", ex.getMessage());

        ResponseException response = new ResponseException(
                ex.getMessage(),
                HttpStatus.BAD_REQUEST.value(),
                new Date().getTime(),
                List.of(fieldError)
        );

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }

    @ExceptionHandler(DadosOrigemOuDestinoNaoPodeInvalidosException.class)
    public ResponseEntity<ResponseException> handlerBadRequest(DadosOrigemOuDestinoNaoPodeInvalidosException ex)   {
        ResponseException respose = new ResponseException(
                ex.getMessage(),
                HttpStatus.BAD_REQUEST.value(),
                new Date().getTime(),
                null
        );

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(respose);
    }

    @ExceptionHandler(UsuarioNaoPodeSerNullException.class)
    public ResponseEntity<ResponseException> handlerBadRequest(UsuarioNaoPodeSerNullException ex)   {
        ResponseException respose = new ResponseException(
                ex.getMessage(),
                HttpStatus.BAD_REQUEST.value(),
                new Date().getTime(),
                null
        );

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(respose);
    }

    @ExceptionHandler(DadosObrigatoriosException.class)
    public ResponseEntity<ResponseException> handlerBadRequest(DadosObrigatoriosException ex)   {
        ResponseException respose = new ResponseException(
                ex.getMessage(),
                HttpStatus.BAD_REQUEST.value(),
                new Date().getTime(),
                null
        );

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(respose);
    }

    @ExceptionHandler(NaoPodeSerDeletadoException.class)
    public ResponseEntity<ResponseException> handlerBadRequest(NaoPodeSerDeletadoException ex) {
        ResponseException respose = new ResponseException(
                ex.getMessage(),
                HttpStatus.BAD_REQUEST.value(),
                new Date().getTime(),
                null
        );

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(respose);
    }

    @ExceptionHandler(UsernameNotFoundException.class)
    public ResponseEntity<ResponseException> handlerNotFound(UsernameNotFoundException ex) {
        ResponseException response = new ResponseException(
                ex.getMessage(),
                HttpStatus.NOT_FOUND.value(),
                new Date().getTime(),
                null
        );

        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(response);
    }

    @ExceptionHandler(DadosVeiculoInvalidosException.class)
    public ResponseEntity<ResponseException> handlerBadRequest(DadosVeiculoInvalidosException ex) {
        ResponseException response = new ResponseException(
                ex.getMessage(),
                HttpStatus.BAD_REQUEST.value(),
                new Date().getTime(),
                null
        );

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(response);
    }

    @ExceptionHandler(EnderecoNaoEncontradoException.class)
    public ResponseEntity<ResponseException> handlerNotFound(EnderecoNaoEncontradoException ex) {
        FieldErrorResponse fieldError = new FieldErrorResponse("endereco", ex.getMessage());

        ResponseException response = new ResponseException(
                ex.getMessage(),
                HttpStatus.NOT_FOUND.value(),
                new Date().getTime(),
                List.of(fieldError)
        );

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);

    }

    @ExceptionHandler(LocalizacaoMotoboyNaoInformadaException.class)
    public ResponseEntity<ResponseException> handlerBadRequest(LocalizacaoMotoboyNaoInformadaException ex) {
        ResponseException response = new ResponseException(
                ex.getMessage(),
                HttpStatus.BAD_REQUEST.value(),
                new Date().getTime(),
                null
        );

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(response);
    }

    @ExceptionHandler(LimiteDeFretesException.class)
    public ResponseEntity<ResponseException> handlerBadRequest(LimiteDeFretesException ex) {
        FieldErrorResponse fieldError = new FieldErrorResponse("limiteFretes", ex.getMessage());

        ResponseException response = new ResponseException(
                ex.getMessage(),
                HttpStatus.BAD_REQUEST.value(),
                new Date().getTime(),
                List.of(fieldError)
        );

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }

    @ExceptionHandler(FreteJaSolicitadoParaEssasLocalidadesException.class)
    public  ResponseEntity<ResponseException> handlerBadRequest(FreteJaSolicitadoParaEssasLocalidadesException ex) {
        FieldErrorResponse fieldError = new FieldErrorResponse("limite", ex.getMessage());

        ResponseException response = new ResponseException(
                "Frete já solicitado com esses endereços",
                HttpStatus.BAD_REQUEST.value(),
                new Date().getTime(),
                List.of(fieldError)
        );

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }

    @ExceptionHandler(RoleInvalidaException.class)
    public ResponseEntity<ResponseException> handlerBadRequest(RoleInvalidaException ex) {
        ResponseException response = new ResponseException(
                ex.getMessage(),
                HttpStatus.BAD_REQUEST.value(),
                new Date().getTime(),
                null
        );

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(response);
    }

    @ExceptionHandler(CpfJaCadastradoException.class)
    public ResponseEntity<ResponseException> handlerBadRequest(CpfJaCadastradoException ex) {

        FieldErrorResponse fieldError = new FieldErrorResponse("cpf", ex.getMessage());

        ResponseException response = new ResponseException(
                "Erro ao cadastrar usuário",
                HttpStatus.CONFLICT.value(),
                new Date().getTime(),
                List.of(fieldError) // <-- envia o campo e a mensagem
        );

        return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
    }

    @ExceptionHandler(CnpjJaCadastradoException.class)
    public ResponseEntity<ResponseException> handlerBadRequest(CnpjJaCadastradoException ex) {

        FieldErrorResponse fieldError = new FieldErrorResponse("cpnj", ex.getMessage());

        ResponseException response = new ResponseException(
                "Erro ao cadastrar usuário",
                HttpStatus.CONFLICT.value(),
                new Date().getTime(),
                List.of(fieldError) // <-- envia o campo e a mensagem
        );

        return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
    }

    @ExceptionHandler(FreteNaoPodeSerConcluidoException.class)
    public ResponseEntity<ResponseException> handlerBadRequest(FreteNaoPodeSerConcluidoException ex) {
        ResponseException response = new ResponseException(
                ex.getMessage(),
                HttpStatus.BAD_REQUEST.value(),
                new Date().getTime(),
                null
        );

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(response);
    }

    @ExceptionHandler(FreteNaoDisponivelException.class)
    public ResponseEntity<ResponseException> handlerBadRequest(FreteNaoDisponivelException ex) {
        ResponseException response = new ResponseException(
                "Frete não está disponivel",
                HttpStatus.BAD_REQUEST.value(),
                new Date().getTime(),
                null
        );

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(response);
    }

    @ExceptionHandler(NaoEncontradoException.class)
    public ResponseEntity<ResponseException> handlerNotFound(NaoEncontradoException ex) {
        ResponseException response = new ResponseException(
                ex.getMessage(),
                HttpStatus.NOT_FOUND.value(),
                new Date().getTime(),
                null
        );


        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(response);
    }

    @ExceptionHandler(LoginNaoEncontradoException.class)
    public ResponseEntity<ResponseException> handlerNotFound(LoginNaoEncontradoException ex) {

        FieldErrorResponse fieldError = new FieldErrorResponse("login", ex.getMessage());

        ResponseException response = new ResponseException(
                "Erro ao logar",
                HttpStatus.NOT_FOUND.value(),
                new Date().getTime(),
                List.of(fieldError)
        );

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
    }

    @ExceptionHandler(FreteExistenteParaCriadorException.class)
    public ResponseEntity<ResponseException> handlerFreteAssociado(FreteExistenteParaCriadorException ex) {
        ResponseException response = new ResponseException(
                "Há frete associado a esse usuário",
                HttpStatus.CONFLICT.value(),
                new Date().getTime(),
                null
        );

        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(response);
    }

    @ExceptionHandler(LoginJaExisteException.class)
    public ResponseEntity<ResponseException> handlerConflict(LoginJaExisteException ex) {

        FieldErrorResponse fieldError = new FieldErrorResponse("login", ex.getMessage());

        ResponseException response = new ResponseException(
                "Erro ao cadastrar usuário",
                HttpStatus.CONFLICT.value(),
                new Date().getTime(),
                List.of(fieldError) // <-- envia o campo e a mensagem
        );

        return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
    }

    @ExceptionHandler(TokenInvalidoException.class)
    public ResponseEntity<String> handlerConflict(TokenInvalidoException ex) {

        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body("token invalido");
    }

    // @JsonFormat usado na dt_nascimento
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ResponseException> handleInvalidDateFormat(HttpMessageNotReadableException ex) {
        ResponseException response = new ResponseException(
                "Formato da data de aniversário deve ser (aaaa-mm-dd)",
                HttpStatus.BAD_REQUEST.value(),
                new Date().getTime(),
                null
        );

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(response);
    }

    //Para @VALID
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ResponseException> handleValidations(MethodArgumentNotValidException ex) {

        List<FieldErrorResponse> errors = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(error -> new FieldErrorResponse(
                        error.getField(),
                        error.getDefaultMessage()
                ))
                .toList();

        ResponseException response = new ResponseException(

                "Erro de validação",
                HttpStatus.BAD_REQUEST.value(),
                new Date().getTime(),
                errors
        );

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(response);

    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ResponseException> handle(Exception ex) throws Exception {
        if (ex instanceof AuthenticationException) {
            throw ex;
        }else {

            System.out.println("message: " + ex.getMessage());
            System.out.println("stackTrace: " + Arrays.toString(ex.getStackTrace()));

            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                    new ResponseException(
                            "Erro interno da aplicação. Tente novamente mais tarde ou entre em contato com o time de suporte.",
                            HttpStatus.INTERNAL_SERVER_ERROR.value(),
                            new Date().getTime()
                    )
            );
        }
    }

}
