# 🧩 Aureole Components & UI Rules

## 1. UI File Restrictions
- Files ending in `*Screen.kt`, `*Component.kt`, `*Dialog.kt`, `*Sheet.kt`, or `*Popup.kt` **only** contain `@Composable` functions.
- **Prohibited in UI files:** `data class`, `class`, `enum`, `UiState`, `Actions`, `Config`, or `Params`. Place all models in `model/` packages.

## 2. Reusable Component Repository (`/composable`)
- Any generic or shared visual component used by more than one screen (custom buttons, selectors, toggles, reusable dialogs) **must** reside in the central `composable/` root package.
- All public reusable Design System composables must accept `modifier: Modifier = Modifier` immediately after required content parameters and be strictly stateless.

## 3. Previews (`@AureolePreview`)
- **Prohibited:** Native `@Preview` annotation directly.
- **Mandatory:** Always use `@AureolePreview` with strictly private functions (`private fun`).
## 4. Internationalization (i18n) & Strings
- **Prohibited:** Hardcoding any user-facing text strings directly in `.kt` files.
- **Mandatory:** All strings must be extracted to `res/values/strings.xml` and referenced using `stringResource(R.string.<key>)` (or `TextResource.Res` in models).
- **Exceção registrada: previews.** Texto de exemplo dentro de funções `@AureolePreview` (e de screenshot tests) pode ser literal; não precisa de string resource nem de tradução. Vale só para texto que nunca aparece em tela de produção.
- **Mandatory:** Every new string added to `res/values/strings.xml` must have a corresponding translation in `res/values-pt-rBR/strings.xml`.
- **Key Naming Convention:** Strings must follow the format `<feature>_<component>_<description>` (e.g., `customize_add_clock`, `edit_container_orientation`).

## 5. Read-Only Composables (`@ReadOnlyComposable`)
- **Mandatory:** Any `@Composable` function or helper method that only reads composition/resources (such as `stringResource(...)`, theme tokens, or `CompositionLocal` values) without emitting UI layout nodes or modifying state MUST be annotated with `@ReadOnlyComposable` alongside `@Composable`.

## 6. Action sheets e menus
- **Menu é lista vertical.** Os menus usam `AureoleMenuListSheet` (ou `AureoleMenuEntries` dentro de `AureoleMenuSheet`). Sem pager e sem `bottomBarContent`: nada de fileira de botões redondos no rodapé.
- **Altura:** a sheet abraça o conteúdo, até 60% da tela. Não sobra espaço vazio entre a última linha e a borda inferior.
- **Ação destrutiva no fim:** Remover, Remover da pasta e Desinstalar (`isDestructive = true`) ficam depois de um divider, em vermelho. Nunca no topo nem no meio da lista. A ordem vem de `withDestructiveDivider`, que é estável.
- **Remoção usa desfazer de 4 s** (`UndoController` com `AureoleUndoSnackbar`). Todo aviso de desfazer pode ser dispensado na hora deslizando para o lado (qualquer lado, sem X) ou pela ação "Dispensar" do TalkBack: encerra a oferta (`expire`) e mantém a mudança (`clock-round-10` RF-12, D-12). **Desinstalar usa segurar** (`requiresHold = true`), porque o sistema já pede confirmação.
- **Exceção registrada:** o recorde do jogo secreto usa popup central (`Dialog`), não sheet (`specs/jogo-secreto` D-06). Outra exceção a esta seção só vale registrada no `DECISOES.md` da spec.

