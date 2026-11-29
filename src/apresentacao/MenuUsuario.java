package apresentacao;

import modelo.Monstro;
import persistencia.ArquivoUsuarios;
import usuario.Aventureiro;
import usuario.Mestre;
import usuario.Usuario;
import usuario.Perfil;
import excecao.GuildaException;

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
		if (usuarioLogado == null || usuarioLogado.getPerfil() != Perfil.MESTRE) {
			console.println("Acesso negado: esta operação exige o perfil Mestre.");
			return;
		}
		int opcao;
		do {
			console.printTitulo(usuarioLogado.getLogin());
			console.println("!==============!  Menu de Usuários !==============!");
			console.println("1) Listar");
			console.println("2) Adicionar Novo Mestre");
			console.println("3) Remover");
			console.println("0) Voltar");

			opcao = console.lerRangeInteiro("Opção:", 0, 3);
			switch (opcao) {
				case 1 -> listar();
				case 2 -> adicionar();
				case 3 -> remover();
				case 0 -> console.println("Voltando ao menu do Mestre...");
			}
		} while (opcao != 0);
	}

	private void listar() {
		console.printTitulo(usuarioLogado.getLogin());
		console.println("!==============! Lista de Usuários !==============!");
		console.println("ID | Login | Tipo");

		for (Usuario usuario : arquivoUsuarios.listar()) {
			String tipo = usuario instanceof Aventureiro ? "Aventureiro" : "Mestre";
			console.println(usuario.getId() + " | " + usuario.getLogin() + " | " + tipo);
		}
	}

	private void adicionar() {
		console.printTitulo(this.usuarioLogado.getLogin());
		console.println("!===! Adicionar Usuário !===!");
		String login = console.lerLinha("Login:");
		String senha = console.lerSenha("Senha:");

		try {
			Mestre mestre = new Mestre(login, senha);
			arquivoUsuarios.adicionar(mestre);

			console.println(
					"Mestre " + mestre.getLogin() + " criado com sucesso! (ID: " + mestre.getId() + ")");
		} catch (GuildaException | IllegalArgumentException e) {
			console.println("Não foi possível cadastrar: " + e.getMessage());
		}
	}

	private void remover() {
		console.printTitulo(this.usuarioLogado.getLogin());
		console.println("!===! Remover Usuário !===!");
		int id = console.lerInteiro("ID do Usuário:");

		try {
			arquivoUsuarios.remover(id);
			console.println("Usuário com ID " + id + " removido com sucesso!");
		} catch (IllegalArgumentException e) {
			console.println("Não foi possível remover o usuário: " + e.getMessage());
		}
	}

}
