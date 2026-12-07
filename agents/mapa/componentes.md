# Mapa: componentes

Caminhos relativos a `app/src/main/java/dev/mnascimentos/aureole/` (`M/`). Nomes de params são os principais, não a lista completa.
Antes de criar um composable, procure aqui. Regras em `agents/aureole_components.md`.

## Sheets e menus
| Nome | Arquivo | Para que serve | Params-chave | Quando usar em vez de outro |
|---|---|---|---|---|
| AureoleMenuListSheet | composable/menu/AureoleMenuSheet.kt | Menu em lista vertical; destrutivos vão ao fim, em vermelho | title, onDismiss, params: MenuSheetParams, entries(dismiss) | Padrão para todo menu de ações |
| AureoleMenuSheet | composable/menu/AureoleMenuSheet.kt | Base do menu com header e conteúdo livre | title, onDismiss, params, content(dismiss) | Só se o conteúdo não for lista de `MenuEntry` |
| AureoleMenuEntries | composable/menu/AureoleMenuEntries.kt | Renderiza `MenuEntry` (Row, Section, Divider, Content); `internal` | entries | Já vem dentro dos dois acima |
| AureoleMenuRow / SectionLabel / Note | composable/menu/AureoleMenuRows.kt | Linha, rótulo de seção e nota. Ícone centrado nos textos; `MenuRowParams.iconAlignment = Alignment.Top` põe o topo do ícone no topo do título (chevron segue centrado) | MenuRowParams, text | Via `MenuEntry`; avulso só em layout próprio |
| AureoleRadioRow | composable/menu/AureoleRadioRow.kt | Linha de escolha única | - | Escolha única em lista (ação do atalho) |
| AureoleSwitchRow | composable/menu/AureoleSwitchRow.kt | Linha com switch; `SwitchRowParams.titleStyle = SECTION_LABEL` escreve o título como rótulo de seção, sem caixa alta (só "Peso do relógio"); `hasSideInset = false` tira o recuo de 4 dp dos lados (só na sheet "Fonte do relógio") | SwitchRowParams | Toggle dentro de menu/sheet |
| OverlaySheetHeader (+Logo) | core/designsystem/components/OverlaySheetHeader.kt | Cabeçalho de toda sheet; `internal`, token `sheetHeaderGap` | título, modifier, ação opcional | Sempre; ajuste aqui, nunca numa sheet só |
| AureoleEditOverlay | core/designsystem/components/AureoleEditOverlay.kt | Overlay base de edição; alça visível no topo (`OverlaySheetGestureZone`, `internal`: barra `SheetHandleBarHeight`, alvo 48 dp, TalkBack "Fechar"). `showsDismissFeedback` no config: alça acesa e tick `SegmentFrequentTick` ao arrastar abaixo da altura de fechar (só a sheet do relógio) | AureoleEditOverlayParams | Sheet fora do padrão de menu `contentEndMargin` no config: margem vazia no fim do conteúdo (16 dp nas páginas do relógio) que, sozinha, não faz a sheet expandir (entra na folga de `expandTarget`); a prévia não apaga quando ainda cabe inteira na tela com a sheet expandida (`previewFitsExpanded`, `OverlaySheetMotion.previewFitsExpanded`, medido em `AnchoredPreviewLayout`); nos demais casos o fade segue igual (`clock-round-13` D-19). |
| AureoleOverlayBackdrop | core/designsystem/components/AureoleOverlayBackdrop.kt | Fundo com haze do overlay | hazeState | Backdrop de overlay |
| AureoleAutoSaveOverlay | composable/sheets/AureoleAutoSaveOverlay.kt | Overlay que salva sozinho (`hasTabBottomBar` para barra de abas) | AutoSaveOverlayParams | Edição sem botão Salvar |
| AureoleConfirmOverlay | composable/sheets/AureoleConfirmOverlay.kt | Confirmação em estilo sheet | — | Confirmação visual de sheet |
| AureoleOverlayWindow | composable/overlay/AureoleOverlayWindow.kt | Janela de overlay | — | Base de janelas de overlay |
| PickFontBottomSheet / PickPaletteBottomSheet | composable/sheets/ | Escolher fonte / paleta. A fonte de um componente (o relógio) é a página `ComponentFontPage` (`ComponentFontOptions`, `model/FontPickerModels.kt`) dentro da sheet do próprio componente, sem sheet própria (`clock-round-11` RF-06): switch Negrito, seção extra, divider e rótulo rolam com a grade numa lista só (`PickerGridExtras.header`, `clock-round-13` RF-03); "Launcher font" (`FONT_KEY_LAUNCHER`) primeiro, amostra própria nos tiles (`FontChipLook`), salva na hora. Paleta em modo cor: overload `PickPaletteBottomSheet(color = ComponentColorOptions)` (`ComponentColorSheet`, `model/ColorPickerSheetModels.kt`: `ComponentColorRole` TEXT/CARD, `componentColorEntries`, `selectedColorEntry`, `toColorRef`): "Theme" primeiro, "Current" para cor fora das paletas, tile com uma faixa só (`PaletteChip(strip=)`), salva `ThemeColorRef.Fixed` na hora e fecha. Corpos `PalettePickerGrid`/`FontPickerGrid` (internal, `fadesEdges` sobre barra de abas) e `ThemePreviewOverlay` (`miniHome`, `bottomBar`, `hasTabBottomBar`) servem a sheet Visual do onboarding | — | Só esses seletores; fonte de componente sempre por aqui |
| SheetPageSwitch, `sheetPageSlide`, `rememberSheetTabBarState`, SheetTabBarVisibility | composable/sheets/SheetPageTransition.kt | Página de uma sheet no lugar das abas: entra pela direita e as abas saem pela esquerda, com fade, em `SHEET_PAGE_SLIDE_MS` (280 ms, `core/designsystem/model/OverlaySheetMotion.kt`); a barra de abas encolhe e some junto. O título do `OverlaySheetHeader` troca com crossfade no mesmo tempo | page, isOnTabs, slides | Relógio, grupo (páginas de cor) e Ajustes (`AreaSheetContentSwitch`) (`clock-round-11` RF-07, RF-08) |
| ReleaseNotesBottomSheet | composable/sheets/ReleaseNotesBottomSheet.kt | Notas da versão | — | Só notas de versão |
| AppItemBottomSheet | composable/appitem/AppItemMenus.kt | Menu de ações do app (exemplo de `AureoleMenuListSheet`); sem o logo do Aureole settings no cabeçalho (`showHeaderAction = false`) | — | Menu de app |
| AureoleSheetTabBar | composable/controls/AureoleSheetTabBar.kt | Barra de abas fixa no rodapé | — | Sheet com abas |
| AureoleSheetSavedHint | composable/sheets/AureoleSheetSavedHint.kt | Linha "✓ Suas mudanças são salvas automaticamente ao fechar" (`overlay_sheet_saved_hint`) acima das abas; `onClick` opcional | modifier, onClick | Sheet sem botão de salvar (relógio, grupo) |
| `asSheetPage`, SheetPageBackButton | composable/sheets/AureoleSheetPage.kt | Página dentro de uma sheet com abas: `AureoleEditOverlayConfig.asSheetPage(title, subtitle, onBack, onClose)` põe voltar (`overlay_sheet_page_back`), título e subtítulo e esconde a barra | title, subtitle, onBack, onClose | Página de cor do relógio, páginas do grupo |
| AureolePopupBox/Header/MenuSection, AureoleHeaderBanner | core/designsystem/components/AureolePopup.kt | Peças de popup | — | Popups |
| AureolePopupMenuItem | core/designsystem/components/AureolePopupItem.kt | Item de popup | AureolePopupMenuItemParams | Item em popup |
| AppItemPopup | composable/appitem/AppItemPopupComponents.kt | Popup do app | — | Popup do app |

