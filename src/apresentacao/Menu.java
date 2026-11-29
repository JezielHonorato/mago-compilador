package apresentacao;

import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import excecao.GuildaException;
import modelo.RegistroPartida;
import persistencia.ArquivoPartidas;
import persistencia.ArquivoUsuarios;
import usuario.Aventureiro;
import usuario.Usuario;

/** Menu principal: login, cadastro e menus por tipo de usuário. */
public class Menu {
	private final Console console;
	private final ArquivoUsuarios arquivoUsuarios;
	private final ArquivoPartidas arquivoPartidas;
	private Usuario usuarioLogado = null;

	public Menu(ArquivoUsuarios arquivoUsuarios) {
		this(new Console(), arquivoUsuarios, new ArquivoPartidas(Path.of("data")));
	}

	public Menu(Console console, ArquivoUsuarios arquivoUsuarios) {
		this(console, arquivoUsuarios, new ArquivoPartidas(Path.of("data")));
	}

	public Menu(Console console, ArquivoUsuarios arquivoUsuarios, ArquivoPartidas arquivoPartidas) {
		this.console = console;
		this.arquivoUsuarios = arquivoUsuarios;
		this.arquivoPartidas = arquivoPartidas;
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

		if (usuarioAtual == null || !usuarioAtual.logar(login, senha)) {
			console.println("Login ou senha inválidos.");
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
				case 1 -> new MenuPartida(console, usuarioLogado, arquivoUsuarios, arquivoPartidas).exibir();
				case 2 -> exibirRankingAventureiros();
				case 3 -> exibirHistoricoAventureiro();
				case 0 -> {
					this.usuarioLogado = null;
					console.println("Voltando ao menu principal...");
				}
			}
		} while (opcao != 0);
	}

	private void exibirRankingAventureiros() {
		console.printTitulo(usuarioLogado.getLogin());
		console.printSecao("Ranking de Aventureiros");

		List<Aventureiro> aventureiros = arquivoUsuarios.listar().stream()
				.filter(u -> u instanceof Aventureiro)
				.map(u -> (Aventureiro) u)
				.toList();

		if (aventureiros.isEmpty()) {
			console.println("Nenhum aventureiro cadastrado ainda.");
			return;
		}

		record LinhaRanking(Aventureiro aventureiro, int jornadas, int pontuacaoMaxima,
				int melhorAndar, int maiorSaude, int maiorAtaque, int totalItens) {}

		List<LinhaRanking> ranking = aventureiros.stream()
				.map(a -> {
					List<RegistroPartida> partidas = arquivoPartidas.listarPorAventureiro(a.getId());
					int jornadas = Math.max(a.getPartidasJogadas(), partidas.size());
					int pontMax = Math.max(a.getPontuacaMaxima(),
							partidas.stream().mapToInt(RegistroPartida::getPontuacao).max().orElse(0));
					int melhorAndar = partidas.stream().mapToInt(RegistroPartida::getAndarAlcancado).max().orElse(0);
					int maiorSaude = partidas.stream().mapToInt(RegistroPartida::getVidaMaxima).max().orElse(0);
					int maiorAtaque = partidas.stream().mapToInt(RegistroPartida::getAtaque).max().orElse(0);
					int totalItens = partidas.stream().mapToInt(RegistroPartida::getQuantidadeItens).sum();
					return new LinhaRanking(a, jornadas, pontMax, melhorAndar, maiorSaude, maiorAtaque, totalItens);
				})
				.sorted(Comparator.comparingInt(LinhaRanking::pontuacaoMaxima).reversed()
						.thenComparingInt(LinhaRanking::jornadas).reversed()
						.thenComparingInt(LinhaRanking::melhorAndar).reversed())
				.toList();

		console.println("Pos | Aventureiro | Jornadas | Pont. Máx | Melhor Andar | Maior Saúde | Maior Ataque | Total Itens");
		for (int i = 0; i < ranking.size(); i++) {
			LinhaRanking r = ranking.get(i);
			String marcador = r.aventureiro().getId() == usuarioLogado.getId() ? " (Você)" : "";
			console.println("#" + (i + 1)
					+ " | " + r.aventureiro().getLogin() + marcador
					+ " | " + r.jornadas()
					+ " | " + r.pontuacaoMaxima()
					+ " | " + r.melhorAndar()
					+ " | " + r.maiorSaude()
					+ " | " + r.maiorAtaque()
					+ " | " + r.totalItens());
		}
	}

	private void exibirHistoricoAventureiro() {
		console.printTitulo(usuarioLogado.getLogin());
		console.printSecao("Histórico de Jornadas");

		List<RegistroPartida> historico = arquivoPartidas.listarPorAventureiro(usuarioLogado.getId());
		if (historico.isEmpty()) {
			console.println("Você ainda não possui jornadas registradas.");
			return;
		}

		for (int i = historico.size() - 1; i >= 0; i--) {
			RegistroPartida r = historico.get(i);
			console.println("[" + r.getDataHoraInicio() + " - " + r.getDataHoraFim() + "] "
					+ r.getNomePersonagem() + " (" + r.getClassePersonagem() + ")"
					+ " | Nível: " + r.getNivel()
					+ " | Andar: " + r.getAndarAlcancado()
					+ " | Saúde: " + r.getVidaFinal() + "/" + r.getVidaMaxima()
					+ " | Ataque: " + r.getAtaque()
					+ " | Defesa: " + r.getDefesa()
					+ " | Itens: " + r.getQuantidadeItens()
					+ " | Ouro: " + r.getOuro()
					+ " | Pontos: " + r.getPontuacao()
					+ " | Resultado: " + r.getResultado());
		}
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
				case 4 -> new MenuRelatorios(console, usuarioLogado, arquivoUsuarios, arquivoPartidas).exibir();
				case 0 -> {
					this.usuarioLogado = null;
					console.println("Voltando ao menu principal...");
				}
			}
		} while (opcao != 0);
	}
}