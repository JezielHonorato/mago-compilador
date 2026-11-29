package apresentacao;

import personagem.Personagem;
import personagem.TipoPersonagem;
import usuario.Usuario;

public class MenuPartida {
	private final Console console;
	private final Usuario usuarioLogado;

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

		Personagem personagem = Personagem.criar(tipoPersonagem, nome);
		iniciarPartida(personagem);
	}

	private void iniciarPartida(Personagem personagem) {
		console.printTitulo(usuarioLogado.getLogin());
		console.println("Erro no servidor, tente novamente mais tarde!");
	}
}
