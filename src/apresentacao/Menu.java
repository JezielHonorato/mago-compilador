package apresentacao;

import persistencia.ArquivoUsuarios;
import usuario.Aventureiro;
import usuario.Usuario;
import excecao.GuildaException;

/** Menu principal: login, cadastro e menus por tipo de usuário. */
public class Menu {
	private final Console console;
	private final ArquivoUsuarios arquivoUsuarios;
	private Usuario usuarioLogado = null;

	public Menu(ArquivoUsuarios arquivoUsuarios) {
		this(new Console(), arquivoUsuarios);
	}

	public Menu(Console console, ArquivoUsuarios arquivoUsuarios) {
		this.console = console;
		this.arquivoUsuarios = arquivoUsuarios;
	}

	public void exibirMenu() {
		int opcao;
		do {
			console.printTitulo();
			console.println("1) Entrar");
			console.println("2) Criar nova conta de Aventureiro");
			console.println("0) Sair");

			opcao = console.lerRangeInteiro("Opção:", 0, 2);

			switch (opcao) {
				case 1 -> this.exibirMenuLogin();
				case 2 -> this.exibirMenuCriarContaAventureiro();
				case 0 -> console.println("Até a próxima!");
			}
		} while (opcao != 0);
	}

	private void exibirMenuLogin() {
		console.printTitulo();
		console.println("!===! Digite suas credenciais !===!");

		String login = console.lerLinha("Login:");
		String senha = console.lerSenha("Senha:");

		Usuario usuarioAtual = arquivoUsuarios.buscarPorLogin(login).orElse(null);

		if (usuarioAtual == null) {
			console.println("Login não encontrado.");
			return;
		}

		if (!usuarioAtual.logar(login, senha)) {
			console.println("Senha incorreta.");
			return;
		}

		this.usuarioLogado = usuarioAtual;
		console.println("Bem-vindo, " + usuarioAtual.getLogin() + "!");

		if (usuarioAtual instanceof Aventureiro) {
			this.exibirMenuAventureiro();
		} else {
			this.exibirMenuMestre();
		}
	}

	private void exibirMenuCriarContaAventureiro() {
		console.printTitulo();
		console.println("!===! Digite as credenciais do novo Aventureiro !===!");

		String login = console.lerLinha("Login:");
		String senha = console.lerSenha("Senha:");

		try {
			Aventureiro aventureiro = Aventureiro.registrarAventureiro(arquivoUsuarios, login, senha);
			console.println(
					"Usuário " + aventureiro.getLogin() + " criado com sucesso! (ID: " + aventureiro.getId() + ")");
		} catch (GuildaException | IllegalArgumentException e) {
			console.println("Não foi possível cadastrar: " + e.getMessage());
		}
	}

	private void exibirMenuAventureiro() {
		int opcao;
		do {
			console.printTitulo(usuarioLogado.getLogin());
			console.println("1) Nova Partida");
			console.println("2) Ranking");
			console.println("3) Histórico");
			console.println("0) Sair da conta");

			opcao = console.lerRangeInteiro("Opção:", 0, 3);

			switch (opcao) {
				case 1 -> new MenuPartida(console, usuarioLogado).exibir();
				case 2, 3 -> console.println("Erro no servidor, tente novamente mais tarde!");
				case 0 -> {
					this.usuarioLogado = null;
					console.println("Voltando ao menu principal...");
				}
			}
		} while (opcao != 0);
	}

	private void exibirMenuMestre() {
		int opcao;
		do {
			console.printTitulo(usuarioLogado.getLogin());
			console.println("1) Usuários");
			console.println("2) Itens");
			console.println("3) Monstros");
			console.println("4) Relatórios");
			console.println("0) Sair da conta");

			opcao = console.lerRangeInteiro("Opção:", 0, 4);

			switch (opcao) {
				case 1 -> new MenuUsuario(console, usuarioLogado, arquivoUsuarios).exibir();
				case 2 -> new MenuItem(console, usuarioLogado).exibir();
				case 3 -> new MenuMonstro(console, usuarioLogado).exibir();
				case 4 -> console.println("Erro no servidor, tente novamente mais tarde!");
				case 0 -> {
					this.usuarioLogado = null;
					console.println("Voltando ao menu principal...");
				}
			}
		} while (opcao != 0);
	}
}
