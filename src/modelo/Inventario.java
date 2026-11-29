package modelo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import excecao.ArgumentoInvalidoException;
import excecao.ItemNaoEncontradoException;
import item.Item;

public class Inventario {
    private static final int CAPACIDADE = 8;
    private final List<Item> itens = new ArrayList<>();

    public int getCapacidade() {
        return CAPACIDADE;
    }

    public String adicionarItem(Item item) {
        if(item == null) {
            throw new ArgumentoInvalidoException("Item Inválido.");
        }

        if (itens.size() >= CAPACIDADE) {
            return "Inventário cheio! Não foi possível adicionar " + item.getNome() + ".";
        }

        itens.add(item);
        return item.getNome() + " [" + item.getRaridade() + "] foi adicionado ao Inventário.";
    }

    public String removerItem(Item item) {
        if (itens.isEmpty()) {
            return "O Inventário está vazio.";
        }

        if(item == null || !itens.contains(item)) {
            throw new ItemNaoEncontradoException("Item não encontrado no inventário.");
        }

        String nomeItem = item.getNome();
        itens.remove(item);
        return nomeItem + " foi removido do Inventário.";
    }

    public boolean contem(Item item) {
        return itens.contains(item);
    }

    public List<Item> getItens() {
        return Collections.unmodifiableList(itens);
    }
}
