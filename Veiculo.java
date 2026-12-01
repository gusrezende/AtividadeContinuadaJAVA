package br.edu.cs.poo.ac.seguro.entidades;

public class Veiculo implements Registro {
	private String placa;
	private int ano;
	private Segurado proprietario;
	private CategoriaVeiculo categoria;

	public Veiculo(String placa, int ano, Segurado proprietario, CategoriaVeiculo categoria) {
		this.placa = placa;
		this.ano = ano;
		this.proprietario = proprietario;
		this.categoria = categoria;
	}

	public String getPlaca() {
		return placa;
	}

	public void setPlaca(String placa) {
		this.placa = placa;
	}

	public int getAno() {
		return ano;
	}

	public void setAno(int ano) {
		this.ano = ano;
	}

	public Segurado getProprietario() {
		return proprietario;
	}

	public void setProprietario(Segurado proprietario) {
		this.proprietario = proprietario;
	}

	public CategoriaVeiculo getCategoria() {
		return categoria;
	}

	public void setCategoria(CategoriaVeiculo categoria) {
		this.categoria = categoria;
	}

	@Override
	public String getIdUnico() {
		return placa;
	}
}