## Botões e ações
| Nome | Arquivo | Para que serve | Quando usar |
|---|---|---|---|
| AureoleActionRow, AureolePrimaryActionButton | composable/actions/AureoleActionRow.kt | Linha de ações e botão primário | Rodapé de ações |
| holdToConfirm (Modifier) | composable/actions/AureoleHoldToConfirm.kt | Segurar para confirmar (`requiresHold`) | Desinstalar |
| AddWidgetButton | composable/widgets/AddWidgetButton.kt | Adicionar widget | Linha de widgets |
| FavoriteAppRemoveButton | composable/favorites/FavoriteAppsDialogComponents.kt | Remover favorito | Lista de favoritos |

## Seletores e controles
| Nome | Arquivo | Para que serve | Quando usar |
|---|---|---|---|
| AureoleColorRow, NoneColorTile, ColorDot, NoneColorDot | composable/colorpage/ColorPageComponents.kt | Linha de cor (bolinha de 32 dp no topo da coluna de 36 dp, alinhada ao topo do título, `clock-round-13` RF-10; título, valor, chevron centrado; cor nula = "Nenhuma" tracejada) e o tile "Nenhuma" (fundo do tema, sem contorno). `hasInset = false` tira o recuo de 4 dp da bolinha | title, value, color, onClick | Cor de componente dentro da própria sheet (relógio, grupo) |
| ColorPageGrid, ColorPageGridParams | composable/colorpage/ColorPageGrid.kt, model/ColorPageGridParams.kt | Grade de uma página de cor: tiles `ComponentColorChip`; com `hasNone`, "Nenhuma" sozinha na linha, divider e rótulo rolando com a grade (`clock-round-10-2` RF-14) | label, role, tiles, hasNone, markedKey, themeColor, onSelect | Páginas de cor do relógio e do grupo |
| ComponentColorChip | composable/sheets/ComponentColorChip.kt | Tile único de cor (sobre `PaletteChip`): fundo e nome da paleta, barra na cor salva; "Tema"/"Atual" no fundo do tema, lidos só pelo nome | entry, role, themeColor, isSelected, onSelect | Seletor solto (`ComponentColorSheet`) e `ColorPageGrid` |
| ColorPageTile, `cardColorTiles`, `selectedCardColorTile`, `toCardColorRef`, ColorPageMetrics | composable/colorpage/model/ColorPageTiles.kt | Tiles da grade de uma página de cor de cartão: "Tema" (= `themeRef` do componente), "Atual", paletas; "Nenhuma" (nula) fica fora da lista, acima da grade | saved, themeRef, isDarkTheme | Relógio (`CLOCK_CARD_THEME_REF`) e grupo |
| AureoleColorField, AureoleColorPickerDialog | composable/color/AureoleColorField.kt, AureoleColorPickerDialog.kt | Escolha de cor: a linha abre a grade de cartões (`ComponentColorSheet`, referência "Card color") numa janela própria; o dialog sozinho serve quem abre a grade por outro gatilho (cartão "Solid color" do fundo) | `ColorFieldParams` / `ComponentColorOptions` | Toda cor de componente (pasta, botão rápido, fundo). Sem bolinhas, chips nem matiz |
| AureoleSegmentedControl, AureoleIconSegmentedControl | composable/controls/AureoleSegmentedControl.kt | Controle segmentado; `style = SegmentStyle(itemHeight, role)` (`composable/controls/model/SegmentStyle.kt`; altura padrão 48 dp, papel padrão `Role.Tab`, `Role.RadioButton` para escolha de valor) | Poucas opções exclusivas |
| AureoleCenteredOptionTile | composable/optiontile/AureoleOptionTile.kt (+ `model/OptionTileContent.kt`) | Tile de opção visual com amostra e rótulo centrados (`onClick` nulo = desligado); Layout e Format do relógio, Layout do grupo (`clock-round-11` D-01, D-02) | Escolha visual |
| AureoleIconCatalogGrid | composable/icons/AureoleIconCatalogGrid.kt | Catálogo de ícones | Escolher ícone |
| AureoleSearchField | composable/search/AureoleSearchField.kt | Campo de busca | Busca em sheet |
| AureoleFloatingSearchBar | core/designsystem/components/AureoleFloatingSearchBar.kt | Busca flutuante | Busca principal |

