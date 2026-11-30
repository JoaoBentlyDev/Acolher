package br.com.consultorio.paciente;

import br.com.consultorio.auth.ProfissionalPrincipal;
import br.com.consultorio.common.constants.ApiConstants;
import br.com.consultorio.common.constants.BusinessConstants;
import br.com.consultorio.paciente.dto.PacienteRequest;
import br.com.consultorio.paciente.dto.PacienteResponse;
import br.com.consultorio.paciente.dto.PacienteResumoResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping(ApiConstants.PACIENTES_PATH)
@Tag(name = "Pacientes", description = "Cadastro, busca e atualização de fichas de pacientes")
public class PacienteController {

  private final PacienteService pacienteService;

  public PacienteController(PacienteService pacienteService) {
    this.pacienteService = pacienteService;
  }

  @GetMapping
  @Operation(summary = "Listar pacientes do profissional com paginação e filtro por nome")
  public ResponseEntity<Page<PacienteResumoResponse>> listar(
      @AuthenticationPrincipal ProfissionalPrincipal principal,
      @RequestParam(required = false) String busca,
      @PageableDefault(
              size = BusinessConstants.DEFAULT_PAGE_SIZE,
              sort = "nome",
              direction = Sort.Direction.ASC)
          Pageable pageable) {
    int tamanhoLimitado = Math.min(pageable.getPageSize(), BusinessConstants.MAX_PAGE_SIZE);
    Pageable pageableSeguro =
        PageRequest.of(pageable.getPageNumber(), tamanhoLimitado, pageable.getSort());
    return ResponseEntity.ok(pacienteService.listar(principal.id(), busca, pageableSeguro));
  }

  @GetMapping("/{id}")
  @Operation(summary = "Buscar ficha completa do paciente com responsável, anotações e questionários")
  public ResponseEntity<PacienteResponse> buscarPorId(
      @AuthenticationPrincipal ProfissionalPrincipal principal, @PathVariable UUID id) {
    return ResponseEntity.ok(pacienteService.buscarPorId(principal.id(), id));
  }

  @PostMapping
  @Operation(summary = "Cadastrar novo paciente")
  public ResponseEntity<PacienteResponse> criar(
      @AuthenticationPrincipal ProfissionalPrincipal principal,
      @Valid @RequestBody PacienteRequest request) {
    PacienteResponse criado = pacienteService.criar(principal.id(), request);
    URI location =
        ServletUriComponentsBuilder.fromCurrentRequest()
            .path("/{id}")
            .buildAndExpand(criado.id())
            .toUri();
    return ResponseEntity.created(location).body(criado);
  }

  @PutMapping("/{id}")
  @Operation(summary = "Atualizar ficha cadastral do paciente")
  public ResponseEntity<PacienteResponse> atualizar(
      @AuthenticationPrincipal ProfissionalPrincipal principal,
      @PathVariable UUID id,
      @Valid @RequestBody PacienteRequest request) {
    return ResponseEntity.ok(pacienteService.atualizar(principal.id(), id, request));
  }
}
