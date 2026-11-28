package aplicacao;

import java.nio.file.Path;

import persistencia.ArquivoUsuarios;
import apresentacao.Menu;

public class Main {
	public static void main(String[] args) {
		ArquivoUsuarios arquivoUsuarios = new ArquivoUsuarios(Path.of("data"));
		arquivoUsuarios.carregarArquivo();
		Menu menu = new Menu(arquivoUsuarios);
		menu.exibirMenu();
	}
}
