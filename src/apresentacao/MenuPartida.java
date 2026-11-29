package apresentacao;

import java.nio.file.Path;
import java.util.List;
import java.util.Random;
import excecao.GuildaException;
import item.Item;
import modelo.Partida;
import modelo.RegistroPartida;
import modelo.Sala;
import modelo.Monstro;
import modelo.TipoSala;
import personagem.Personagem;
import personagem.TipoPersonagem;
import persistencia.ArquivoItem;
import persistencia.ArquivoMonstro;
import persistencia.ArquivoPartidas;
import persistencia.ArquivoUsuarios;
import usuario.Aventureiro;
import usuario.Usuario;

public class MenuPartida {
	private final Console console;
	private final Usuario usuarioLogado;
	private final ArquivoUsuarios arquivoUsuarios;
	private final ArquivoPartidas arquivoPartidas;
	Personagem personagem;

	public MenuPartida(Console console, Usuario usuarioLogado,
			ArquivoUsuarios arquivoUsuarios, ArquivoPartidas arquivoPartidas) {
		this.console = console;
		this.usuarioLogado = usuarioLogado;
		this.arquivoUsuarios = arquivoUsuarios;
		this.arquivoPartidas = arquivoPartidas;
	}

	public void exibir() {
		if (!(usuarioLogado instanceof Aventureiro)) {
			console.println("Somente aventureiros podem iniciar partidas.");
			return;
		}
		console.printTitulo(usuarioLogado.getLogin());
		console.printSecao("Nova Partida - Escolha do Personagem");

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

		try {
			personagem = Personagem.criar(tipoPersonagem, nome);
		} catch (GuildaException e) {
			console.println("Não foi possível criar o personagem: " + e.getMessage());
			return;
		}
		iniciarPartida(personagem);
	}

	private void iniciarPartida(Personagem personagem) {
		console.printTitulo(usuarioLogado.getLogin());
		if (!(usuarioLogado instanceof Aventureiro aventureiro)) {
			console.println("Somente aventureiros podem iniciar partidas.");
			return;
		}
		Partida partida = new Partida(aventureiro, personagem);
		personagem.adicionarOuro(25);
		console.println("Você começa a aventura com 25 ouro.");
		partida.prepararAndar();
		this.exibirMenuPartida(partida);
	}

	private void finalizarPartida(Partida partida, String resultado) {
		partida.encerrar();
		RegistroPartida registro = RegistroPartida.criarDePartida(partida, resultado);
		arquivoPartidas.adicionar(registro);

		if (usuarioLogado instanceof Aventureiro aventureiro) {
			aventureiro.atualizarEstatisticas(registro.getPontuacao());
			arquivoUsuarios.atualizar(aventureiro);
		}
		console.println("Jornada registrada! Pontuação obtida: " + registro.getPontuacao());
	}

	private void exibirMenuPartida(Partida partida) {
		while (personagem.estaVivo()) {
			if (partida.getEstado() == Partida.Estado.AGUARDANDO_CHEFE) {
				console.printSecao("Chefe do andar " + partida.getAndar());
				console.println("1) Enfrentar o chefe");
				console.println("0) Sair da partida");
				int escolha = console.lerRangeInteiro("Opção:", 0, 1);
				if (escolha == 0) {
					finalizarPartida(partida, "Encerrada");
					console.println("Saindo da partida...");
					return;
				}
				combaterChefe(partida);
				continue;
			}
			console.printTitulo(usuarioLogado.getLogin());
			console.printSecao("Partida - Andar " + partida.getAndar());
			exibirProgressoPersonagem();
			console.println("Salas escolhidas: " + partida.getSalasEscolhidas() + "/3");
			console.println("1) Explorar Nova Sala");
			console.println("2) Inventário");
			console.println("3) Ver Status do Personagem");
			console.println("0) Sair da Partida");

			int opcao = console.lerRangeInteiro("Escolha uma opção:", 0, 3);
			switch (opcao) {
				case 1 -> exibirSalasDisponiveis(partida);
				case 2 -> exibirMenuInventario();
				case 3 -> exibirStatusPersonagem();
				case 0 -> {
					finalizarPartida(partida, "Encerrada");
					console.println("Saindo da partida...");
					return;
				}
			}
		}
		finalizarPartida(partida, "Derrotado");
		console.println("Sua jornada terminou. O personagem morreu.");
	}