## Dialogs
| Nome | Arquivo | Para que serve |
|---|---|---|
| AureoleDialog (2 overloads), AureoleDialogHeader | core/designsystem/components/AureoleDialog.kt | Dialog base |
| AureoleConfirmDialog | composable/sheets/AureoleConfirmDialog.kt | Confirmar sim/não |
| CreateFolderDialog, FolderFormDialog, FolderFormSheet | composable/dialogs/ | Criar/editar pasta (dialog e sheet) |
| FolderFormGlyphCard, FolderNamePill, FolderGlyph, FolderBadge | composable/dialogs/FolderFormComponents.kt, FolderGlyph.kt | Peças de pasta |
| FavoriteAppsDialog | composable/favorites/FavoriteAppsDialog.kt | Gerenciar favoritos |
| UpdateAvailableDialog, UpdateDownloadedDialog | feature/home/components/overlays/InAppUpdateDialog.kt | Update in-app (só home) |
| SecretBestScorePopup | feature/secretgame/components/SecretBestScorePopup.kt | Recorde do jogo (popup central, exceção D-06) |

## Listas e itens
| Nome | Arquivo | Para que serve |
|---|---|---|
| AppItemRow, AureoleAppIcon, AppListSkeletonComponent | composable/appitem/ | Linha de app, ícone, skeleton. Ícone temático: cartão `surfaceVariant` + glifo guardado do app tingido de `onSurfaceHigh` (`ThemedIconStyle`, `AppInfo.getThemedIconBitmap`) |
| FavoriteAppRowInfo, FavoriteAppDragHandle, RemainingAppRow | composable/favorites/FavoriteAppsDialogComponents.kt | Peças da lista de favoritos |
| AureoleSectionHeader | core/designsystem/components/AureoleSectionHeader.kt | Cabeçalho de seção |
| AureoleDivider | core/designsystem/components/AureoleDivider.kt | Divisor do DS (8 dp acima e abaixo); usado nos menus e antes de "Aureole settings" no drawer |
| AppsList, AppsListDrawer, HomeAppItemRow | feature/home/components/favorites/AppsList.kt, appsdrawer/ | Lista e drawer da home |

