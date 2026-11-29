package apresentacao;

import java.nio.charset.StandardCharsets;
import java.util.Scanner;

public class Console {
	private final Scanner scan = new Scanner(System.in, StandardCharsets.UTF_8);

	public void println(String texto) {
		System.out.println(texto);
	}

	public void printTitulo() {
		this.println("");
		this.println("!====! RPG - Mago Compilador !====!");
	}

	public void printTitulo(String usuario) {
		System.out.println("");
		this.println("!====! RPG - Mago Compilador (" + usuario + ") !====!");
	}

	public void printSecao(String titulo) {
		this.println("");
		this.println("======================");
		this.println("=== " + titulo + " ===");
		this.println("======================");
	}

	public String lerLinha(String label) {
		System.out.print(label + " ");
		String entrada = scan.nextLine();
		while (entrada.trim().isEmpty()) {
			entrada = scan.nextLine();
		}
		return entrada;
	}

	public String lerSenha(String label) {
		java.io.Console terminal = System.console();
		if (terminal == null) {
			return lerLinha(label);
		}
		char[] senha = terminal.readPassword("%s ", label);
		return senha == null ? "" : new String(senha);
	}

	public int lerInteiro(String label) {
		while (true) {
			System.out.print(label + " ");
			String linha = scan.nextLine().trim();
			try {
				return Integer.parseInt(linha);
			} catch (NumberFormatException e) {
				this.println("Digite um número inteiro válido!");
			}
		}
	}

	private void sleep(int time) {
		try {
			Thread.sleep(time);
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
		}
	}

	public int lerRangeInteiro(String label, int min, int max) {
		while (true) {
			int n = this.lerInteiro(label);
			if (n >= min && n <= max) {
				return n;
			}
			this.println("\nEscolha uma opção válida!");
			this.sleep(1000);
			this.println("");
		}
	}
}
