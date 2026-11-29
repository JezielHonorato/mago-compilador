package apresentacao;

import java.nio.file.Path;

import item.Item;
import modelo.Loja;
import modelo.Loja.ResultadoCompra;
import personagem.Personagem;
import persistencia.ArquivoItem;

public class MenuLoja {
	private final Console console;
	private final Personagem personagem;
	private final Loja loja;

	public MenuLoja(Console console, Personagem personagem, int andar) {
		this.console = console;
		this.personagem = personagem;
		this.loja = new Loja(new ArquivoItem(Path.of("data")).listar(), personagem, andar);
	}

	public void exibir() {
		while (true) {
			console.printSecao("Loja");
			console.println("Nível: " + personagem.getNivel() + " | Experiência: "
					+ personagem.getExperiencia() + "/" + personagem.getExperienciaNecessariaProximoNivel());
			console.println(personagem.statusPoder());
			console.println("Ouro disponível: " + personagem.getOuro());

			if (loja.getOfertas().isEmpty()) {
				console.println("Não há mais itens disponíveis para esta classe.");
				return;
			}

			for (int i = 0; i < loja.getOfertas().size(); i++) {
				Item item = loja.getOfertas().get(i);
				console.println((i + 1) + ") " + item.descricao() + " | Preço: " + item.getValor() + " ouro");
			}
			console.println("0) Sair da loja");

			int escolha = console.lerRangeInteiro("Escolha um item:", 0, loja.getOfertas().size());
			if (escolha == 0) {
				console.println("Você saiu da loja.");
				return;
			}

			Item item = loja.getOfertas().get(escolha - 1);
			ResultadoCompra resultado = loja.comprar(item);
			switch (resultado) {
				case COMPRADO -> {
					console.println("Compra realizada: " + item.getNome() + " por " + item.getValor() + " ouro.");
					console.println("Ouro restante: " + personagem.getOuro());
				}
				case OURO_INSUFICIENTE ->
					console.println("Ouro insuficiente. O item custa " + item.getValor() + " ouro.");
				case INVENTARIO_CHEIO ->
					console.println("Inventário cheio. Libere espaço antes de comprar.");
			}
		}
	}
}
