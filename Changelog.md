# Histórico de mudanças

## 2.4.3 — 2026-12-07

### Alterado
- As notificações da interface gráfica passaram a ser exibidas em caixas de mensagem.
- O painel **Tomcat** foi alinhado com **Banco de dados VS** 
- Botão Limpar tomcat passou a exibir apenas **Limpar**.
- Troca de extensão para tipo.
- A caixa de seleção geral ficou à esquerda do título **Tomcat**. A coluna **Tipo** mostra **J** para `.jar`, **W** para `.war` e **X** para `.war_x`.
- Centralizar limpar e ativar.

### Adicionando
- **Ativar** copia arquivos `.war_x` para `.war`, validando conflitos.

## 2.4.2 — 2026-07-12
### Adicionando
 - Painel de tomcat lista, extensões.

## 2.4.1 — 2026-12-02

### Corrigido
- A janela Swing é criada na EDT. A limpeza do Tomcat e a abertura da pasta de destino rodam em segundo plano, mantendo a interface responsiva. As duas ações exibem o resultado na própria tela.

### Alterado
- A tela principal foi dividida em três painéis para os indicadores do ambiente, a cópia de arquivos `.conf` e a limpeza do Tomcat.
- A leitura dos arquivos `.conf` e a conversão dos códigos de banco foram movidas para um serviço que retorna um objeto imutável com os dados do ambiente.
- As caixas de seleção do Tomcat são geradas a partir de uma lista ordenada de serviços. A opção **Todos** continua sincronizada com as seleções individuais.
- Os nomes internos dos componentes foram padronizados e os controles usados apenas na montagem passaram a ser locais.
- A criação dos botões foi centralizada em `Form`, que recebe o texto e a ação de cada botão e aplica o estilo compartilhado.

## 2.4.0 -2026-12-02
### Adicionando
 - Botão abrir pasta local dos .conf

## 2.3.0 -2026-12-02
### Alterado
 - Novo layout

## 2.2.0 -2026-11-30
### Adicionado
 - Copia de arquivos .conf
 - Atualização de tela pós copia. 
 
## 2.1.1 -2026-11-28
### Alterado
- Reorganização das classes sob o pacote base `changeenvironment` em subpacotes de interface gráfica, terminal, serviço, modelo e infraestrutura.
- A entrada da versão de terminal passou a ser `changeenvironment.ui.cli.MainClasses`.
- O `AGENTS.md` passou a documentar a estrutura de pacotes e onde colocar novas classes.
- padronizar projeto com UTF-8

## 2.1.0 — 2026-11-28
### Adicionado
- Limpeza dos arquivos de deploy do Tomcat pela interface gráfica, com seleção individual ou de todas as aplicações listadas.
- Esvaziamento da Lixeira do Windows no fluxo de limpeza.

## 2.0.0 — 2026-09-04
### Adicionado
- Interface gráfica Swing para visualizar informações do ambiente.

### Alterado
- Atualização do projeto para Java 11.
