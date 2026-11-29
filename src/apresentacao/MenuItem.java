package apresentacao;

import item.Arma;
import item.Armadura;
import item.Item;
import item.Pocao;
import item.Raridade;
import item.TipoArma;
import java.nio.file.Path;
import persistencia.ArquivoItem;
import usuario.Usuario;
import usuario.Perfil;
import excecao.GuildaException;

public class MenuItem {
	private final Console console;
	private final Usuario usuarioLogado;

	public MenuItem(Console console, Usuario usuarioLogado) {
		this.console = console;
		this.usuarioLogado = usuarioLogado;
	}

	private ArquivoItem carregar() {
		ArquivoItem arquivo = new ArquivoItem(Path.of("data"));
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
			console.println("!==============!  Menu de Itens !==============!");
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
		console.println("!==============! Lista de Itens !==============!");
		var itens = carregar().listar();
		if (itens.isEmpty()) {
			console.println("Nenhum item cadastrado.");
		}
		for (Item i : itens) {
			console.println(i.getId() + " | " + i.descricao());
		}
	}

	private void adicionar() {
		console.printTitulo(usuarioLogado.getLogin());
		console.println("!==============! Adicionar Item !==============!");
		console.println("1) Arma");
		console.println("2) Armadura");
		console.println("3) Poção");
		console.println("0) Cancelar");
		int tipo = console.lerRangeInteiro("Tipo:", 0, 3);
		if (tipo == 0) {
			return;
		}

		String nome = console.lerLinha("Nome:").replace("|", " ").trim();
		int valor = console.lerInteiro("Valor em Ouro:");
		Raridade raridade = lerRaridade();

		try {
			Item item = switch (tipo) {
				case 1 -> new Arma(nome, valor, raridade, lerTipoArma(),
						console.lerInteiro("Dano:"), console.lerInteiro("Nível Requerido:"));
				case 2 -> new Armadura(nome, valor, raridade,
						console.lerInteiro("Defesa:"), console.lerInteiro("Nível Requerido:"));
				default -> new Pocao(nome, valor, raridade, console.lerInteiro("Pontos de Cura:"));
			};

			carregar().adicionar(item);
			console.println("Item " + item.getNome() + " adicionado com sucesso! (ID: " + item.getId() + ")");
			console.println("Obs.: valor e poder são ajustados aos limites da raridade.");
		} catch (GuildaException | IllegalArgumentException e) {
			console.println("Não foi possível adicionar o item: " + e.getMessage());
		}
	}

	private void remover() {
		console.printTitulo(usuarioLogado.getLogin());
		console.println("!===! Remover Item !===!");
		int id = console.lerInteiro("ID do Item:");

		try {
			carregar().remover(id);
			console.println("Item com ID " + id + " removido com sucesso!");
		} catch (IllegalArgumentException e) {
			console.println("Não foi possível remover o item: " + e.getMessage());
		}
	}

	private void atualizar() {
		/* */
	}

	private Raridade lerRaridade() {
		Raridade[] raridades = Raridade.values();
		for (Raridade raridade : raridades) {
			console.println((raridade.ordinal() + 1) + ") " + raridade.getNome() + " (poder máx. "
					+ raridade.getPoderMaximo() + ", valor mín. " + raridade.getValorMinimo() + ")");
		}
		return raridades[console.lerRangeInteiro("Raridade:", 1, raridades.length) - 1];
	}

	private TipoArma lerTipoArma() {
		TipoArma[] tipoArmas = TipoArma.values();
		for (TipoArma tipo : tipoArmas) {
			console.println((tipo.ordinal() + 1) + ") " + tipo);
		}
		return tipoArmas[console.lerRangeInteiro("Tipo de arma:", 1, tipoArmas.length) - 1];
	}
}
