package modelo;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import excecao.EstadoIlegalException;
import excecao.ArgumentoInvalidoException;
import personagem.Personagem;
import usuario.Aventureiro;

public class Partida {
	public enum Estado {
		ESCOLHENDO_SALAS,
		AGUARDANDO_CHEFE,
		CHEFE_DERROTADO,
		ENCERRADA
	}

	private static final int OPCOES_SALAS = 3;
	private final Aventureiro jogador;
	private final Personagem personagem;
	private final LocalDateTime inicio = LocalDateTime.now();
	private final List<Sala> salasDisponiveis = new ArrayList<>();
	private final List<Sala> salasPendentes = new ArrayList<>();
	private Sala salaAtual;
	private int andar = 1;
	private int ouro = 0;
	private int salasEscolhidas = 0;
	private Estado estado = Estado.ESCOLHENDO_SALAS;

	public Partida(Aventureiro jogador, Personagem personagem) {
		if (jogador == null || personagem == null) {
			throw new ArgumentoInvalidoException("A partida exige um aventureiro e um personagem.");
		}
		this.jogador = jogador;
		this.personagem = personagem;
	}

	public void avancarAndar() {
		if (estado != Estado.CHEFE_DERROTADO) {
			throw new EstadoIlegalException("Só é possível avançar após derrotar o chefe do andar.");
		}
		andar++;
		salasEscolhidas = 0;
		salasDisponiveis.clear();
		salasPendentes.clear();
		salaAtual = null;
		estado = Estado.ESCOLHENDO_SALAS;
	}

	public void definirSalas(List<Sala> salas) {
		if (estado != Estado.ESCOLHENDO_SALAS || !salasDisponiveis.isEmpty()
				|| !salasPendentes.isEmpty() || salasEscolhidas != 0) {
			throw new EstadoIlegalException("As salas deste andar já foram preparadas.");
		}
		if (salas == null || salas.size() != 7 || salas.stream().anyMatch(sala -> sala == null)) {
			throw new ArgumentoInvalidoException("Cada andar deve possuir exatamente sete salas válidas.");
		}
		salasDisponiveis.clear();
		salasPendentes.clear();
		salasPendentes.addAll(salas);
		reporOpcoesDeSala();
	}

	public Aventureiro getJogador() {
		return jogador;
	}

	public Personagem getPersonagem() {
		return personagem;
	}

	public int getAndar() {
		return andar;
	}

	public List<Sala> getSalasDisponiveis() {
		return Collections.unmodifiableList(salasDisponiveis);
	}

	public LocalDateTime getInicio() {
		return inicio;
	}

	public int getOuro() {
		return ouro;
	}

	public int getSalasEscolhidas() {
		return salasEscolhidas;
	}

	public Estado getEstado() {
		return estado;
	}

	public void setOuro(int ouro) {
		if (ouro < 0) {
			throw new ArgumentoInvalidoException("O ouro da partida não pode ser negativo.");
		}
		this.ouro = ouro;
	}

	public Sala getSalaAtual() {
		return salaAtual;
	}

	public void setSalaAtual(Sala salaAtual) {
		if (estado != Estado.ESCOLHENDO_SALAS || this.salaAtual != null
				|| salaAtual == null || !salasDisponiveis.contains(salaAtual)) {
			throw new EstadoIlegalException("A sala selecionada não está disponível nesta etapa da partida.");
		}
		this.salaAtual = salaAtual;
	}

	public void prepararAndar() {
		if (estado != Estado.ESCOLHENDO_SALAS || !salasDisponiveis.isEmpty()
				|| !salasPendentes.isEmpty() || salasEscolhidas != 0) {
			throw new EstadoIlegalException("Não é possível preparar as salas neste estado da partida.");
		}
		List<Sala> salas = new ArrayList<>();

		List<TipoSala> candidatas = new ArrayList<>(List.of(TipoSala.COMBATE, TipoSala.COMBATE, TipoSala.COMBATE,
				TipoSala.VAZIA, TipoSala.LOJA, TipoSala.DESCANSO, TipoSala.TESOURO, TipoSala.MISTERIOSA));
		Collections.shuffle(candidatas);

		for (TipoSala tipo : candidatas) {
			salas.add(new Sala(tipo));
		}

		this.definirSalas(salas);
		this.salasEscolhidas = 0;
	}

	public void concluirSala() {
		if (estado != Estado.ESCOLHENDO_SALAS || salaAtual == null
				|| !salasDisponiveis.remove(salaAtual)) {
			throw new EstadoIlegalException("Não há uma sala selecionada para concluir.");
		}
		salaAtual = null;
		salasEscolhidas++;
		if (salasEscolhidas == 3) {
			estado = Estado.AGUARDANDO_CHEFE;
		} else {
			reporOpcoesDeSala();
		}
	}

	public void cancelarSala() {
		if (salaAtual == null) {
			throw new EstadoIlegalException("Não há uma sala selecionada para cancelar.");
		}
		salaAtual = null;
	}

	public void registrarVitoriaChefe() {
		if (estado != Estado.AGUARDANDO_CHEFE) {
			throw new EstadoIlegalException("Não há um chefe aguardando ser derrotado.");
		}
		estado = Estado.CHEFE_DERROTADO;
	}

	public void encerrar() {
		if (estado == Estado.ENCERRADA) {
			throw new EstadoIlegalException("A partida já foi encerrada.");
		}
		salaAtual = null;
		estado = Estado.ENCERRADA;
	}

	private void reporOpcoesDeSala() {
		while (salasDisponiveis.size() < OPCOES_SALAS && !salasPendentes.isEmpty()) {
			salasDisponiveis.add(salasPendentes.remove(0));
		}
	}
}
