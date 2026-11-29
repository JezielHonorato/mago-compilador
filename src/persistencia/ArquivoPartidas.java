package persistencia;

import java.nio.file.Path;
import java.util.List;
import modelo.RegistroPartida;

public class ArquivoPartidas extends Arquivo<RegistroPartida> {

	public ArquivoPartidas(Path pasta) {
		super(pasta.resolve("partidas.txt"), "partida");
	}

	public List<RegistroPartida> listarPorAventureiro(int aventureiroId) {
		return listar().stream()
				.filter(r -> r.getAventureiroId() == aventureiroId)
				.toList();
	}

	@Override
	protected String serializar(RegistroPartida r) {
		return String.join("|",
				String.valueOf(r.getId()),
				String.valueOf(r.getAventureiroId()),
				r.getAventureiroLogin(),
				r.getNomePersonagem(),
				r.getClassePersonagem(),
				String.valueOf(r.getNivel()),
				String.valueOf(r.getAndarAlcancado()),
				String.valueOf(r.getVidaFinal()),
				String.valueOf(r.getVidaMaxima()),
				String.valueOf(r.getAtaque()),
				String.valueOf(r.getDefesa()),
				String.valueOf(r.getQuantidadeItens()),
				String.valueOf(r.getOuro()),
				String.valueOf(r.getPontuacao()),
				r.getResultado(),
				r.getDataHoraInicio(),
				r.getDataHoraFim());
	}

	@Override
	protected RegistroPartida desserializar(String[] c) {
		return new RegistroPartida(
				Integer.parseInt(c[0]),
				Integer.parseInt(c[1]),
				c[2],
				c[3],
				c[4],
				Integer.parseInt(c[5]),
				Integer.parseInt(c[6]),
				Integer.parseInt(c[7]),
				Integer.parseInt(c[8]),
				Integer.parseInt(c[9]),
				Integer.parseInt(c[10]),
				Integer.parseInt(c[11]),
				Integer.parseInt(c[12]),
				Integer.parseInt(c[13]),
				c[14],
				c[15],
				c[16]);
	}
}