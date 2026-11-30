package br.com.consultorio.paciente;

import br.com.consultorio.paciente.dto.PacienteResumoRow;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PacienteRepository extends JpaRepository<Paciente, UUID> {

  @Query(
      """
      SELECT new br.com.consultorio.paciente.dto.PacienteResumoRow(
          p.id, p.nome, p.dataNascimento, p.telefone, p.sexo
      )
      FROM Paciente p
      WHERE p.profissional.id = :profissionalId
      """)
  Page<PacienteResumoRow> findResumosByProfissionalId(
      @Param("profissionalId") UUID profissionalId, Pageable pageable);

  @Query(
      """
      SELECT new br.com.consultorio.paciente.dto.PacienteResumoRow(
          p.id, p.nome, p.dataNascimento, p.telefone, p.sexo
      )
      FROM Paciente p
      WHERE p.profissional.id = :profissionalId
        AND FUNCTION(
              'TRANSLATE',
              LOWER(p.nome),
              'áàâãäéèêëíìîïóòôõöúùûüç',
              'aaaaaeeeeiiiiooooouuuuc'
            ) LIKE :termo
      """)
  Page<PacienteResumoRow> findResumosByProfissionalIdAndBusca(
      @Param("profissionalId") UUID profissionalId,
      @Param("termo") String termo,
      Pageable pageable);

  @EntityGraph(attributePaths = "responsavel")
  Optional<Paciente> findWithResponsavelByIdAndProfissionalId(UUID id, UUID profissionalId);

  Optional<Paciente> findByIdAndProfissionalId(UUID id, UUID profissionalId);

  boolean existsByIdAndProfissionalId(UUID id, UUID profissionalId);

  boolean existsByProfissionalIdAndCpf(UUID profissionalId, String cpf);

  boolean existsByProfissionalIdAndCpfAndIdNot(UUID profissionalId, String cpf, UUID id);
}
