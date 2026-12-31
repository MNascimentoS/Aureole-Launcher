# Mapa: receitas

Caminhos relativos a `app/src/main/java/dev/mnascimentos/aureole/` (`M/`). Gates e regras: `agents/aureole_testing.md`. Gradle: um comando por chamada.

## Nova sheet de menu
Exemplo: `M/composable/appitem/AppItemMenus.kt` (`AppItemBottomSheet`).
1. Crie `*Sheet.kt` só com `@Composable`; models em `model/`.
2. Chame `AureoleMenuListSheet(title, onDismiss, params = MenuSheetParams(...)) { entries }` (`M/composable/menu/AureoleMenuSheet.kt`).
3. Monte `buildList<MenuEntry>` (`MenuEntry.Row/Section/Divider/Content`, `M/composable/menu/model/MenuEntry.kt`); destrutivo com `isDestructive = true`.
4. Textos em `R.string.<feature>_<comp>_<item>` (receita de string). Remoção usa `UndoController`; desinstalar usa `requiresHold`.
5. Abra a sheet a partir de uma flag no UiState (ver ordem em `features.md`). Adicione `@AureolePreview` privado e screenshot test.

## Nova sheet com abas
Exemplo: `M/feature/home/components/clock/EditClockBottomSheet.kt`; outro: `quickbutton/QuickButtonAppearanceBottomSheet.kt`.
1. Enum das abas em `model/` com `@StringRes labelRes`, `index`, `pageCount` (`clock/model/ClockTab.kt`).
2. `HorizontalPager` + `rememberPagerState`; barra **no rodapé** com `AureoleSheetTabBar` (`M/composable/controls/AureoleSheetTabBar.kt`), via wrapper como `EditClockTabBar`.
3. Cada página rolável usa `.fadingEdges(scrollState, AureoleDS.dimens.fadingEdge)` (`M/core/designsystem/utils/FadingEdges.kt`); num pager, `isActive` só na página assentada, para a faixa do título seguir a página da frente.
4. Clique na aba: `pagerState.animateScrollToPage(tab.index)`. Cabeçalho com `OverlaySheetHeader`.

## Nova string (EN + pt-rBR)
Exemplo de chave: `home_app_menu_uninstall`.
1. `app/src/main/res/values/strings.xml` e `app/src/main/res/values-pt-rBR/strings.xml`, mesma chave nos dois (hoje 539 entradas em cada).
2. Chave `<feature>_<componente>_<descrição>` em snake_case; placeholders posicionais (`%1$d`); plural em `<plurals>`.
3. Uso: `stringResource(R.string.x)`, `@StringRes` em models ou `TextResource.Res`. Não há `AureoleDS.strings`.

## Novo token do DS
- **Dimen:** `val x: Dp = N.dp` no `data class AureoleDimens` (`M/core/designsystem/theme/AureoleDimens.kt`). Se for `radius*`, edite também o factory `from(...)` no fim do arquivo. Testes: `AureoleDimensTokensTest`, `AureoleDimensCornerRadiusTest` (`app/src/test/.../core/designsystem/theme/`).
- **Cor:** campo em `AureoleColors` (`theme/AureoleColor.kt`) **com default**. Sem default, atualize todo `AureoleColors(`: `LocalAureoleColors`, `frostbiteColors`, `palette/ThemePaletteBase.kt` (claro, escuro, `buildSeedAureoleColors`) e o helper `presetPalette` em `palette/ThemePalettePresets.kt` (um campo novo vira mais um valor na string de hex).
- Cor referenciável pelo usuário: edite também `ThemeColorRole` e `ThemeColorRef.resolve` (`palette/ThemeColorRef.kt`).
- Mapeamento Material só em `AureoleTheme.kt` (`buildDarkColorScheme`/`buildLightColorScheme`), se precisar de role Material.

