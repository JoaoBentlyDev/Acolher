import { MOCK_PATIENTS } from '../data/mockPatients';

const SIMULATED_DELAY_MS = 120;

// Cópia em memória para simular persistência durante a execução do app.
// Futuramente, substitua apenas as implementações abaixo por chamadas HTTP (fetch/axios).
let patientsStore = MOCK_PATIENTS.map((patient) => ({
  ...patient,
  responsavel: patient.responsavel ? { ...patient.responsavel } : null,
  anotacoes: patient.anotacoes.map((note) => ({ ...note })),
  questionarios: [...patient.questionarios],
}));

const aguardar = (ms = SIMULATED_DELAY_MS) =>
  new Promise((resolve) => {
    setTimeout(resolve, ms);
  });

const clonarPaciente = (paciente) => ({
  ...paciente,
  responsavel: paciente.responsavel ? { ...paciente.responsavel } : null,
  anotacoes: (paciente.anotacoes || []).map((nota) => ({ ...nota })),
  questionarios: [...(paciente.questionarios || [])],
});

/**
 * Lista todos os pacientes cadastrados.
 *
 * @returns {Promise<Array>} Lista de pacientes.
 */
export async function listar() {
  await aguardar();
  return patientsStore.map(clonarPaciente);
}

/**
 * Busca um paciente específico pelo identificador.
 *
 * @param {string} id - ID do paciente.
* @returns {Promise<Object|null>} Paciente encontrado ou null.
*/
export async function buscarPorId(id) {
  await aguardar();
  const encontrado = patientsStore.find((item) => item.id === id);
  return encontrado ? clonarPaciente(encontrado) : null;
}

/**
 * Cria um novo paciente na base em memória.
 *
 * @param {Object} dadosPaciente - Dados do novo paciente.
 * @returns {Promise<Object>} Paciente criado com ID gerado.
 */
export async function criar(dadosPaciente) {
  await aguardar();
  const novoPaciente = clonarPaciente({
    ...dadosPaciente,
    id: `pat-${Date.now()}`,
    anotacoes: [],
    questionarios: [],
  });

  patientsStore = [novoPaciente, ...patientsStore];
  return clonarPaciente(novoPaciente);
}

/**
 * Atualiza os dados de um paciente existente (incluindo ficha ou novas anotações).
 *
 * @param {string} id - ID do paciente.
 * @param {Object} dadosAtualizados - Campos atualizados do paciente.
 * @returns {Promise<Object>} Paciente atualizado.
 */
export async function atualizar(id, dadosAtualizados) {
  await aguardar();
  let atualizado = null;

  patientsStore = patientsStore.map((item) => {
    if (item.id !== id) {
      return item;
    }

    atualizado = clonarPaciente({
      ...item,
      ...dadosAtualizados,
      id: item.id,
    });
    return atualizado;
  });

  if (!atualizado) {
    throw new Error('Paciente não encontrado.');
  }

  return clonarPaciente(atualizado);
}
