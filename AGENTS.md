# Regras do Projeto — Aplicação Desktop Java 11

## Política de Execução de Comandos (CRÍTICO)
- **NÃO execute builds, testes ou comandos Maven** (`mvn compile`, `mvn test`, `mvn package`, `mvn clean`, etc.) automaticamente.
- **NÃO execute comandos no terminal** que modifiquem arquivos do sistema, variáveis de ambiente ou dependências sem pedir minha autorização explícita antes.
- Após editar ou criar arquivos Java, **pare e aguarde** minha confirmação para compilar e testar manualmente (ou me pergunte antes de rodar qualquer comando).

## Stack e Ambiente
- **Linguagem:** Java 11 (estrito — não utilizar recursos de Java 14+, como `record`, `switch` expressions ou `var` em assinaturas públicas).
- **Interface Gráfica:** Java Swing.
- **Build e Dependências:** Maven (`pom.xml`).
- **Sistema Operacional Alvo:** Windows.

## Padrão de Codificação (Encoding) e Arquivos
- **Encoding obrigatório:** Todos os arquivos criados ou modificados no repositório (`.java`, `.xml`, `.md`, `.properties`, scripts) devem ser salvos estritamente em **UTF-8 (sem BOM)** com quebras de linha **LF** ou **CRLF** consistentes.

## Estrutura obrigatória de pacotes Java

Preserve `src/main/java/changeenvironment` como diretório do pacote base `changeenvironment`. A entrada gráfica `MyApp` fica na raiz desse pacote, conforme o `mainClass` do `pom.xml`.

| Pacote | Responsabilidade | Classes atuais |
| --- | --- | --- |
| `changeenvironment.ui.swing` | Telas, componentes Swing e eventos da interface gráfica | `Home`, `Form` |
| `changeenvironment.ui.cli` | Entrada por terminal, menus e apresentação de mensagens | `MainClasses`, `Tela` |
| `changeenvironment.service` | Regras e operações da aplicação | `TomcatCleaner` |
| `changeenvironment.model` | Tipos de dados e enums da aplicação | `TipoBancoDados` |
| `changeenvironment.infrastructure.config` | Leitura e escrita de arquivos de configuração | `ReadConf` |
| `changeenvironment.infrastructure.filesystem` | Operações genéricas com arquivos e diretórios | `Diretorio`, `FileManager` |
| `changeenvironment.infrastructure.system` | Integrações com o sistema operacional e variáveis de ambiente | `EnvironmentVariables`, `RecycleBin` |

- Ao criar uma classe, escolha um dos subpacotes acima pela responsabilidade principal da classe. Reserve a raiz do pacote para a entrada gráfica.
- Ao criar ou mover uma classe, mantenha a declaração `package` alinhada ao caminho relativo a `src/main/java` e atualize os imports das classes que a utilizam.
- Mantenha as regras e operações da aplicação em `service` e o acesso a arquivos, configurações e recursos do sistema nos subpacotes de `infrastructure` correspondentes.

## Convenções de Arquitetura e Código
1. **Separação de Camadas:**
   - Classes de tela (`Swing` / `JFrame` / `JPanel`) devem conter apenas lógica de apresentação e eventos de UI.
   - Regras de negócio, leitura/escrita de arquivos (`.conf`, `.properties`, etc.) e integrações ficam nas camadas de serviço/repositório.
2. **Concorrência na UI (EDT):**
   - Toda atualização de componente Swing deve ocorrer na *Event Dispatch Thread* (`SwingUtilities.invokeLater`).
   - Operações de I/O em disco ou rede devem rodar em `SwingWorker` ou `CompletableFuture`, nunca travando a EDT.
3. **Manipulação de Arquivos e Caminhos:**
   - Utilizar `java.nio.file.Path` e `Files` em vez de `java.io.File`.
   - Especificar explicitamente o charset (`StandardCharsets.UTF_8` ou `ISO-8859-1`, conforme exigido pelo arquivo `.conf`).
4. **Tratamento de Erros:**
   - Nunca engolir exceções com blocos `catch (Exception e) {}` vazios.

## O que NÃO fazer
- Não rodar `mvn` ou scripts `.bat`/`.cmd` sem autorização prévia.
- Não adicionar dependências ao `pom.xml` sem aprovação.
- Não refatorar classes fora do escopo da tarefa solicitada.
