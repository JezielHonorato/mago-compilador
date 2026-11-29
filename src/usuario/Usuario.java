package usuario;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import excecao.ArgumentoInvalidoException;
import modelo.Entidade;

public abstract class Usuario extends Entidade {
	private static final String PREFIXO_HASH = "PBKDF2$";
	private static final int ITERACOES = 120_000;
	private static final int TAMANHO_HASH = 256;
	private static final SecureRandom RANDOM = new SecureRandom();

	private final String login;
	private String credencial;

	public Usuario(String login, String senha) {
		this.login = validarLogin(login);
		validarSenhaNova(senha);
		this.credencial = gerarHash(senha);
	}

	public Usuario(int id, String login, String credencialPersistida) {
		setId(id);
		this.login = validarLogin(login);
		if (credencialPersistida == null || credencialPersistida.isEmpty()) {
			throw new ArgumentoInvalidoException("A credencial persistida não pode ser vazia.");
		}
		if (credencialPersistida.startsWith(PREFIXO_HASH)) {
			validarFormatoHash(credencialPersistida, login);
		}
		this.credencial = credencialPersistida;
	}

	public boolean logar(String loginInformado, String senhaInformada) {
		if (loginInformado == null || senhaInformada == null
				|| !this.login.equalsIgnoreCase(loginInformado.trim())) {
			return false;
		}
		if (credencial.startsWith(PREFIXO_HASH)) {
			return verificarHash(senhaInformada);
		}
		boolean credencialLegadaCorreta = MessageDigest.isEqual(
				credencial.getBytes(java.nio.charset.StandardCharsets.UTF_8),
				senhaInformada.getBytes(java.nio.charset.StandardCharsets.UTF_8));
		if (credencialLegadaCorreta) {
			credencial = gerarHash(senhaInformada);
		}
		return credencialLegadaCorreta;
	}

	public boolean migrarCredencialLegada() {
		if (credencial.startsWith(PREFIXO_HASH)) {
			return false;
		}
		credencial = gerarHash(credencial);
		return true;
	}

	public String getCredencialPersistida() {
		return credencial;
	}

	private boolean verificarHash(String senha) {
		try {
			String[] partes = credencial.split("\\$", -1);
			if (partes.length != 4 || !partes[0].equals("PBKDF2")) {
				throw new IllegalStateException("Formato de credencial persistida inválido para " + login + ".");
			}
			int iteracoes = Integer.parseInt(partes[1]);
			byte[] salt = Base64.getDecoder().decode(partes[2]);
			byte[] hashEsperado = Base64.getDecoder().decode(partes[3]);
			byte[] hashRecebido = derivarHash(senha, salt, iteracoes);
			return MessageDigest.isEqual(hashEsperado, hashRecebido);
		} catch (IllegalArgumentException ex) {
			throw new IllegalStateException("Formato de credencial persistida inválido para " + login + ".", ex);
		}
	}

	private static void validarFormatoHash(String credencial, String login) {
		try {
			String[] partes = credencial.split("\\$", -1);
			if (partes.length != 4 || !partes[0].equals("PBKDF2")) {
				throw new IllegalArgumentException("Formato inválido.");
			}
			int iteracoes = Integer.parseInt(partes[1]);
			byte[] salt = Base64.getDecoder().decode(partes[2]);
			byte[] hash = Base64.getDecoder().decode(partes[3]);
			if (iteracoes < 10_000 || iteracoes > 1_000_000 || salt.length < 16 || hash.length != TAMANHO_HASH / 8) {
				throw new IllegalArgumentException("Parâmetros inválidos.");
			}
		} catch (IllegalArgumentException ex) {
			throw new IllegalStateException("Formato de credencial persistida inválido para " + login + ".", ex);
		}
	}

	private static String gerarHash(String senha) {
		byte[] salt = new byte[16];
		RANDOM.nextBytes(salt);
		byte[] hash = derivarHash(senha, salt, ITERACOES);
		return PREFIXO_HASH + ITERACOES + "$" + Base64.getEncoder().encodeToString(salt)
				+ "$" + Base64.getEncoder().encodeToString(hash);
	}

	private static byte[] derivarHash(String senha, byte[] salt, int iteracoes) {
		if (iteracoes < 10_000 || iteracoes > 1_000_000 || salt.length < 16) {
			throw new IllegalArgumentException("Parâmetros de hash persistidos inválidos.");
		}
		PBEKeySpec spec = new PBEKeySpec(senha.toCharArray(), salt, iteracoes, TAMANHO_HASH);
		try {
			return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
		} catch (GeneralSecurityException ex) {
			throw new IllegalStateException("Não foi possível verificar a credencial.", ex);
		} finally {
			spec.clearPassword();
		}
	}

	private static String validarLogin(String login) {
		if (login == null || login.isBlank() || login.trim().length() > 50 || login.contains("|")) {
			throw new ArgumentoInvalidoException("O login deve ter entre 1 e 50 caracteres e não pode conter '|'.");
		}
		return login.trim();
	}

	private static void validarSenhaNova(String senha) {
		if (senha == null || senha.length() < 8) {
			throw new ArgumentoInvalidoException("A senha deve conter pelo menos 8 caracteres.");
		}
	}

	public String getLogin() {
		return login;
	}

	public abstract Perfil getPerfil();
}
