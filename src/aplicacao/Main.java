package aplicacao;

import java.nio.file.Path;

import apresentacao.Console;
import apresentacao.Menu;
import excecao.GuildaException;
import persistencia.ArquivoItem;
import persistencia.ArquivoMonstro;
import persistencia.ArquivoPartidas;
import persistencia.ArquivoUsuarios;
import usuario.Mestre;
import usuario.Usuario;

public class Main {
	public static void main(String[] args) {
		Console console = new Console();
		ArquivoUsuarios arquivoUsuarios = new ArquivoUsuarios(Path.of("data"));
		arquivoUsuarios.carregarArquivo();
		ArquivoPartidas arquivoPartidas = new ArquivoPartidas(Path.of("data"));
		arquivoPartidas.carregarArquivo();
		new ArquivoItem(Path.of("data")).carregarArquivo();
		new ArquivoMonstro(Path.of("data")).carregarArquivo();
		for (Usuario usuario : arquivoUsuarios.listar()) {
			if (usuario.migrarCredencialLegada()) {
				arquivoUsuarios.atualizar(usuario);
			}
		}
		if (arquivoUsuarios.listar().stream().noneMatch(usuario -> usuario instanceof Mestre)) {
			console.printSecao("Configuração do primeiro Mestre");
			while (true) {
				try {
					Mestre mestre = new Mestre(console.lerLinha("Login do Mestre:"),
							console.lerSenha("Senha do Mestre (mínimo 8 caracteres):"));
					arquivoUsuarios.adicionar(mestre);
					console.println("Conta de Mestre criada com sucesso.");
					break;
				} catch (GuildaException | IllegalArgumentException e) {
					console.println("Não foi possível criar o Mestre: " + e.getMessage());
				}
			}
		}
		Menu menu = new Menu(console, arquivoUsuarios, arquivoPartidas);
		menu.exibirMenu();
	}
}
