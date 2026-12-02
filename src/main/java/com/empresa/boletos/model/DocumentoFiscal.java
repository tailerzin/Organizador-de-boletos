package com.empresa.boletos.model;

import java.nio.file.Path;

/** Dados operacionais de um PDF durante o processamento. */
public class DocumentoFiscal {
    private Path arquivoOriginal;
    private boolean textoViaOcr;
    private DocumentoExtraido extraido;
    private Empresa empresa;
    private String nomeParaArquivo;

    public Path getArquivoOriginal() { return arquivoOriginal; }
    public void setArquivoOriginal(Path arquivoOriginal) { this.arquivoOriginal = arquivoOriginal; }

    public boolean isTextoViaOcr() { return textoViaOcr; }
    public void setTextoViaOcr(boolean textoViaOcr) { this.textoViaOcr = textoViaOcr; }

    public DocumentoExtraido getExtraido() { return extraido; }
    public void setExtraido(DocumentoExtraido extraido) { this.extraido = extraido; }

    public Empresa getEmpresa() { return empresa; }
    public void setEmpresa(Empresa empresa) { this.empresa = empresa; }

    public String getNomeParaArquivo() { return nomeParaArquivo; }
    public void setNomeParaArquivo(String nomeParaArquivo) { this.nomeParaArquivo = nomeParaArquivo; }

    public boolean isIdentificado() { return empresa != null; }
}
