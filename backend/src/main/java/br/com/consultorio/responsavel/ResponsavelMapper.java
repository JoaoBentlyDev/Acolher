package br.com.consultorio.responsavel;

import br.com.consultorio.common.util.CpfUtils;
import br.com.consultorio.common.util.TelefoneUtils;
import br.com.consultorio.responsavel.dto.ResponsavelRequest;
import br.com.consultorio.responsavel.dto.ResponsavelResponse;
import org.springframework.stereotype.Component;

@Component
public class ResponsavelMapper {

  public Responsavel toEntity(ResponsavelRequest request) {
    return new Responsavel(
        request.nome().trim(),
        CpfUtils.normalizar(request.cpf()),
        request.rg().trim(),
        request.dataNascimento(),
        request.endereco().trim(),
        TelefoneUtils.normalizar(request.telefone()),
        request.sexo(),
        request.email().trim().toLowerCase());
  }

  public void atualizarEntity(Responsavel entity, ResponsavelRequest request) {
    entity.atualizarDados(
        request.nome().trim(),
        CpfUtils.normalizar(request.cpf()),
        request.rg().trim(),
        request.dataNascimento(),
        request.endereco().trim(),
        TelefoneUtils.normalizar(request.telefone()),
        request.sexo(),
        request.email().trim().toLowerCase());
  }

  public ResponsavelResponse toResponse(Responsavel entity) {
    if (entity == null) {
      return null;
    }
    return new ResponsavelResponse(
        entity.getNome(),
        entity.getCpf(),
        entity.getRg(),
        entity.getDataNascimento(),
        entity.getEndereco(),
        entity.getTelefone(),
        entity.getSexo(),
        entity.getEmail());
  }
}
