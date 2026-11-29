package apresentacao;

import java.nio.file.Path;
import modelo.Monstro;
import persistencia.ArquivoMonstro;
import usuario.Usuario;
import usuario.Perfil;
import excecao.GuildaException;

public class MenuMonstro {
	private final Console console;
	private final Usuario usuarioLogado;

	public MenuMonstro(Console console, Usuario usuarioLogado) {
		this.console = console;
		this.usuarioLogado = usuarioLogado;
	}

	private ArquivoMonstro carregar() {
		ArquivoMonstro arquivo = new ArquivoMonstro(Path.of("data"));
		arquivo.carregarArquivo();
		return arquivo;
	}

	public void exibir() {
		if (usuarioLogado == null || usuarioLogado.getPerfil() != Perfil.MESTRE) {
			console.println("Acesso negado: esta operação exige o perfil Mestre.");
			return;
		}
		int opcao;
		do {
			console.printTitulo(usuarioLogado.getLogin());
			console.println("!==============!  Menu de Monstros !==============!");
			console.println("1) Listar");
			console.println("2) Adicionar");
			console.println("3) Remover");
			console.println("4) Atualizar");
			console.println("0) Voltar");

			opcao = console.lerRangeInteiro("Opção:", 0, 4);

			switch (opcao) {
				case 1 -> listar();
				case 2 -> adicionar();
				case 3 -> remover();
				case 4 -> atualizar();
				case 0 -> console.println("Voltando ao menu do Mestre...");
			}
		} while (opcao != 0);
	}

	private void listar() {
		console.printTitulo(usuarioLogado.getLogin());
		console.println("!==============! Lista de Monstros !==============!");
		console.println("ID | Nome | Ataque | Defesa | Vida Máxima | Vida Atual | Chefe");
		for (Monstro monstro : carregar().listar()) {
			console.println(monstro.getId() + " | " + monstro.getNome() + " | " + monstro.getAtaque() + " | "
					+ monstro.getDefesa() + " | " + monstro.getVidaMaxima() + " | " + monstro.getVida()
					+ " | " + (monstro.isChefe() ? "Sim" : "Não"));
		}
	}

	private void adicionar() {
		console.printTitulo(usuarioLogado.getLogin());
		console.println("!==============! Adicionar Monstro !==============!");

		String nome = console.lerLinha("Nome:");
		int ataque = console.lerInteiro("Ataque:");
		int defesa = console.lerInteiro("Defesa:");
		int vidaMaxima = console.lerInteiro("Vida Máxima:");
		int ehChefeOpcao = console.lerRangeInteiro("É chefe? (1 - Sim / 0 - Não):", 0, 1);
		boolean chefe = ehChefeOpcao == 1;

		try {
			Monstro monstro = new Monstro(nome, vidaMaxima, vidaMaxima, ataque, defesa, chefe);
			carregar().adicionar(monstro);
			console.println("Monstro " + monstro.getNome() + " adicionado com sucesso! (ID: " + monstro.getId() + ")");
		} catch (GuildaException | IllegalArgumentException e) {
			console.println("Não foi possível adicionar o monstro: " + e.getMessage());
		}
	}

	private void remover() {
		console.printTitulo(usuarioLogado.getLogin());
		console.println("!===! Remover Monstro !===!");
		int id = console.lerInteiro("ID do Monstro:");

		try {
			carregar().remover(id);
			console.println("Monstro com ID " + id + " removido com sucesso!");
		} catch (IllegalArgumentException e) {
			console.println("Não foi possível remover o monstro: " + e.getMessage());
		}
	}

	private void atualizar() {
		console.printTitulo(usuarioLogado.getLogin());
		console.println("!==============! Atualizar Monstro !==============!");
		int id = console.lerInteiro("ID do Monstro:");

		ArquivoMonstro arquivo = carregar();
		Monstro monstro = arquivo.buscar(id);

		if (monstro == null) {
			console.println("Monstro com ID " + id + " não encontrado.");
			return;
		}

		try {
			console.println("O Nome se mantém igual");
			monstro.setAtaque(console.lerInteiro("Novo Ataque (atual: " + monstro.getAtaque() + "):"));
			monstro.setDefesa(console.lerInteiro("Nova Defesa (atual: " + monstro.getDefesa() + "):"));
			monstro.setVidaMaxima(console.lerInteiro("Nova Vida Máxima (atual: " + monstro.getVidaMaxima() + "):"));
			monstro.setVida(console.lerInteiro("Nova Vida Atual (atual: " + monstro.getVida() + "):"));

			int ehChefeOpcao = console.lerRangeInteiro(
					"É chefe? (atual: " + (monstro.isChefe() ? "Sim" : "Não") + " | 1 - Sim / 0 - Não):", 0, 1);
			monstro.setChefe(ehChefeOpcao == 1);
			arquivo.atualizar(monstro);
			console.println("Monstro '" + monstro.getNome() + "' atualizado com sucesso!");
		} catch (GuildaException | IllegalArgumentException e) {
			console.println("Não foi possível atualizar o monstro: " + e.getMessage());
		}
	}
}
