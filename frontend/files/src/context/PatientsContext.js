import React, { createContext, useCallback, useContext, useEffect, useMemo, useReducer } from 'react';
import PropTypes from 'prop-types';
import * as patientsService from '../services/patientsService';

const ACTIONS = {
  SET_LOADING: 'SET_LOADING',
  SET_PATIENTS: 'SET_PATIENTS',
  ADD_PATIENT: 'ADD_PATIENT',
  UPDATE_PATIENT: 'UPDATE_PATIENT',
  SET_ERROR: 'SET_ERROR',
};

const initialState = {
  patients: [],
  loading: true,
  error: null,
};

function patientsReducer(state, action) {
  switch (action.type) {
    case ACTIONS.SET_LOADING:
      return { ...state, loading: action.payload, error: null };
    case ACTIONS.SET_PATIENTS:
      return { ...state, patients: action.payload, loading: false, error: null };
    case ACTIONS.ADD_PATIENT:
      return {
        ...state,
        patients: [action.payload, ...state.patients],
        loading: false,
        error: null,
      };
    case ACTIONS.UPDATE_PATIENT:
      return {
        ...state,
        patients: state.patients.map((item) =>
          item.id === action.payload.id ? action.payload : item,
        ),
        loading: false,
        error: null,
      };
    case ACTIONS.SET_ERROR:
      return { ...state, loading: false, error: action.payload };
    default:
      return state;
  }
}

const PatientsContext = createContext(null);

export function PatientsProvider({ children }) {
  const [state, dispatch] = useReducer(patientsReducer, initialState);

  const carregarPacientes = useCallback(async () => {
    dispatch({ type: ACTIONS.SET_LOADING, payload: true });
    try {
      const lista = await patientsService.listar();
      dispatch({ type: ACTIONS.SET_PATIENTS, payload: lista });
    } catch (error) {
      dispatch({
        type: ACTIONS.SET_ERROR,
        payload: error.message || 'Não foi possível carregar os pacientes.',
      });
    }
  }, []);

  useEffect(() => {
    carregarPacientes();
  }, [carregarPacientes]);

  const buscarPacientePorId = useCallback(
    (id) => state.patients.find((item) => item.id === id) || null,
    [state.patients],
  );

  const criarPaciente = useCallback(async (dadosPaciente) => {
    const criado = await patientsService.criar(dadosPaciente);
    dispatch({ type: ACTIONS.ADD_PATIENT, payload: criado });
    return criado;
  }, []);

  const atualizarPaciente = useCallback(async (id, dadosAtualizados) => {
    const atualizado = await patientsService.atualizar(id, dadosAtualizados);
    dispatch({ type: ACTIONS.UPDATE_PATIENT, payload: atualizado });
    return atualizado;
  }, []);

  const adicionarAnotacao = useCallback(
    async (patientId, texto) => {
      const pacienteAtual = state.patients.find((item) => item.id === patientId);
      if (!pacienteAtual) {
        throw new Error('Paciente não encontrado.');
      }

      const novaAnotacao = {
        id: `note-${Date.now()}`,
        texto: texto.trim(),
        criadaEm: new Date().toISOString(),
      };

      const anotacoesAtualizadas = [novaAnotacao, ...(pacienteAtual.anotacoes || [])];
      const atualizado = await patientsService.atualizar(patientId, {
        anotacoes: anotacoesAtualizadas,
      });

      dispatch({ type: ACTIONS.UPDATE_PATIENT, payload: atualizado });
      return novaAnotacao;
    },
    [state.patients],
  );

  const value = useMemo(
    () => ({
      patients: state.patients,
      loading: state.loading,
      error: state.error,
      carregarPacientes,
      buscarPacientePorId,
      criarPaciente,
      atualizarPaciente,
      adicionarAnotacao,
    }),
    [
      state.patients,
      state.loading,
      state.error,
      carregarPacientes,
      buscarPacientePorId,
      criarPaciente,
      atualizarPaciente,
      adicionarAnotacao,
    ],
  );

  return <PatientsContext.Provider value={value}>{children}</PatientsContext.Provider>;
}

PatientsProvider.propTypes = {
  children: PropTypes.node.isRequired,
};

/**
 * Hook para acessar o estado e as ações de pacientes do contexto global.
 *
 * @returns {Object} Estado de pacientes e operações CRUD.
 */
export function usePatients() {
  const context = useContext(PatientsContext);
  if (!context) {
    throw new Error('usePatients deve ser utilizado dentro de um PatientsProvider.');
  }
  return context;
}