## Relógio, widgets, texto e outros
| Nome | Arquivo | Para que serve |
|---|---|---|
| ClockHeader | composable/clock/ClockHeader.kt | Relógio do cabeçalho. Só toque longo (`detectTapGestures`, sem ripple, haptic `LongPress`, semântica `onLongClick` "Customize clock", sem `Role.Button`). Tamanhos saem do espaço: `resolveClockSizing(lines, largura, altura, …, textSize)` (hora contínua 12–68 sp pela largura e altura; `ClockTextSize` Pequeno 80%, Médio = hoje, Grande até 82 sp no que couber; `clockLargeLacksRoom` para o aviso "Sem espaço para crescer") e `clockMetrics` (mensagem, data, borda, raio e espaços como fração da hora, pisos 11 sp/8 dp), em `composable/clock/model/ClockSizing.kt` e `ClockSpacing.kt`. `Modifier.scaledLayout` (`ClockTextTrim.kt`) desenha reduzido. `trimVerticalBands` mede o texto na própria altura (nunca espremido pela célula) e a coluna do relógio usa `wrapContentHeight(unbounded = true)`: a data nunca cai sobre a hora; altura da linha da hora calibrada no screenshot (1,41 em antes do corte) |
| ClockContainer, HomeClockHeader, EditClockBottomSheet | feature/home/components/clock/ | Relógio e edição na home. Aviso de onboarding `AureoleSheetSavedHint` acima das abas (`showsClockSaveHint`, `model/ClockEditorSession.kt`); fechar com mudança oferece Desfazer (`editingClockSnapshot`, `clockUndoTarget`, `saveClockConfig`); sem botão de salvar; aba Style com Alinhamento primeiro, Layout (`ClockLayoutOption`, miniaturas de barras alinhadas como o relógio), Message (`ClockMessageOption`) e "Change font" (`EditClockFontSection` → página `EditClockFontPage`, `ClockSheetPage.Font`; com a sheet expandida, o toque a leva ao repouso para o relógio aparecer: `AureoleEditOverlayState.collapse()`, `collapseToRest`, `clock-round-13` D-18); Format › Date desabilitada sem data, e Style › Message igual sem mensagem: aviso no topo e o campo `EditClockGreetingField(enabled = false)` apagado embaixo (`clock-round-13` D-14, D-17 B). Aba Colors: linhas "Text color"/"Card color" sempre visíveis, cartão nulo = "None" com `NoneColorDot` (`EditClockColorsSection` via `AureoleColorRow`; `clockColorRefFor`, `clockColorTitleRes` em `model/ClockColorRows.kt`); a linha abre `EditClockColorPage` dentro da mesma sheet (abas escondidas, voltar no cabeçalho; tiles `ColorPageTile` (`composable/colorpage/`) via `clockColorTiles`/`toClockColorRef` em `model/ClockColorTiles.kt`, "None" primeiro no cartão, "Theme" do cartão = `CLOCK_CARD_THEME_REF`). Espaços do cartão: um só espaço visível entre as linhas (`ClockMetrics.visibleGapDp`, do pé de uma linha às maiúsculas da seguinte; `clock-round-13` D-16), medido na fonte do relógio por `rememberClockLineRooms` (`composable/clock/ClockLineRooms.kt`) e aplicado com `clockLineGap` (`model/ClockLineRoom.kt`); `clockLineGapDp` (`model/ClockSpacing.kt`) estima a altura do cartão na fonte do launcher. Hora e data numa linha que cabe no cartão: `fittedSizeSp`/`widestWidthPx` (`composable/clock/ClockTextMeasure.kt`, mede de novo até caber) e `TextClock` sem rolagem horizontal (`keepOnOneLine`); o aviso "No room to grow" também liga quando a hora encolhe (`ClockTimeText`, `timeIsShrunk`). Preview no tamanho da home: `ClockContainer` e o cabeçalho da lista medem (`onClockMeasured` → `MainUiState.clockSizes`, só em memória; `clockSizeOf`, `editingClockSize` em `extensions/MainUiStateClockSizeExt.kt`) e o preview reduz com `previewFitScale` (`composable/preview/model/PreviewFit.kt`); lado a lado (paisagem, `LocalOverlayLayout`) cresce até a coluna, no máximo `PREVIEW_MAX_GROWTH` (1,5×, D-15), com `previewFillScale`/`Modifier.fillLayout` (sem cartão, só o texto: `rememberClockTextWidthDp`, `clockTextSpan`), sem fade (`previewAlphaFor`), sheet com no máximo `sideSheetMaxWidth` (`OverlayHostSpec.sideBySideMaxSheetWidth`), relógio e grupo (`clock-round-13` RF-11, RF-12). Páginas no lugar das abas: `ClockSheetPage` (`Color(role)`, `Font`, `model/ClockSheetPage.kt`); partes da sheet (corpo, barra de abas, título da página no cabeçalho, `withPage`) em `EditClockSheetParts.kt`; `EditClockOverlayOptions.initialPage` abre direto numa página (screenshots) |
| PaletteChipLabel | composable/sheets/model/PaletteChipLabel.kt | Nome e faixa única de um `PaletteChip` (modo cor do seletor de paletas); `isPalette = false` faz o TalkBack ler só o nome |
| EditClockTextSizeSection, EditClockNotice | feature/home/components/clock/ | "Tamanho do texto" na sheet "Fonte do relógio" (slot `ComponentFontOptions.extraSection`, entre o switch e o divider) e o aviso com ícone de 16 dp (sem data / sem espaço). `ClockTextSizeOption`, `ClockRoom`, `showsNoRoomToGrow` em `model/ClockTextSizeOption.kt` | selectedKey, onSelect, showsNoRoom | Editor do relógio |
| EditClockPickerOpeners, EditClockGreeting, EditClockPickersParams | feature/home/components/clock/model/EditClockPagerParams.kt | Agrupam abridores dos seletores, texto digitado e dados dos seletores do editor do relógio |
| ClockFontChoice, `resolveClockFont`, `withMigratedFont` | core/data/model/ClockFontChoice.kt | Fonte do relógio (chave do catálogo ou `FONT_KEY_LAUNCHER`) + negrito; lê as chaves antigas (SANS_SERIF, BOLD, SERIF, MONOSPACE, ROUNDED) |
| ClockLayout, ClockLine, ClockMessage, `resolveClockLayout` | core/data/model/ClockLayout.kt | 7 layouts (linhas de cima para baixo), mensagem saudação/texto e leitura dos estilos antigos (migração) |
| WidgetPositionIndicatorBar | composable/widgets/WidgetPositionIndicatorBar.kt | Indicador de posição |
| WidgetPickerScreen, WidgetStackBottomSheet, EditWidgetGroupScreen (carrossel: `EditWidgetGroupCarousel`) | feature/home/components/widgets/ | Widgets na home |
| AureoleText (2 overloads) | core/designsystem/components/AureoleText.kt | Texto do DS, no lugar de `Text` |
| AureoleLogoRing | core/designsystem/components/AureoleLogoRing.kt | Anel do logo |
| AureoleTipCard, TipPulse | composable/tips/ (+ `model/TipCardModels.kt`: `TipCardContent`, `TipCardMetrics`) | Cartão de dica guiada (traços de passo, "Pular dicas", título, texto, botão em pílula; região "Dica N de M") e anel que pulsa no alvo (sem pulso com "remover animações") |
| AureoleUndoSnackbar | composable/undo/AureoleUndoSnackbar.kt | Snackbar de desfazer (state, isLeftHanded, onUndo, onTimeout); deslizar para o lado ou "Dispensar" do TalkBack chama `onTimeout` na hora; estado e regra do deslize (`shouldDismissUndo`) em `composable/undo/model` |
| UndoController | core/undo/UndoController.kt | Não é composable: `show(msg, undo)`, `undo()`, `expire(id)`; o timer fica na UI |
| LeftHandMirror | composable/mirror/LeftHandMirror.kt | Espelha o layout para canhotos |
| AureolePreviewFrame | composable/preview/AureolePreviewFrame.kt | Moldura de previews |
| `previewFitScale` | composable/preview/model/PreviewFit.kt | Escala da prévia de um componente medido na home (1 se cabe, nunca cresce) |
| AureoleMiniHome | composable/minihome/AureoleMiniHome.kt | Mini preview da home |
| ProvideHomeUiState | composable/HomeUiStateProvider.kt | Provê `MainUiState` em previews/testes |
| SettingsToggleItem, SettingsMenuItem, SettingsActionItem, SettingsHugeTitle | composable/SettingsComponents.kt | Itens da tela de Configurações |

## Só de uma feature (não reutilizar)
onboarding (`Onboarding*`, `WelcomeScreen`, `OnboardingPresetScreen`, `GestureCoach*`), containers (`Container*`, `EditContainerScreen`, `Group*` da sheet do grupo), quickbutton (`QuickButton*Sheet`, `ShortcutSelectionBottomSheet`), `CustomizeBottomSheet`, settings (`CardsGlassBottomSheet`, `ContributorsBottomSheet`, `LicenseDetailBottomSheet`, `WallpaperEditorOverlay`), secretgame.
