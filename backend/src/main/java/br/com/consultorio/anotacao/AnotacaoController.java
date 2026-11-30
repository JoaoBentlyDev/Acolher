package br.com.consultorio.anotacao;

import br.com.consultorio.anotacao.dto.AnotacaoRequest;
import br.com.consultorio.anotacao.dto.AnotacaoResponse;
import br.com.consultorio.auth.ProfissionalPrincipal;
import br.com.consultorio.common.constants.ApiConstants;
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
@RequestMapping(ApiConstants.PACIENTES_PATH + "/{id}/anotacoes")
@Tag(name = "Anotações", description = "Anotações clínicas do prontuário do paciente")
public class AnotacaoController {

  private final AnotacaoService anotacaoService;

  public AnotacaoController(AnotacaoService anotacaoService) {
    this.anotacaoService = anotacaoService;
  }

  @GetMapping
  @Operation(summary = "Listar anotações do paciente da mais recente para a mais antiga")
  public ResponseEntity<List<AnotacaoResponse>> listar(
      @AuthenticationPrincipal ProfissionalPrincipal principal, @PathVariable UUID id) {
    return ResponseEntity.ok(anotacaoService.listarPorPaciente(principal.id(), id));
  }

  @PostMapping
  @Operation(summary = "Registrar nova anotação no prontuário do paciente")
  public ResponseEntity<AnotacaoResponse> criar(
      @AuthenticationPrincipal ProfissionalPrincipal principal,
      @PathVariable UUID id,
      @Valid @RequestBody AnotacaoRequest request) {
    AnotacaoResponse criada = anotacaoService.criar(principal.id(), id, request);
    return ResponseEntity.status(HttpStatus.CREATED).body(criada);
  }
}