	private void exibirStatusPersonagem() {
		console.printSecao("Status do Personagem");
		console.println("Nome: " + personagem.getNome());
		exibirProgressoPersonagem();
		console.println("Vida: " + personagem.getVida() + "/" + personagem.getVidaMaxima());
		console.println("Ataque: " + personagem.getAtaque());
		console.println("Defesa: " + personagem.getDefesa());
	}

	private void exibirProgressoPersonagem() {
		console.println("Nível: " + personagem.getNivel() + " | Experiência: "
				+ personagem.getExperiencia() + "/" + personagem.getExperienciaNecessariaProximoNivel());
		console.println(personagem.statusPoder());
	}

	private void exibirInventario() {
		console.printSecao("Itens no Inventário");
		if (personagem.getInventario().getItens().isEmpty()) {
			console.println("O inventário está vazio.");
			return;
		}
		for (int i = 0; i < personagem.getInventario().getItens().size(); i++) {
			console.println((i + 1) + ") " + personagem.getInventario().getItens().get(i).descricao());
		}
	}

	private void usarItem() {
		List<Item> itens = personagem.getInventario().getItens();
		if (itens.isEmpty()) {
			console.println("O inventário está vazio.");
			return;
		}
		exibirInventario();
		int escolha = console.lerRangeInteiro("Escolha o número do item (0 para voltar):", 0, itens.size());
		if (escolha == 0) {
			return;
		}
		try {
			console.println(personagem.usarItem(itens.get(escolha - 1)));
		} catch (GuildaException e) {
			console.println(e.getMessage());
		}
	}

	private void exibirMenuInventario() {
		int opcao;
		do {
			console.printSecao("Inventário");
			console.println("1) Listar Itens");
			console.println("2) Usar Item");
			console.println("0) Voltar");
			opcao = console.lerRangeInteiro("Escolha uma opção:", 0, 2);
			switch (opcao) {
				case 1 -> exibirInventario();
				case 2 -> usarItem();
			}
		} while (opcao != 0);
	}

	private void exibirSalasDisponiveis(Partida partida) {
		console.printSecao("Escolha uma Sala");
		List<Sala> salas = partida.getSalasDisponiveis();
		if (salas.isEmpty()) {
			console.println("Não há salas disponíveis neste andar.");
			return;
		}
		for (int i = 0; i < salas.size(); i++) {
			console.println((i + 1) + ") " + salas.get(i).getTipo().getDescricao());
		}
		console.println("0) Voltar");

		int opcao = console.lerRangeInteiro("Escolha uma opção:", 0, salas.size());
		if (opcao == 0) {
			return;
		}
		Sala sala = salas.get(opcao - 1);
		partida.setSalaAtual(sala);
		entrarSala(partida, sala);
	}

	private void entrarSala(Partida partida, Sala sala) {
		TipoSala tipo = sala.revelarTipo();

		console.printSecao(tipo.getDescricao());
		console.println("Você entrou em: " + tipo.getDescricao() + ".");
		boolean concluiu = true;
		switch (tipo) {
			case COMBATE -> concluiu = combater(partida, criarMonstro(partida, false));
			case LOJA -> new MenuLoja(console, personagem, partida.getAndar()).exibir();
			case DESCANSO -> {
				int cura = personagem.curar(personagem.getVidaMaxima() * 40 / 100);
				console.println("Você recupera " + cura + " pontos de vida.");
			}
			case TESOURO -> encontrarTesouro();
			case CHEFE -> {
				throw new IllegalStateException("O chefe só pode ser enfrentado após três salas.");
			}
			case MISTERIOSA -> {
			}
			case VAZIA -> console.println("A sala está vazia. Você segue em frente.");
		}

		if (concluiu) {
			partida.concluirSala();
			if (partida.getEstado() == Partida.Estado.AGUARDANDO_CHEFE) {
				console.println("As três salas foram concluídas. Preparando a luta contra o chefe...");
				combaterChefe(partida);
			}
		} else {
			partida.cancelarSala();
		}
	}

	private void combaterChefe(Partida partida) {
		if (combater(partida, criarMonstro(partida, true))) {
			partida.registrarVitoriaChefe();
			partida.avancarAndar();
			partida.prepararAndar();
			console.println("Você derrotou o chefe e avançou para o andar " + partida.getAndar() + "!");
		}
	}