## Nova preferência persistida
Exemplo: `clockTextColorRef` em `M/core/data/repository/ClockSettings.kt`. Cada área tem a sua classe e o seu arquivo de prefs (`SettingsRepository` só as entrega).
1. Constante `KEY_X` e `DEFAULT_X` no `companion object` da classe da área.
2. Propriedade `var x: T get() = prefs.getX(KEY_X, DEFAULT_X) set(v) = prefs.edit { putX(KEY_X, v) }`.
3. Se o reset deve limpar: `resetClockSettings` ou `performFactoryReset`/`LocalDataWiper`. Arquivo de prefs novo: entra em `PreferencesSnapshot.files` (o Reset e a cópia da home vêm dessa lista; o teste cobra) e em `SettingsAreaMigration.areaPrefsNames` (regras de backup). Chave antiga que muda de arquivo: `SettingsAreaMigration` (copia, confere, marca, limpa) e teste por chave.
4. Exponha pelo UiState da área (`ClockUiState`, `GroupsUiState`, … ou `SettingsUiState`), lendo na classe da área, não no ViewModel (ex.: `ClockAreaLogic`; teste em JVM puro com os fakes de `test/.../fakes/`).
5. Cor do usuário: guarde `ThemeColorRef.toJson()`, leia com `parseThemeColorRef` (teste `ThemeColorRefTest`). Classe própria de prefs: `OnboardingPreferences.kt` + `OnboardingPreferencesTest`.

## Novo screenshot test
Regras e contrato em [`aureole_screenshots.md`](../aureole_screenshots.md). Componente isolado não tem screenshot
próprio. Em todas as receitas: casos com `@Composable private fun XCase(...)` envolvendo
`ProvideHomeUiState(MainUiState(...)) { AureoleLauncherTheme { ... } }`, dados repetidos em `fixtures/`, máx. 800
linhas; `@PreviewTest` vem de `com.android.tools.screenshot.PreviewTest`. Depois: `./gradlew updateDebugScreenshotTest`,
`./gradlew validateDebugScreenshotTest` e `./gradlew testDebugUnitTest --tests "*ScreenshotContractTest*"`.

### Estado de tela
Exemplo: `app/src/screenshotTest/java/dev/mnascimentos/aureole/telas/<tela>/<Tela>TelaScreenshotTest.kt`.
1. Um arquivo por tela; id da pasta em minúsculas sem separador (`todosapps`), imutável.
2. `@PreviewTest @AureolePreview @Composable private fun <Estado>ScreenshotTest() = XCase(...)`; o primeiro é `Padrao`.
3. Até 3 estados em retrato, só quando muda o layout. O `Padrao` leva também `@AureoleLandscapePreview` e o arquivo
   `@paisagem`; caso fora de `HomeCase`/`SettingsRootCase`/`SettingsSheetCase` vai dentro de `OrientedCase { }`.
4. KDoc antes do `package` com o título da tela, `@en`, `@area` e `@paisagem`; KDoc em cada função com o título do
   estado na primeira frase e `@en` (`aureole_screenshots.md` §3). Nada a listar em outro arquivo.
5. Sheet ou dialog dos ajustes sai sobre o que está atrás, borrado: `SettingsSheetCase(sheet)` (raiz atrás) ou
   `BlurredBehindCase(behind, content)` (outra tela atrás, com um só scrim), ambos em `fixtures/SettingsFixtures.kt`.

### Passo de fluxo
Exemplo: `app/src/screenshotTest/java/dev/mnascimentos/aureole/fluxos/<fluxo>/<Fluxo>FluxoScreenshotTest.kt`.
1. `fun P<NN><Passo>ScreenshotTest()` com `NN` contínuo a partir de `01`, estado de cada passo montado à mão.
2. Passo igual a um estado de tela não gera PNG: linha `@ref <passo> telas/<id>/<Estado> <título> / <title>` no KDoc
   do arquivo do fluxo. Os outros passos têm o título no KDoc da função, como os estados de tela.

### Item de catálogo
Exemplo: `app/src/screenshotTest/java/dev/mnascimentos/aureole/catalogo/<grupo>/<Grupo>CatalogoScreenshotTest.kt`.
1. Um preview por grupo (`fun <Grupo>ScreenshotTest()`) com todas as variantes em coluna.
2. Variante nova de um primitivo entra na coluna do grupo, não em PNG novo; grupo novo leva o título no KDoc do
   arquivo e da função.

## Novo teste de lógica de ViewModel em JVM puro
Exemplos: `app/src/test/.../composable/menu/model/MenuModelsTest.kt`, `.../feature/home/model/MainUiStateFavoritesTest.kt`.
1. Extraia a lógica para função pura em `model/` ou `extensions/`; o ViewModel só faz fiação.
2. Teste no pacote espelho em `app/src/test/`, só JUnit4 (`org.junit.Test`, `Assert`), sem Robolectric, sem `Context`/`Looper`/`Color` do Android.
3. Nomes de teste entre crases. Rode `./gradlew testDebugUnitTest --tests "*Nome*"`.
