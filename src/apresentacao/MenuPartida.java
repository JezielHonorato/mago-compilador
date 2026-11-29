package apresentacao;

import java.util.List;
import modelo.Partida;
import modelo.Sala;
import personagem.Personagem;
import personagem.TipoPersonagem;
import usuario.Usuario;

public class MenuPartida {
	private final Console console;
	private final Usuario usuarioLogado;
	Personagem personagem;

	public MenuPartida(Console console, Usuario usuarioLogado) {
		this.console = console;
		this.usuarioLogado = usuarioLogado;
	}

	public void exibir() {
		console.printTitulo(usuarioLogado.getLogin());
		console.println("!===! Nova Partida - Cadastrar Personagem !===!");

		console.println("Escolha o tipo do seu personagem");
		for (TipoPersonagem tipo : TipoPersonagem.values()) {
			console.println((tipo.ordinal() + 1) + ") " + tipo.getNome());
		}
		console.println("0) Voltar");
		int opcaoClasse = console.lerRangeInteiro("Opção:", 0, TipoPersonagem.values().length);
		if (opcaoClasse == 0) {
			return;
		}
		TipoPersonagem tipoPersonagem = TipoPersonagem.values()[opcaoClasse - 1];

		String nome = console.lerLinha("Escolha o nome do seu personagem (digite 0 para voltar):");
		if (nome.equals("0")) {
			return;
		}

		personagem = Personagem.criar(tipoPersonagem, nome);
		iniciarPartida(personagem);
	}

	private void iniciarPartida(Personagem personagem) {
		console.printTitulo(usuarioLogado.getLogin());

		this.exibirMenuPartida(null);

	}

	private void exibirMenuPartida(Partida partida) {
		console.println("=== Menu da Partida ===");
		console.println("1) Explorar Nova Sala");
		console.println("2) Inventário");
		console.println("3) Ver Status do Personagem");
		console.println("0) Sair da Partida");

		int opcao = console.lerRangeInteiro("Escolha uma opção:", 0, 3);
		switch (opcao) {
			case 1 -> exibirSalasDisponiveis(partida);
			case 2 -> exibirMenuInventario();
			case 3 -> exibirStatusPersonagem();
			case 0 -> console.println("Saindo da partida...");
		}

		exibirMenuPartida(partida);
	}

	private void exibirStatusPersonagem() {
		console.println("=== Status do Personagem ===");
		console.println("Nome: " + personagem.getNome());
		console.println("Vida: " + personagem.getVida() + "/" + personagem.getVidaMaxima());
		console.println("Ataque: " + personagem.getAtaque());
		console.println("Defesa: " + personagem.getDefesa());
	}

	private void exibirMenuInventario() {
		console.println("=== Inventário ===");
		console.println("1) Listar Itens");
		console.println("2) Usar Item");
		console.println("0) Voltar");

		int opcao = console.lerRangeInteiro("Escolha uma opção:", 0, 2);
		switch (opcao) {
			case 1 -> exibirInventario();
			case 2 -> usarItem();
			case 0 -> this.exibirMenuPartida(null);
		}
	}

	private void usarItem() {
		console.println("=== Usar Item ===");
		int escolha = console.lerRangeInteiro("Escolha o número do item que deseja usar (0 para voltar):", 0,
				personagem.getInventario().getItens().size());

		if (escolha == 0) {
			return;
		}

		personagem.usarItem(personagem.getInventario().getItens().get(escolha - 1));
	}

	private void exibirInventario() {
		console.println("=== Itens no Inventário ===");

		for (int i = 0; i < personagem.getInventario().getItens().size(); i++) {
			console.println((i + 1) + ") " + personagem.getInventario().getItens().get(i).descricao());
		}
	}

	private void exibirSalasDisponiveis(Partida partida) {
		List<Sala> salas = partida.getSalasDisponiveis();
		for (int i = 0; i < 3; i++) {
			console.println((i + 1) + ") " + salas.get(i).getTipo().getDescricao());
		}
		console.println("0) Voltar");

		int opcao = console.lerRangeInteiro("Escolha uma opção:", 0, 3);
		switch (opcao) {
			case 1, 2, 3 -> entrarSala(opcao);
			case 0 -> this.exibirMenuPartida(partida);
		}
	}

	private void entrarSala(int indiceSala) {
		
	}
}