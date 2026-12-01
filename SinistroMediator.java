package br.edu.cs.poo.ac.seguro.mediators;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import br.edu.cs.poo.ac.seguro.daos.ApoliceDAO;
import br.edu.cs.poo.ac.seguro.daos.SinistroDAO;
import br.edu.cs.poo.ac.seguro.daos.VeiculoDAO;
import br.edu.cs.poo.ac.seguro.entidades.Apolice;
import br.edu.cs.poo.ac.seguro.entidades.Registro;
import br.edu.cs.poo.ac.seguro.entidades.Sinistro;
import br.edu.cs.poo.ac.seguro.entidades.TipoSinistro;
import br.edu.cs.poo.ac.seguro.entidades.Veiculo;
import br.edu.cs.poo.ac.seguro.excecoes.ExcecaoValidacaoDados;

public class SinistroMediator {

	private static final SinistroMediator instancia = new SinistroMediator();

	private VeiculoDAO daoVeiculo = new VeiculoDAO();
	private ApoliceDAO daoApolice = new ApoliceDAO();
	private SinistroDAO daoSinistro = new SinistroDAO();

	private SinistroMediator() {
	}

	public static SinistroMediator getInstancia() {
		return instancia;
	}

	public String incluirSinistro(DadosSinistro dados, LocalDateTime dataHoraAtual) throws ExcecaoValidacaoDados {
		ExcecaoValidacaoDados excecao = new ExcecaoValidacaoDados();
		List<String> mensagens = excecao.getMensagens();

		if (dados == null) {
			mensagens.add("Dados do sinistro devem ser informados");
			throw excecao;
		}

		LocalDateTime dataHoraSinistro = dados.getDataHoraSinistro();
		if (dataHoraSinistro == null) {
			mensagens.add("Data/hora do sinistro deve ser informada");
		} else if (dataHoraAtual != null && !dataHoraSinistro.isBefore(dataHoraAtual)) {
			mensagens.add("Data/hora do sinistro deve ser menor que a data/hora atual");
		}

		Veiculo veiculo = null;
		if (StringUtils.ehNuloOuBranco(dados.getPlaca())) {
			mensagens.add("Placa do Ve\u00edculo deve ser informada");
		} else {
			veiculo = daoVeiculo.buscar(dados.getPlaca());
			if (veiculo == null) {
				mensagens.add("Ve\u00edculo n\u00e3o cadastrado");
			}
		}

		if (StringUtils.ehNuloOuBranco(dados.getUsuarioRegistro())) {
			mensagens.add("Usu\u00e1rio do registro de sinistro deve ser informado");
		}

		if (dados.getValorSinistro() <= 0) {
			mensagens.add("Valor do sinistro deve ser maior que zero");
		}

		TipoSinistro tipo = TipoSinistro.getTipoSinistro(dados.getCodigoTipoSinistro());
		if (tipo == null) {
			mensagens.add("C\u00f3digo do tipo de sinistro inv\u00e1lido");
		}

		if (!mensagens.isEmpty()) {
			throw excecao;
		}

		Apolice apolice = buscarApoliceVigente(dados.getPlaca(), dataHoraSinistro);
		if (apolice == null) {
			mensagens.add("N\u00e3o existe ap\u00f3lice vigente para o ve\u00edculo");
			throw excecao;
		}

		BigDecimal valorSinistro = new BigDecimal(dados.getValorSinistro());
		if (apolice.getValorMaximoSegurado() != null
				&& valorSinistro.compareTo(apolice.getValorMaximoSegurado()) > 0) {
			mensagens.add("Valor do sinistro n\u00e3o pode ultrapassar o valor m\u00e1ximo segurado constante na ap\u00f3lice");
			throw excecao;
		}

		int sequencial = obterProximoSequencial(apolice.getNumero());
		String numeroSinistro = "S" + apolice.getNumero() + String.format("%03d", sequencial);

		Sinistro sinistro = new Sinistro(numeroSinistro, veiculo, dataHoraSinistro, dataHoraAtual,
				dados.getUsuarioRegistro(), valorSinistro, tipo);
		sinistro.setNumeroApolice(apolice.getNumero());
		sinistro.setSequencial(sequencial);

		if (!daoSinistro.incluir(sinistro)) {
			mensagens.add("Erro ao incluir sinistro");
			throw excecao;
		}
		return numeroSinistro;
	}

	private Apolice buscarApoliceVigente(String placa, LocalDateTime dataHoraSinistro) {
		Registro[] registros = daoApolice.buscarTodos();
		for (Registro registro : registros) {
			Apolice apolice = (Apolice) registro;
			if (apolice.getVeiculo() == null || apolice.getDataInicioVigencia() == null) {
				continue;
			}
			if (!placa.equals(apolice.getVeiculo().getPlaca())) {
				continue;
			}
			LocalDate inicio = apolice.getDataInicioVigencia();
			LocalDate fim = inicio.plusYears(1);
			LocalDateTime inicioVigencia = inicio.atStartOfDay();
			LocalDateTime fimVigencia = fim.atStartOfDay();
			if (!dataHoraSinistro.isBefore(inicioVigencia) && dataHoraSinistro.isBefore(fimVigencia)) {
				return apolice;
			}
		}
		return null;
	}

	private int obterProximoSequencial(String numeroApolice) {
		Registro[] registros = daoSinistro.buscarTodos();
		List<Sinistro> sinistrosApolice = new ArrayList<>();
		for (Registro registro : registros) {
			Sinistro sinistro = (Sinistro) registro;
			if (numeroApolice.equals(sinistro.getNumeroApolice())) {
				sinistrosApolice.add(sinistro);
			}
		}
		if (sinistrosApolice.isEmpty()) {
			return 1;
		}
		Collections.sort(sinistrosApolice, new ComparadorSinistroSequencial());
		return sinistrosApolice.get(sinistrosApolice.size() - 1).getSequencial() + 1;
	}
}
