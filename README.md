# Boletos Organizer

**Versão 1.2.0**

Aplicativo Java para separar e renomear boletos e guias fiscais em PDF. O programa extrai informações do documento, procura a empresa na planilha e organiza o arquivo em uma pasta com o nome dela. O processamento acontece localmente no computador.

> **Atenção:** processar um PDF move o arquivo da pasta de entrada para a pasta de saída. Coloque na entrada somente os documentos que deseja organizar e mantenha uma cópia de segurança dos arquivos importantes.

## Como o programa classifica os documentos

A classificação é feita pelo conteúdo do PDF, usando assinaturas específicas do documento:

- **PGFN:** assinatura `PGFN-SISPAR`; o número SISPAR identifica o acordo.
- **Simplificado:** documento `DARF` com código da receita `1124`.
- **Simples Nacional, RELP e MEI:** cabeçalho do DAS e identificação do tipo de parcelamento no campo DAS.
- **Estadual:** identificação de arrecadação estadual junto ao campo `TIPO 14`.

O reconhecedor de MEI está implementado, mas ainda não foi validado com uma amostra real. Modelos municipais, INMETRO e outros formatos não estão cobertos por essas regras e podem precisar de conferência manual.

Quando o documento contém CNPJ, o programa procura as empresas correspondentes na planilha. Se o texto não trouxer CNPJ, tenta localizar o nome da empresa. Quando há várias linhas candidatas, usa o número do acordo extraído e o tipo reconhecido para ajudar a selecionar a linha correta da planilha.

## Parcelas, períodos e avisos

O programa só informa uma parcela quando consegue extraí-la de um campo reconhecido do documento. **Ele não estima nem inventa números de parcela.** Quando não encontra uma parcela com segurança, usa o período de apuração no nome do arquivo; se o período também não estiver disponível, usa o vencimento. O log registra `ATENÇÃO` quando algum dado importante não pôde ser lido com segurança.

Em alguns DARFs Simplificados, uma quebra de linha no texto extraído pode impedir a leitura segura da parcela ou do acordo. Nesses casos, o programa mantém esses dados sem valor, usa o período ou vencimento disponível no nome e registra um aviso para revisão.

O vencimento é acrescentado ao nome quando necessário para resolver uma colisão. Se ainda houver outro arquivo com o mesmo nome, o programa acrescenta um sufixo como `(1)`, sem substituir o arquivo existente.

## Para onde vão os arquivos

- PDFs associados a uma empresa: `saida/Nome da Empresa/`.
- PDFs sem empresa associada: `saida/_NAO_IDENTIFICADO/` para conferência.
- PDFs que gerarem erro durante o processamento: permanecem na pasta de entrada.

Ao final, a janela mostra quantos arquivos foram identificados, quantos precisam de revisão, quantos tiveram avisos e quantos deram erro. Confira o log e os destinos antes de encaminhar os documentos.

## Primeira configuração

Na janela do programa, confira os campos:

- **Pasta de entrada:** local dos PDFs que serão processados. Use **Abrir entrada** para abrir essa pasta no Explorador de Arquivos.
- **Pasta de saída:** destino dos PDFs organizados. Use **Abrir saída** para abrir a pasta.
- **Planilha de empresas (.xlsx):** arquivo Excel com os nomes, CNPJs, tributos e números de parcelamento. Use **Procurar** para selecionar o arquivo.
- **Pasta de dados do OCR (tessdata):** necessária somente para PDFs escaneados ou sem texto selecionável.
- **Aba da planilha (opcional):** informe o nome exato da aba para usá-la. Se ficar vazia ou o nome informado não existir, o programa usa a última aba.

Na primeira execução, os caminhos sugeridos ficam em uma pasta `BoletosOrganizer` dentro da pasta do usuário. As configurações ficam salvas em `%USERPROFILE%\.boletos-organizer\boletos-organizer.properties`.

Se a planilha indicada não existir, o programa cria um modelo. Substitua a linha de exemplo pelos dados reais antes de processar documentos.

## Como preparar a planilha

Use um arquivo `.xlsx` com estas colunas, nesta ordem, na primeira linha da aba:

| Nome | CNPJ | Tributo | Nº do Parcelamento |
| --- | --- | --- | --- |
| Empresa Exemplo LTDA | 00.000.000/0001-00 | Simples Nacional | *(opcional)* |

Cada linha representa uma combinação de empresa e tributo ou parcelamento. Se uma empresa tiver mais de um, cadastre uma linha para cada combinação. O número do parcelamento é opcional, mas pode ajudar no desempate quando também aparece no documento.

Digite o CNPJ como texto para preservar zeros à esquerda. Não altere a ordem das colunas. Os dados devem começar na primeira linha da aba, com os cabeçalhos acima.

## Rotina de uso

1. Coloque na pasta de entrada cópias dos PDFs que deseja organizar.
2. Abra o Boletos Organizer e confira as pastas, a planilha e a aba selecionadas.
3. Clique em **Processar PDFs** e acompanhe as mensagens no log.
4. Confira o resumo exibido ao final.
5. Revise `saida/_NAO_IDENTIFICADO/` e todos os avisos antes de encaminhar os arquivos.

## Leitura de PDFs escaneados

O programa tenta primeiro ler o texto já presente no PDF. Se o arquivo for uma digitalização ou imagem, pode recorrer ao Tesseract OCR. Configure o Tesseract e indique no campo **Pasta de dados do OCR (tessdata)** uma pasta que contenha o arquivo de idioma português `por.traineddata`.

No Windows, o OCR também precisa das bibliotecas nativas do Tesseract. Uma opção é instalar a [versão UB-Mannheim do Tesseract](https://github.com/UB-Mannheim/tesseract/wiki) e deixar as bibliotecas disponíveis no `PATH` do sistema. PDFs digitais, com texto selecionável, não precisam do OCR.

## Executar e empacotar

Para compilar e executar os testes, é necessário ter JDK 17 ou mais recente e Maven. No terminal, na pasta do projeto, execute:

```bash
mvn clean package
```

Para iniciar diretamente pelo JAR:

```bash
java -jar target/boletos-organizer.jar
```

### Gerar o aplicativo para Windows

No Windows, o `jpackage` do JDK pode criar uma imagem do aplicativo com runtime próprio. Feche o aplicativo antes de executar `mvn clean package`, pois a limpeza remove os arquivos anteriores de `target`.

No PowerShell, a partir da pasta do projeto:

```powershell
New-Item -ItemType Directory -Force target\app-input
Copy-Item target\boletos-organizer.jar target\app-input\boletos-organizer.jar -Force
jpackage --type app-image --name "Boletos Organizer" --input target\app-input --main-jar boletos-organizer.jar --main-class com.empresa.boletos.Main --icon src\main\resources\icons\boletos-organizer.ico --dest target\release-1.2.0-win
```

O resultado fica em `target\release-1.2.0-win\Boletos Organizer\`. Para distribuir o aplicativo, compacte e envie a pasta inteira, não somente o arquivo `.exe`. A imagem é gerada para Windows; outros sistemas precisam de um pacote próprio.

## Privacidade

Boletos e planilhas podem conter dados pessoais, fiscais e financeiros. Não inclua documentos reais, planilhas de clientes, configurações locais ou arquivos do Tesseract no repositório. O `.gitignore` exclui PDFs, planilhas Excel, configurações locais, arquivos de build e a pasta `referencia`. Antes de publicar, confira os arquivos preparados com `git status --short`.
