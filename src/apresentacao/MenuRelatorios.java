package apresentacao;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import modelo.RegistroPartida;
import persistencia.ArquivoPartidas;
import persistencia.ArquivoUsuarios;
import usuario.Aventureiro;
import usuario.Perfil;
import usuario.Usuario;

public class MenuRelatorios {
	private final Console console;
	private final Usuario usuarioLogado;
	private final ArquivoUsuarios arquivoUsuarios;
	private final ArquivoPartidas arquivoPartidas;

	public MenuRelatorios(Console console, Usuario usuarioLogado,
			ArquivoUsuarios arquivoUsuarios, ArquivoPartidas arquivoPartidas) {
		this.console = console;
		this.usuarioLogado = usuarioLogado;
		this.arquivoUsuarios = arquivoUsuarios;
		this.arquivoPartidas = arquivoPartidas;
	}

	public void exibir() {
		if (usuarioLogado == null || usuarioLogado.getPerfil() != Perfil.MESTRE) {
			console.println("Acesso negado: esta operação exige o perfil Mestre.");
			return;
		}

		while (true) {
			console.printTitulo(usuarioLogado.getLogin());
			console.printSecao("Relatórios de Contas e Personagens");

			List<Aventureiro> contas = arquivoUsuarios.listar().stream()
					.filter(u -> u instanceof Aventureiro)
					.map(u -> (Aventureiro) u)
					.toList();

			if (contas.isEmpty()) {
				console.println("Nenhuma conta de aventureiro cadastrada.");
				return;
			}

			console.println("Selecione uma conta para ver o relatório detalhado:");
			for (int i = 0; i < contas.size(); i++) {
				Aventureiro conta = contas.get(i);
				List<RegistroPartida> partidasConta = arquivoPartidas.listarPorAventureiro(conta.getId());
				Map<String, List<RegistroPartida>> porPersonagem = agruparPorPersonagem(partidasConta);

				console.println((i + 1) + ") Conta: " + conta.getLogin()
						+ " (ID: " + conta.getId() + ")"
						+ " | Personagens: " + porPersonagem.size()
						+ " | Aventuras: " + partidasConta.size());
			}
			console.println("0) Voltar");

			int opcao = console.lerRangeInteiro("Escolha a conta:", 0, contas.size());
			if (opcao == 0) {
				return;
			}

			exibirRelatorioConta(contas.get(opcao - 1));
		}
	}

	private void exibirRelatorioConta(Aventureiro conta) {
		while (true) {
			console.printTitulo(usuarioLogado.getLogin());
			console.printSecao("Relatório da Conta: " + conta.getLogin());

			List<RegistroPartida> partidasConta = arquivoPartidas.listarPorAventureiro(conta.getId());
			Map<String, List<RegistroPartida>> porPersonagem = agruparPorPersonagem(partidasConta);

			console.println("Total de personagens criados: " + porPersonagem.size());
			console.println("Total de aventuras realizadas: " + partidasConta.size());
			console.println("Pontuação máxima da conta: " + conta.getPontuacaMaxima());

			if (porPersonagem.isEmpty()) {
				console.println("\nEsta conta ainda não possui aventuras registradas.");
				console.lerRangeInteiro("Digite 0 para voltar:", 0, 0);
				return;
			}

            var listaPersonagens = new ArrayList<>(porPersonagem.entrySet());            console.println("\nPersonagens da conta:");
			for (int i = 0; i < listaPersonagens.size(); i++) {
				List<RegistroPartida> aventuras = listaPersonagens.get(i).getValue();
				RegistroPartida primeiro = aventuras.get(0);
				int maiorAndar = aventuras.stream().mapToInt(RegistroPartida::getAndarAlcancado).max().orElse(0);
				int maiorNivel = aventuras.stream().mapToInt(RegistroPartida::getNivel).max().orElse(1);

				console.println((i + 1) + ") " + primeiro.getNomePersonagem()
						+ " (" + primeiro.getClassePersonagem() + ")"
						+ " | Aventuras: " + aventuras.size()
						+ " | Maior Nível: " + maiorNivel
						+ " | Maior Andar: " + maiorAndar);
			}
			console.println("0) Voltar para lista de contas");

			int escolha = console.lerRangeInteiro("Escolha o personagem para relatório completo:", 0, listaPersonagens.size());
			if (escolha == 0) {
				return;
			}

			exibirRelatorioPersonagem(conta, listaPersonagens.get(escolha - 1).getValue());
		}
	}

	private void exibirRelatorioPersonagem(Aventureiro conta, List<RegistroPartida> aventuras) {
		RegistroPartida ref = aventuras.get(0);
		console.printTitulo(usuarioLogado.getLogin());
		console.printSecao("Relatório Completo - " + ref.getNomePersonagem() + " (" + ref.getClassePersonagem() + ")");

		int melhorPontuacao = aventuras.stream().mapToInt(RegistroPartida::getPontuacao).max().orElse(0);
		int maiorAndar = aventuras.stream().mapToInt(RegistroPartida::getAndarAlcancado).max().orElse(0);
		int maiorSaude = aventuras.stream().mapToInt(RegistroPartida::getVidaMaxima).max().orElse(0);
		int maiorAtaque = aventuras.stream().mapToInt(RegistroPartida::getAtaque).max().orElse(0);
		int totalItens = aventuras.stream().mapToInt(RegistroPartida::getQuantidadeItens).sum();

		console.println("Conta: " + conta.getLogin() + " (ID: " + conta.getId() + ")");
		console.println("Total de aventuras: " + aventuras.size());
		console.println("Melhor pontuação: " + melhorPontuacao + " | Maior andar: " + maiorAndar);
		console.println("Maior saúde: " + maiorSaude + " | Maior ataque: " + maiorAtaque + " | Total de itens: " + totalItens);
		console.println("\n--- Histórico detalhado de aventuras ---");

		for (int i = 0; i < aventuras.size(); i++) {
			RegistroPartida r = aventuras.get(i);
			console.println((i + 1) + ") [" + r.getDataHoraInicio() + " - " + r.getDataHoraFim() + "]"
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

		console.lerRangeInteiro("\nDigite 0 para voltar:", 0, 0);
	}

	private Map<String, List<RegistroPartida>> agruparPorPersonagem(List<RegistroPartida> partidas) {
		Map<String, List<RegistroPartida>> mapa = new LinkedHashMap<>();
		for (RegistroPartida r : partidas) {
			String chave = r.getNomePersonagem().toLowerCase() + "|" + r.getClassePersonagem().toLowerCase();
			mapa.computeIfAbsent(chave, k -> new ArrayList<>()).add(r);
		}
		return mapa;
	}
}