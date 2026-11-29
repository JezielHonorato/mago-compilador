package persistencia;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import modelo.Entidade;

public abstract class Arquivo<T extends Entidade> {
	private final Path arquivo;
	private final String nomeEntidade;
	private final Map<Integer, T> dados = new LinkedHashMap<>();
	private boolean arquivoCarregado;

	protected Arquivo(Path arquivo, String nomeEntidade) {
		this.arquivo = arquivo;
		this.nomeEntidade = nomeEntidade;
	}

	protected abstract String serializar(T entidade);

	protected abstract T desserializar(String[] campos);

	/** Chave de unicidade (nome/login) ou null se não houver. */
	protected String chaveUnica(T entidade) {
		return null;
	}

	public void carregarArquivo() {
		arquivoCarregado = false;
		dados.clear();
		if (!Files.exists(arquivo)) {
			arquivoCarregado = true;
			return;
		}
		try {
			List<String> linhas = Files.readAllLines(arquivo, StandardCharsets.UTF_8);
			for (int i = 0; i < linhas.size(); i++) {
				String linha = linhas.get(i);
				if (linha.isBlank())
					continue;
				T atributos;
				try {
					atributos = desserializar(linha.split("\\|", -1));
				} catch (IllegalArgumentException | IndexOutOfBoundsException ex) {
					throw new IllegalStateException("Registro inválido em " + arquivo + ", linha " + (i + 1) + ".", ex);
				}
				if (atributos.getId() < 1) {
					throw new IllegalStateException("ID inválido em " + arquivo + ", linha " + (i + 1) + ".");
				}
				if (dados.containsKey(atributos.getId())) {
					throw new IllegalStateException("ID duplicado em " + arquivo + ", linha " + (i + 1) + ".");
				}
				validarUnicidade(atributos, -1);
				dados.put(atributos.getId(), atributos);
			}
			arquivoCarregado = true;
		} catch (IOException ex) {
			throw new IllegalStateException("Não foi possível carregar " + nomeEntidade + " de " + arquivo + ".", ex);
		}
	}

	public T adicionar(T entidade) {
		Objects.requireNonNull(entidade, "A entidade não pode ser nula.");
		carregarSeNecessario();
		validarUnicidade(entidade, -1);
		int maiorId = dados.keySet().stream().mapToInt(Integer::intValue).max().orElse(0);
		if (maiorId == Integer.MAX_VALUE) {
			throw new IllegalStateException("Não há mais identificadores disponíveis para " + nomeEntidade + ".");
		}
		int proximo = maiorId + 1;
		int idAnterior = entidade.getId();
		entidade.setId(proximo);
		dados.put(proximo, entidade);
		try {
			persistir();
		} catch (IllegalStateException ex) {
			dados.remove(proximo);
			entidade.setId(idAnterior);
			throw ex;
		}
		return entidade;
	}

	public void atualizar(T entidade) {
		Objects.requireNonNull(entidade, "A entidade não pode ser nula.");
		carregarSeNecessario();
		if (!dados.containsKey(entidade.getId())) {
			throw new IllegalArgumentException(nomeEntidade + " não encontrado: " + entidade.getId());
		}
		validarUnicidade(entidade, entidade.getId());
		T anterior = dados.put(entidade.getId(), entidade);
		try {
			persistir();
		} catch (IllegalStateException ex) {
			dados.put(entidade.getId(), anterior);
			throw ex;
		}
	}

	public void remover(int id) {
		carregarSeNecessario();
		if (!dados.containsKey(id)) {
			throw new IllegalArgumentException(nomeEntidade + " não encontrado: " + id);
		}
		T removida = dados.remove(id);
		try {
			persistir();
		} catch (IllegalStateException ex) {
			dados.put(id, removida);
			throw ex;
		}
	}

	public T buscar(int id) {
		carregarSeNecessario();
		T elemento = dados.get(id);
		return elemento;
	}

	public List<T> listar() {
		carregarSeNecessario();
		return new ArrayList<>(dados.values());
	}

	private void carregarSeNecessario() {
		if (!arquivoCarregado)
			carregarArquivo();
	}

	private void validarUnicidade(T entidade, int idIgnorado) {
		String chave = chaveUnica(entidade);
		if (chave == null) {
			return;
		}
		boolean duplicada = dados.values().stream()
				.filter(atual -> atual.getId() != idIgnorado)
				.map(this::chaveUnica)
				.anyMatch(chaveExistente -> chaveExistente != null
						&& chaveExistente.trim().equalsIgnoreCase(chave.trim()));
		if (duplicada) {
			throw new IllegalArgumentException("Já existe " + nomeEntidade + " com a chave '" + chave + "'.");
		}
	}

	private void persistir() {
		List<String> linhas = new ArrayList<>();
		for (T e : dados.values())
			linhas.add(serializar(e));
		Path tmp = arquivo.resolveSibling(arquivo.getFileName() + ".tmp");
		try {
			if (arquivo.getParent() != null)
				Files.createDirectories(arquivo.getParent());
			Files.write(tmp, linhas, StandardCharsets.UTF_8);
			try {
				Files.move(tmp, arquivo, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
			} catch (AtomicMoveNotSupportedException e) {
				Files.move(tmp, arquivo, StandardCopyOption.REPLACE_EXISTING);
			}
		} catch (IOException ex) {
			throw new IllegalStateException("Não foi possível salvar " + nomeEntidade + " em " + arquivo + ".", ex);
		}
	}
}
