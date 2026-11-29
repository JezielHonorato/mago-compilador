package persistencia;

import java.nio.file.Path;
import java.util.Arrays;

import item.Arma;
import item.Armadura;
import item.Item;
import item.Pocao;
import item.Raridade;
import item.TipoArma;

public class ArquivoItem extends Arquivo<Item> {
	public ArquivoItem(Path pasta) {
		super(pasta.resolve("item.txt"), "item");
	}

	@Override
	protected String serializar(Item item) {
		String base = item.getId() + "|" + item.getNome() + "|" + item.getValor() + "|" + item.getRaridade();
		if (item instanceof Arma arma)
			return "ARMA|" + base + "|" + arma.getTipoArma().name() + "|" + arma.getDano() + "|"
					+ arma.getNivelRequerido();
		if (item instanceof Armadura armadura)
			return "ARMADURA|" + base + "|" + armadura.getDefesa() + "|" + armadura.getNivelRequerido();
		return "POCAO|" + base + "|" + ((Pocao) item).getCura();
	}

	@Override
	protected Item desserializar(String[] c) {
		String nome = c[2];
		int valor = Integer.parseInt(c[3]);
		Raridade raridade = Arrays.stream(Raridade.values())
				.filter(r -> r.name().equalsIgnoreCase(c[4]) || r.getNome().equalsIgnoreCase(c[4]))
				.findFirst()
				.orElseThrow(() -> new IllegalArgumentException("raridade desconhecida: " + c[4]));

		Item item = switch (c[0]) {
			case "ARMA" ->
				new Arma(nome, valor, raridade, TipoArma.valueOf(c[5]), Integer.parseInt(c[6]),
						c.length > 7 ? Integer.parseInt(c[7]) : 1);
			case "ARMADURA" -> new Armadura(nome, valor, raridade, Integer.parseInt(c[5]), Integer.parseInt(c[6]));
			case "POCAO" -> new Pocao(nome, valor, raridade, Integer.parseInt(c[5]));
			default -> throw new IllegalArgumentException("tipo de item desconhecido: " + c[0]);
		};
		item.setId(Integer.parseInt(c[1]));
		return item;
	}
}
