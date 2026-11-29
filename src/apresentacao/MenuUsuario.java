package apresentacao;

import modelo.Monstro;
import persistencia.ArquivoUsuarios;
import usuario.Aventureiro;
import usuario.Mestre;
import usuario.Usuario;

public class MenuUsuario {
	private final Console console;
	private final Usuario usuarioLogado;
	private final ArquivoUsuarios arquivoUsuarios;

	public MenuUsuario(Console console, Usuario usuarioLogado, ArquivoUsuarios arquivoUsuarios) {
		this.console = console;
		this.usuarioLogado = usuarioLogado;
		this.arquivoUsuarios = arquivoUsuarios;
	}

	public void exibir() {
		int opcao;
		do {
			console.printTitulo(usuarioLogado.getLogin());
			console.println("!==============!  Menu de Usuários !==============!");
			console.println("1) Listar");
			console.println("2) Adicionar Novo Mestre");
			console.println("3) Remover");
			console.println("4) Alterar senha");
			console.println("0) Voltar");

			opcao = console.lerRangeInteiro("Opção:", 0, 4);
			switch (opcao) {
				case 1 -> listar();
				case 2 -> adicionar();
				case 3 -> remover();
				case 4 -> alterarSenha();
				case 0 -> console.println("Voltando ao menu do Mestre...");
			}
		} while (opcao != 0);
	}

	private void listar() {
		console.printTitulo(usuarioLogado.getLogin());
		console.println("!==============! Lista de Usuários !==============!");
		console.println("ID | Login | Tipo");
		// Listar dps;
	}

	private void adicionar() {
		console.printTitulo(usuarioLogado.getLogin());
		console.println("!==============! Adicionar Novo Mestre !==============!");
		String login = console.lerLinha("Login:");
		String senha = console.lerLinha("Senha:");

		// Depois implemento;
	}

	private void remover() {
		console.printTitulo(usuarioLogado.getLogin());
		console.println("!===! Remover Usuário !===!");
		int id = console.lerInteiro("ID do Usuário:");

		// Depois implemento;
	}

	private void alterarSenha() {
		console.printTitulo(usuarioLogado.getLogin());
		console.println("!==============! Alterar Senha !==============!");
		int id = console.lerInteiro("ID do Usuário:");

		// Depois implemento;
	}
}
