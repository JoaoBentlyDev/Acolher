package br.com.consultorio.questionario;

import br.com.consultorio.auth.ProfissionalPrincipal;
import br.com.consultorio.common.constants.ApiConstants;
import br.com.consultorio.questionario.dto.QuestionarioRequest;
import br.com.consultorio.questionario.dto.QuestionarioResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(ApiConstants.PACIENTES_PATH + "/{id}/questionarios")
@Tag(name = "Questionários", description = "Questionários clínicos aplicados ao paciente")
public class QuestionarioController {

  private final QuestionarioService questionarioService;

  public QuestionarioController(QuestionarioService questionarioService) {
    this.questionarioService = questionarioService;
  }

  @GetMapping
  @Operation(summary = "Listar questionários aplicados ao paciente")
  public ResponseEntity<List<QuestionarioResponse>> listar(
      @AuthenticationPrincipal ProfissionalPrincipal principal, @PathVariable UUID id) {
    return ResponseEntity.ok(questionarioService.listarPorPaciente(principal.id(), id));
  }

  // TODO: estrutura do questionário será definida em versão futura
  @PostMapping
  @Operation(summary = "Registrar questionário básico (estrutura definitiva em versão futura)")
  public ResponseEntity<QuestionarioResponse> criar(
      @AuthenticationPrincipal ProfissionalPrincipal principal,
      @PathVariable UUID id,
      @Valid @RequestBody QuestionarioRequest request) {
    QuestionarioResponse criado = questionarioService.criar(principal.id(), id, request);
    return ResponseEntity.status(HttpStatus.CREATED).body(criado);
  }
}
