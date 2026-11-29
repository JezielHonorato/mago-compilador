package modelo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import item.Arma;
import item.Item;
import personagem.Personagem;

public class Loja {
	public enum ResultadoCompra {
		COMPRADO,
		OURO_INSUFICIENTE,
		INVENTARIO_CHEIO
	}

	private static final int QUANTIDADE_OFERTAS = 3;
	private final Personagem personagem;
	private final List<Item> ofertas;

	public Loja(List<Item> catalogo, Personagem personagem, int andar) {
		if (catalogo == null || personagem == null) {
			throw new IllegalArgumentException("O catálogo e o personagem são obrigatórios.");
		}
		if (andar < 1) {
			throw new IllegalArgumentException("O andar deve ser maior que zero.");
		}
		this.personagem = personagem;
		List<Item> itensCompativeis = new ArrayList<>();
		int precoMaximo = 25 + (andar - 1) * 40;
		for (Item item : catalogo) {
			if (item.getValor() <= precoMaximo && itemCompativelComClasse(item, personagem)) {
				itensCompativeis.add(item);
			}
		}
		Collections.shuffle(itensCompativeis);
		int quantidade = Math.min(QUANTIDADE_OFERTAS, itensCompativeis.size());
		this.ofertas = new ArrayList<>(itensCompativeis.subList(0, quantidade));
	}

	public List<Item> getOfertas() {
		return Collections.unmodifiableList(ofertas);
	}

	public ResultadoCompra comprar(Item item) {
		if (!ofertas.contains(item)) {
			throw new IllegalArgumentException("O item não está disponível nesta loja.");
		}
		if (personagem.getInventario().getItens().size() >= personagem.getInventario().getCapacidade()) {
			return ResultadoCompra.INVENTARIO_CHEIO;
		}
		if (personagem.getOuro() < item.getValor()) {
			return ResultadoCompra.OURO_INSUFICIENTE;
		}

		if (!personagem.gastarOuro(item.getValor())) {
			return ResultadoCompra.OURO_INSUFICIENTE;
		}
		personagem.getInventario().adicionarItem(item);
		ofertas.remove(item);
		return ResultadoCompra.COMPRADO;
	}

	private boolean itemCompativelComClasse(Item item, Personagem personagem) {
		if (!(item instanceof Arma arma)) {
			return true;
		}

		return personagem.aceitaArma(arma.getTipoArma());
	}
}