## 7. Sheets: cabeçalho e abas
- **Cabeçalho:** toda sheet usa `OverlaySheetHeader`. O espaço abaixo do título é o token `sheetHeaderGap` (~12 dp sem ação; 0 com ação, porque o slot de 48 dp já dá folga). O ícone do cabeçalho tem +4 dp em relação ao tamanho antigo. Ajuste se faz no `OverlaySheetHeader` (vale para todas as sheets), nunca numa sheet só.
- **Alinhamento do cabeçalho:** sem ícone de título, título e subtítulo ficam centrados um no outro (`Column` com `CenterHorizontally` e o mesmo `textAlign`); com ícone, os dois no início. Subtítulo em `bodySmall`, cor `onSurfaceMedium`.
- **Alça (drag handle):** toda sheet do `AureoleEditOverlay` mostra a alça no topo (`OverlaySheetGestureZone`): barra ~40×5 dp centrada, cor `onSurfaceLow`, na mesma faixa de 10 dp de antes (a sheet não cresce); o alvo de toque tem 48 dp e desce sobre o topo do cabeçalho. Duplo toque expande/recolhe, segurar abre os ajustes. TalkBack: "Fechar" (ativar fecha a sheet), com "Expandir"/"Recolher" e "Ajustes do Aureole" como ações customizadas.
- **Título em sentence case, nas strings:** só a primeira palavra em maiúscula ("Customize clock", "Widget group"); nomes próprios ficam ("Aureole settings"). Corrige-se na string de `values/` e `values-pt-rBR/`, nunca com `lowercase()` no código.
- **Abas embaixo:** sheets com abas têm a barra de abas fixa **no rodapé**, nunca no topo.
- **Margem da barra de abas:** `hasTabBottomBar = true` no config da sheet dá 0 acima da barra (o fade encosta nela, ou no `AureoleSheetSavedHint` quando ele aparece; `chock-refactor` D-01, D-02) e `xSmall` (8 dp) abaixo, em vez do respiro de uma fileira de botões; o inset de navegação do sistema continua. Vale para toda sheet com a barra no rodapé (relógio, grupo, onboarding Visual).
- **Sem botão: fechar salva.** Sheet de ajuste não tem botão Salvar, Pronto nem Cancelar: fechar (arrastar, tocar fora, Voltar) aplica o que o usuário tocou, e o `AureoleSheetSavedHint` acima das abas avisa que salva ao fechar. Fechar sem mexer não altera nada; sem conteúdo que conte (nenhum favorito, nenhum widget) a sheet fecha sem concluir a etapa do onboarding (`onboarding-redesenho` D-05, D-12).
- **Fading edge:** o conteúdo que rola sob a barra fixa some num fading edge de 16 dp (token `fadingEdge`) que termina na barra ou no aviso, em vez de ser cortado seco (`chock-refactor` D-03).
- **Título destacado no scroll:** em toda sheet do `AureoleEditOverlay`, quando a lista da página da frente tem conteúdo rolado por trás, a faixa do topo (alça, título e tudo o que é fixo entre o título e a lista: switch, divider, rótulo da grade, busca) muda para `surfaceVariant`, de ponta a ponta, com transição curta, e volta no topo (`clock-round-10` RF-10, D-11, D-20). Nessas sheets o fade de cima sai e fica só o de baixo (D-09). A lista informa a sheet sozinha: `fadingEdges(state, …, isActive)` (pager: só a página assentada) ou, numa lista sem fade, `reportsSheetScroll(state)`; nada a repetir por sheet. Fora do overlay (home, gaveta) o fade de cima continua. A alça fica visível dentro da faixa (regra da alça sem mudança).
- **Prévia sem rótulo:** a prévia acima da sheet não tem mais o texto "Preview" (`clock-round-10` D-07).
- **Relógio:** no fim do scroll do editor o último item fica 16 dp (`fadingEdge`) acima da barra de abas (D-08). Uma aba que cabe inteira em repouso faz bounce em vez de expandir (a conta usa a altura medida da aba da frente, nunca o nome); expandida, trocar para uma aba que cabe volta sozinha ao repouso (RF-21, D-21).

## 8. Seletor de cor
- Cor escolhida pelo usuário para um componente abre o **seletor de paletas em modo cor**: `PickPaletteBottomSheet(color = ComponentColorOptions(...))` por cima da sheet do componente, com "Tema" primeiro, a cor salva como "Atual" quando nenhuma paleta a tem, e cada paleta num tile com só a cor do papel (`ComponentColorRole`: texto = acento, cartão = variante). Na sheet do componente, a cor é uma linha (bolinha da cor, nome, chevron) no padrão de "Change font" (`seletores-relogio`, hoje só o relógio).
- **Exceção registrada (relógio, `relogio-home-sheet` D-02):** na sheet "Personalizar relógio" o seletor de cor não abre por cima: é uma página dentro da mesma sheet (`EditClockColorPage`), com título (sem subtítulo nem seta de voltar; o rótulo da seção é "Cor do texto/cartão do relógio") e barra de abas escondida; escolheu, aplica e fica, e o Voltar do sistema leva à aba Cores (`chock-refactor` D-06, D-07; `clock-round-10` D-13). Os tiles do texto saem preenchidos com o fundo da própria paleta e sem contorno, como os do cartão (D-05). O cartão começa em "Nenhuma" (cor nula = sem cartão e sem vidro: nem cor, nem blur, nem tint, na prévia e na home, com o vidro ligado ou não; `clock-round-10-2` RF-01, D-08), primeiro tile do seletor do cartão; não há switch de cartão. O seletor de fonte do relógio segue por cima. O `PickPaletteBottomSheet(color = …)` continua para quem abre por cima de outra sheet.
- **Exceção registrada (grupo de apps e pastas, `grupo-apps-pastas` D-04):** a sheet "Personalizar grupo" segue o relógio: as cores de fundo e dos itens são páginas dentro da mesma sheet (`GroupSheetPage.Color`, peças em `composable/colorpage/`), com título, sem seta e com a barra de abas escondida; escolheu, aplica e fica, e o Voltar do sistema leva à aba Aparência (`clock-round-10` D-03, D-18); o container saiu da lista do `AureoleThemeColorPicker` inline.
- **Escolher não fecha** no seletor de fonte do relógio ("Fonte do relógio") nem nas páginas de cor do relógio e do grupo: tocar aplica, marca e mantém a sheet aberta; arrastar, tocar fora ou Voltar fecha (`clock-round-10` RF-03). O seletor de cor solto (pasta, botão rápido, fundo) continua fechando ao escolher.
- Toda cor de componente (pasta, botão rápido, fundo) se escolhe pela grade de cartões do `ComponentColorSheet` (referência "Card color"), aberta por `AureoleColorField` ou por `AureoleColorPickerDialog`; nunca com bolinhas, chips de categoria, rampa de tons ou seletor de matiz (`relogio-seletor-tela` RF-03). O `AureoleThemeColorPicker` deixou de existir.
- Persistir como `ThemeColorRef` (JSON), não como ARGB solto, para acompanhar a troca de tema. Valor ARGB antigo migra para `Fixed` na leitura (0 ou desconhecido = Padrão do tema); ninguém perde o que já configurou.