	private Monstro criarMonstro(Partida partida, boolean chefe) {
		ArquivoMonstro arquivo = new ArquivoMonstro(Path.of("data"));
		List<Monstro> monstros = arquivo.listar();
		if (monstros.isEmpty()) {
			return new Monstro("Monstro Selvagem", 30, 30, 5, 2, chefe);
		}

		Random random = new Random();
		int andar = partida.getAndar();
		Monstro modelo;
		if (chefe) {
			modelo = monstros.stream().filter(Monstro::isChefe).findFirst().orElse(monstros.get(monstros.size() - 1));
			int vidaMaxima = Math.max(30, modelo.getVidaMaxima() / 12 + andar * 5 + personagem.getNivel() * 3);
			return new Monstro(modelo.getNome() + " (Chefe)", vidaMaxima, vidaMaxima,
					Math.max(2, modelo.getAtaque() / 12 + andar + personagem.getNivel() / 4),
					Math.min(3, modelo.getDefesa() / 30 + (andar - 1) / 3), true);
		}

		int limite = Math.min(monstros.size(), 3 + andar);
		modelo = monstros.get(random.nextInt(limite));
		int bonusVida = (andar - 1) * 8;
		int vidaMaxima = modelo.getVidaMaxima() + bonusVida;
		return new Monstro(modelo.getNome(), vidaMaxima, vidaMaxima,
				modelo.getAtaque() + (andar - 1),
				modelo.getDefesa() + (andar - 1) / 2, false);
	}

	private void encontrarTesouro() {
		int ouro = 20 + new Random().nextInt(31);
		personagem.adicionarOuro(ouro);
		console.println("Você encontrou " + ouro + " ouro no tesouro!");

		ArquivoItem arquivo = new ArquivoItem(Path.of("data"));
		List<Item> itens = arquivo.listar();
		if (!itens.isEmpty() && new Random().nextInt(100) < 50) {
			Item item = itens.get(new Random().nextInt(itens.size()));
			console.println(personagem.acharItem(item));
		}
	}

	private boolean combater(Partida partida, Monstro monstro) {
		console.println("Combate iniciado contra " + monstro.getNome() + "!");
		personagem.aoIniciarTurno();

		while (personagem.estaVivo() && monstro.estaVivo()) {
			console.printSecao("Combate");
			console.println(personagem.getNome() + ": " + personagem.getVida() + "/" + personagem.getVidaMaxima()
					+ " HP | " + monstro.getNome() + ": " + monstro.getVida() + "/" + monstro.getVidaMaxima() + " HP");
			exibirProgressoPersonagem();
			console.println("1) Ataque comum");
			console.println("2) " + personagem.nomeHabilidadeEspecial());
			console.println("3) Usar item");
			console.println("0) Fugir");
			int opcao = console.lerRangeInteiro("Ação:", 0, 3);
			if (opcao == 0) {
				console.println("Você fugiu do combate.");
				return false;
			}

			try {
				if (opcao == 1) {
					int dano = personagem.atacar(monstro);
					console.println("Você causou " + dano + " de dano.");
				} else if (opcao == 2) {
					int dano = personagem.usarHabilidadeEspecial(monstro);
					console.println("Você usou " + personagem.nomeHabilidadeEspecial()
							+ " e causou " + dano + " de dano.");
				} else {
					usarItem();
				}
			} catch (GuildaException e) {
				console.println(e.getMessage());
			}

			if (monstro.estaVivo()) {
				int dano = personagem.receberAtaque(monstro.calcularAtaque());
				console.println(monstro.getNome() + " causou " + dano + " de dano.");
			}
			personagem.aoIniciarTurno();
		}

		if (personagem.estaVivo()) {
			int ouro = monstro.isChefe() ? 50 + partida.getAndar() * 25 : 18 + partida.getAndar() * 6;
			personagem.adicionarOuro(ouro);
			int experienciaGanha = monstro.isChefe() ? 50 : 20;
			int nivelAnterior = personagem.getNivel();
			personagem.ganharExperiencia(experienciaGanha);
			console.println("Você venceu! Recompensa: " + ouro + " ouro.");
			console.println("Experiência recebida: " + experienciaGanha + ".");
			if (personagem.getNivel() > nivelAnterior) {
				console.println("Você subiu para o nível " + personagem.getNivel() + "!");
			}
			return true;
		}
		console.println("Você foi derrotado.");
		return false;
	}
}