package br.cesupa.armazem.persistencia;

import br.cesupa.armazem.excecao.PersistenciaException;
import br.cesupa.armazem.modelo.DadosSistema;
import br.cesupa.armazem.modelo.Persistivel;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/** Grava os dados em um arquivo por serialização de objetos. */
public class PersistenciaArquivo implements Persistivel {

    private static final Path ARQUIVO_PADRAO = Path.of("dados", "armazem.dat");

    private final Path arquivo;

    public PersistenciaArquivo() {
        this(ARQUIVO_PADRAO);
    }

    public PersistenciaArquivo(Path arquivo) {
        this.arquivo = arquivo.toAbsolutePath();
    }

    /** Grava em um arquivo temporário antes de substituir o original, que não se perde em caso de falha. */
    @Override
    public void salvar(DadosSistema dados) {
        Path temporario = arquivo.resolveSibling(arquivo.getFileName() + ".tmp");
        try {
            Files.createDirectories(arquivo.getParent());
            try (ObjectOutputStream saida = new ObjectOutputStream(Files.newOutputStream(temporario))) {
                saida.writeObject(dados);
            }
            Files.move(temporario, arquivo, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new PersistenciaException("Não foi possível salvar os dados em " + arquivo, e);
        }
    }

    @Override
    public DadosSistema carregar() {
        if (Files.notExists(arquivo)) {
            return new DadosSistema();
        }
        try (ObjectInputStream entrada = new ObjectInputStream(Files.newInputStream(arquivo))) {
            return (DadosSistema) entrada.readObject();
        } catch (IOException | ClassNotFoundException | ClassCastException e) {
            throw new PersistenciaException("Não foi possível ler os dados de " + arquivo, e);
        }
    }
}
