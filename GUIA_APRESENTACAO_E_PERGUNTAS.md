# Guia de Entrega, Execução e Arguição — VetPet Manager (Versão Enxuta)
**Tema:** Sistema de Gestão de Clínica Veterinária e Pet Shop (Tutores, Animais/Pets e Serviços: Banho e Tosa, Consulta Veterinária e Vacinação)  
**Disciplina:** Mini-Projeto de Software — PUC Goiás

---

## 1. Checklist de Entrega

1. **Primeira Parte — Documentação (até 23/11/2026 às 10:30 no Teams):**
   - Renomeie o arquivo [MATRICULA-NOME_COMPLETO_DO_ALUNO.docx](file:///d:/VINCENT/MATRICULA-NOME_COMPLETO_DO_ALUNO.docx) com sua **matrícula e nome completo** (ex.: `202410012345-JOAO_SILVA.docx`).
   - Ele contém:
     - **a) Documento de Visão** (Página 1).
     - **b) Documento Técnico** (Páginas 2 a 5): Diagrama de Casos de Uso, Diagrama de Sequência, Diagrama de Classes (16 classes), DER Peter Chen (`USUARIO`, `TUTOR`, `ANIMAL`) e Documentação Básica do DER.

2. **Segunda Parte — Codificação:**
   - Entregue o arquivo [PROJETO_E_BANCO_DADOS.zip](file:///d:/VINCENT/PROJETO_E_BANCO_DADOS.zip), contendo as pastas `PROJETO/` e `BANCO_DADOS/`.

---

## 2. Como Executar no Eclipse e no Banco de Dados

- **Script SQL MySQL (padrão HeidiSQL):** `BANCO_DADOS/script_banco_mysql_heidisql.sql`
- **Banco:** `clinica_veterinaria` | **Usuário MySQL:** `root` | **Senha MySQL:** `""` (vazia)
- **Alternativa PostgreSQL:** `BANCO_DADOS/script_banco_postgres.sql` (`postgres` / `postgres`)
- **Importar no Eclipse:** `File -> Import... -> Existing Projects into Workspace` -> selecione a pasta `PROJETO` -> rode `Principal.java` (`Run As -> Java Application`).
- **Logins de teste:** `admin / 1234` ou `atendente / 1234`.

---

## 3. Fala Rápida e Respostas para a Arguição (50% da Parte III)

### Fala Pronta (3 a 4 minutos)
> *"Professor, meu projeto é o **VetPet Manager**, um Sistema de Gestão de Clínica Veterinária e Pet Shop feito em Java Swing com acesso a banco via JDBC.*
>
> *Ele foi dividido em **5 pacotes em camadas** com 16 classes bem enxutas:*
> - *`principal`: tem a classe `Principal`, com métodos curtos que configuram o visual, inicializam o banco JDBC e abrem o Login.*
> - *`model`: tem os 3 objetos POO `Usuario`, `Tutor` e `Animal` (que guarda espécie, serviço de Banho e Tosa / Consulta / Vacinação, peso e o objeto `Tutor`).*
> - *`dao`: tem `ConexaoJDBC`, `UsuarioDAO`, `TutorDAO` e `AnimalDAO`, onde os objetos POO alimentam os `PreparedStatement` no banco e os `ResultSet` montam os objetos de volta para a tela.*
> - *`util`: tem `ValidadorCampos` (que bloqueia letras em campos numéricos com `KeyAdapter` e valida com `try/catch`) e `IdiomaUtil` (internacionalização Português/Inglês com `Locale` e `ResourceBundle`).*
> - *`view`: tem as 6 janelas Swing.*
>
> *Executando `Principal`, entramos pela `TelaLogin` com `admin / 1234`. No `TelaMenuPrincipal`, temos as 4 opções exigidas: **Cadastro de Tutores (básico)**, **Cadastro de Animais e Serviços (intermediário)**, **Listagem de Dados (ordenada por Código ou Nome)** e **Cadastro de Usuários**.*
>
> *No cadastro de Tutores, temos o seletor de idioma **Português / English** no topo da tela e duas abas: **Cadastro** (CRUD com validação de CPF e bloqueio de CPF duplicado) e **Pesquisa** (pesquisa padrão por nome que carrega a linha selecionada da `JTable` de volta para a aba Cadastro).*
>
> *No cadastro de Animais e Serviços, que é o **cadastro intermediário**, o Pet se relaciona com o Tutor através do `JComboBox<Tutor>` e possui campo numérico de peso que impede letras. Na aba **Pesquisa**, temos a **pesquisa complexa** com uma `JComboBox` de filtros (`Por Código`, `Por Nome do Pet`, `Por Serviço`, `Todos`) e uma única caixa de texto: se escolher `Por Código` e digitar letras, o sistema valida e mostra erro; se clicar em uma linha e carregar, ele volta automaticamente para a aba Cadastro selecionando o Tutor correto no combo."*

### Perguntas Diretas do Professor
1. **"Onde está o JDBC + POO?"**  
   Nos métodos `inserir`, `alterar` e `buscarPorId`/`listarOrdenado` de `TutorDAO` e `AnimalDAO`: as telas enviam um objeto `Tutor` ou `Animal` para o DAO gravar, e o DAO devolve listas de objetos (`List<Animal>`) montadas a partir do `ResultSet` com `INNER JOIN` para preencher a `JTable`.
2. **"Onde está a validação de campos?"**  
   Em `ValidadorCampos`: `bloquearLetrasCampoInteiro` e `bloquearLetrasCampoDecimal` usam `KeyAdapter` (`e.consume()`) para impedir letras; `validarCampoVazio`, `validarCpf`, `validarNumeroInteiro` e `validarNumeroDecimal` exibem `JOptionPane` de erro.
3. **"Onde está a internacionalização (AED)?"**  
   Em `IdiomaUtil` (usando `Locale` e `ResourceBundle` lendo `messages_pt_BR.properties` e `messages_en_US.properties`) e no `JComboBox` de idioma no topo de `TelaCadastroTutor` e `TelaCadastroAnimal`, que chama `atualizarTextosIdioma()`.
4. **"Onde a aba de pesquisa preenche a aba de cadastro?"**  
   No método `carregarSelecionado()` de `TelaCadastroTutor`, `TelaCadastroAnimal` e `TelaCadastroUsuario`, que busca o objeto pelo ID selecionado na `JTable`, preenche os campos e chama `abas.setSelectedIndex(0)`.
