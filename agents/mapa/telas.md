# Mapa de telas

gerado: 2026-12-29T18:06:42.542Z

<!-- Mantido pelo TeuSpecs. Uma seção por tela ("## id · Nome"); "- → id: como se chega" liga a outra tela; "- ✕ id" é uma ligação que foi tirada e não deve existir. -->

## home · Tela inicial
- parte: Home
- codigo: app/src/main/java/dev/mnascimentos/aureole/feature/home/HomeScreen.kt
- print: app/src/screenshotTestDebug/reference/dev/mnascimentos/aureole/telas/home/HomeTelaScreenshotTestKt/PadraoScreenshotTest_Dark Mode_c7acffac_0.png
- → all-apps: deslizar para cima, puxar a borda do alfabeto ou tocar num botão rápido com essa ação
- → customize: segurar num espaço vazio
- → home-layout-edit: segurar e arrastar um componente
- → clock-editor: segurar no relógio
- → app-menu: segurar num app
- → folder-open: toque numa pasta
- → folder-menu: segurar numa pasta
- → customize-group: segurar no grupo ou tocar no grupo vazio
- → quick-button: segurar no botão rápido
- → widget-group-editor: segurar no grupo de widgets
- → widget-picker: toque em adicionar widget no grupo vazio
- → favorites: toque no aviso da lista de apps vazia
- → settings-root: toque num botão rápido com a ação de abrir os ajustes do Aureole
- → release-notes: abre sozinha depois de uma atualização
- → update-dialog: abre sozinho quando há atualização
- → onboarding-welcome: abre sozinha na primeira vez
- → folder-open-list: toque em "Work"
- → folder-open-one: toque em "Music"
- → folder-open-list-plain: toque em "Tools"

A tela inicial, com a grade de relógio, grupos, listas de apps, widgets e botões rápidos.

## home-layout-edit · Editar layout
- parte: Home
- codigo: app/src/main/java/dev/mnascimentos/aureole/feature/home/grid/DynamicGridContainer.kt
- → clock-editor: toque em editar no relógio
- → favorites: toque em editar na lista de apps
- → customize-group: toque em editar no grupo de apps
- → quick-button: toque em editar no botão rápido
- → widget-group-editor: toque em editar no grupo de widgets
- → edit-component: toque em editar no grupo rolável

Modo de edição da grade, para mover, redimensionar, editar e remover componentes.

## all-apps · Todos os apps
- parte: Home
- codigo: app/src/main/java/dev/mnascimentos/aureole/feature/home/components/overlays/HomeOverlays.kt
- print: app/src/screenshotTestDebug/reference/dev/mnascimentos/aureole/telas/todosapps/TodosappsTelaScreenshotTestKt/PadraoScreenshotTest_Dark Mode_c7acffac_0.png
- → app-menu: segurar num app
- → settings-root: toque em "Configurações do Aureole" no fim da lista

Gaveta com todos os apps de A a Z, busca e alfabeto na borda.

## customize · Personalizar
- parte: Home
- codigo: app/src/main/java/dev/mnascimentos/aureole/feature/home/components/overlays/CustomizeBottomSheet.kt
- print: app/src/screenshotTestDebug/reference/dev/mnascimentos/aureole/telas/personalizar/PersonalizarTelaScreenshotTestKt/PadraoScreenshotTest_Dark Mode_c7acffac_0.png
- → home-layout-edit: toque em "Layout"
- → settings-appearance: toque em "Aparência"
- → settings-behavior: toque em "Comportamento"
- → widget-hub: toque em "Hub de widgets"
- → settings-root: toque em "Configurações"

Folha com os caminhos para layout, aparência, comportamento, hub de widgets e configurações.

## widget-hub · Hub de widgets
- parte: Home
- codigo: app/src/main/java/dev/mnascimentos/aureole/feature/home/components/overlays/CustomizeAddWidgetsScreen.kt
- print: app/src/screenshotTestDebug/reference/dev/mnascimentos/aureole/telas/personalizar/PersonalizarTelaScreenshotTestKt/AddWidgetsScreenshotTest_Dark Mode_c7acffac_0.png
- → hub-preview: toque no cartão ou em "Ver detalhes"
- → clock-editor: toque no + do Relógio
- → quick-button: toque no + do Botão rápido
- → customize-group: toque no + do Grupo de apps
- → favorites: toque no + da Lista de apps
- → edit-component: toque no + do Grupo rolável
- → widget-picker: toque no + de Widgets de apps

Tela cheia com os cartões dos componentes que podem ir para a home.

## hub-preview · Prévia do item
- parte: Home
- codigo: app/src/main/java/dev/mnascimentos/aureole/feature/home/components/overlays/CustomizeAddSheet.kt
- print: app/src/screenshotTestDebug/reference/dev/mnascimentos/aureole/telas/personalizar/PersonalizarTelaScreenshotTestKt/AdicionarScreenshotTest_Dark Mode_c7acffac_0.png
- → clock-editor: toque no + do Relógio
- → quick-button: toque no + do Botão rápido
- → customize-group: toque no + do Grupo de apps
- → favorites: toque no + da Lista de apps
- → edit-component: toque no + do Grupo rolável
- → widget-picker: toque no + de Widgets de apps

Popup com a prévia de um componente do hub, uma frase e o botão de adicionar.

## app-menu · Menu do app
- parte: Home
- codigo: app/src/main/java/dev/mnascimentos/aureole/composable/appitem/AppItemMenus.kt
- print: app/src/screenshotTestDebug/reference/dev/mnascimentos/aureole/telas/menuapp/MenuappTelaScreenshotTestKt/PadraoScreenshotTest_Dark Mode_c7acffac_0.png
- → customize-group: toque em "Personalizar grupo"
- → folder-form: toque em "Configurações da Pasta"
- → favorites: toque em "Configurações do painel rápido"
- → customize: toque em "Personalizar home"

Menu de um app, com atalhos, informações, favorito, ajustes e desinstalar.

## release-notes · O que há de novo
- parte: Home
- codigo: app/src/main/java/dev/mnascimentos/aureole/composable/sheets/ReleaseNotesBottomSheet.kt
- print: app/src/screenshotTestDebug/reference/dev/mnascimentos/aureole/telas/novidades/NovidadesTelaScreenshotTestKt/PadraoScreenshotTest_Dark Mode_c7acffac_0.png

Notas da versão atual e das anteriores.

## update-dialog · Atualização
- parte: Home
- codigo: app/src/main/java/dev/mnascimentos/aureole/feature/home/components/overlays/InAppUpdateDialog.kt
- print: app/src/screenshotTestDebug/reference/dev/mnascimentos/aureole/telas/atualizacao/AtualizacaoTelaScreenshotTestKt/PadraoScreenshotTest_Dark Mode_c7acffac_0.png

Aviso de que há uma atualização disponível ou já baixada.

## clock-editor · Personalizar relógio
- parte: Relógio
- codigo: app/src/main/java/dev/mnascimentos/aureole/feature/home/components/clock/EditClockBottomSheet.kt
- print: app/src/screenshotTestDebug/reference/dev/mnascimentos/aureole/telas/relogio/RelogioTelaScreenshotTestKt/PadraoScreenshotTest_Dark Mode_c7acffac_0.png
- → clock-format: aba Formato ou deslizar para o lado
- → clock-colors: aba Cores
- → clock-font-page: toque na fonte
- → settings-root: toque no logo ou segurar a alça

Folha do relógio com prévia, aberta na aba Estilo.

## clock-format · Relógio · Formato
- parte: Relógio
- codigo: app/src/main/java/dev/mnascimentos/aureole/feature/home/components/clock/EditClockPager.kt
- print: app/src/screenshotTestDebug/reference/dev/mnascimentos/aureole/fluxos/editarrelogio/EditarrelogioFluxoScreenshotTestKt/P07LayoutSemDataScreenshotTest_Dark Mode_c7acffac_0.png
- → clock-editor: aba Estilo ou deslizar para o lado
- → clock-colors: aba Cores ou deslizar para o lado

Aba com o formato da hora, a data e a mensagem do relógio.

## clock-colors · Relógio · Cores
- parte: Relógio
- codigo: app/src/main/java/dev/mnascimentos/aureole/feature/home/components/clock/EditClockPager.kt
- print: app/src/screenshotTestDebug/reference/dev/mnascimentos/aureole/telas/relogio/RelogioTelaScreenshotTestKt/CoresScreenshotTest_Dark Mode_c7acffac_0.png
- pos: 343, 426
- → clock-color-page: toque na cor do texto ou do cartão
- → clock-editor: aba Estilo
- → clock-format: aba Formato ou deslizar para o lado

Aba com as cores do texto e do cartão do relógio.

## clock-color-page · Cor do relógio
- parte: Relógio
- codigo: app/src/main/java/dev/mnascimentos/aureole/feature/home/components/clock/EditClockColorPage.kt
- print: app/src/screenshotTestDebug/reference/dev/mnascimentos/aureole/telas/relogio/RelogioTelaScreenshotTestKt/PaginaCorScreenshotTest_Dark Mode_c7acffac_0.png

Grade de cores para o texto ou para o cartão do relógio.

## clock-font-page · Fonte do relógio
- parte: Relógio
- codigo: app/src/main/java/dev/mnascimentos/aureole/feature/home/components/clock/EditClockFontPage.kt
- print: app/src/screenshotTestDebug/reference/dev/mnascimentos/aureole/telas/relogioseletor/RelogioseletorTelaScreenshotTestKt/PadraoScreenshotTest_Dark Mode_c7acffac_0.png

Negrito, tamanho e grade de fontes do relógio.

## customize-group · Personalizar grupo
- parte: Grupo e pastas
- codigo: app/src/main/java/dev/mnascimentos/aureole/feature/home/components/containers/EditContainerScreen.kt
- print: app/src/screenshotTestDebug/reference/dev/mnascimentos/aureole/telas/container/ContainerTelaScreenshotTestKt/PadraoScreenshotTest_Dark Mode_c7acffac_0.png
- → customize-group-layout: aba Layout
- → customize-group-appearance: aba Aparência
- → group-add-apps: toque em "App" ou na prévia
- → group-new-folder: toque em "Pasta"
- → group-quick-button: toque em "Botão rápido"
- → group-folder-editor: toque numa pasta da lista
- → group-quick-button-editor: toque num botão rápido da lista
- → settings-root: toque no logo ou segurar a alça
- → folder-form: toque em "Folder"
- → folder-apps: toque em "Media"

Folha do grupo com a prévia no topo, aberta na aba Itens.

## customize-group-layout · Personalizar grupo · Layout
- parte: Grupo e pastas
- codigo: app/src/main/java/dev/mnascimentos/aureole/feature/home/components/containers/GroupLayoutTab.kt
- print: app/src/screenshotTestDebug/reference/dev/mnascimentos/aureole/telas/container/ContainerTelaScreenshotTestKt/LayoutScreenshotTest_Dark Mode_c7acffac_0.png
- → customize-group: aba Itens
- → customize-group-appearance: aba Aparência

Aba com a posição, o alinhamento e o espaço dos itens do grupo.

## customize-group-appearance · Personalizar grupo · Aparência
- parte: Grupo e pastas
- codigo: app/src/main/java/dev/mnascimentos/aureole/feature/home/components/containers/GroupAppearanceTab.kt
- print: app/src/screenshotTestDebug/reference/dev/mnascimentos/aureole/telas/container/ContainerTelaScreenshotTestKt/AparenciaScreenshotTest_Dark Mode_c7acffac_0.png
- → group-color-page: toque numa linha de cor
- → customize-group: aba Itens
- → customize-group-layout: aba Layout

Aba com as cores, o jeito das pastas e os nomes do grupo.

## group-add-apps · Adicionar apps
- parte: Grupo e pastas
- codigo: app/src/main/java/dev/mnascimentos/aureole/feature/home/components/containers/GroupAppsPages.kt
- print: app/src/screenshotTestDebug/reference/dev/mnascimentos/aureole/telas/container/ContainerTelaScreenshotTestKt/NovoAdicionarAppsScreenshotTest_Dark Mode_c7acffac_0.png

Busca e lista para pôr ou tirar apps do grupo.

## group-new-folder · Nova pasta
- parte: Grupo e pastas
- codigo: app/src/main/java/dev/mnascimentos/aureole/feature/home/components/containers/GroupAppsPages.kt
- print: app/src/screenshotTestDebug/reference/dev/mnascimentos/aureole/telas/container/ContainerTelaScreenshotTestKt/NovoNovaPastaScreenshotTest_Dark Mode_c7acffac_0.png

Nome, seletor de apps e botão para criar uma pasta no grupo.

## group-quick-button · Adicionar botão rápido
- parte: Grupo e pastas
- codigo: app/src/main/java/dev/mnascimentos/aureole/feature/home/components/containers/GroupSheetBody.kt

Escolha da ação de um botão rápido novo no grupo.

## group-color-page · Cor do grupo
- parte: Grupo e pastas
- codigo: app/src/main/java/dev/mnascimentos/aureole/feature/home/components/containers/GroupAppearanceTab.kt
- print: app/src/screenshotTestDebug/reference/dev/mnascimentos/aureole/telas/container/ContainerTelaScreenshotTestKt/PaginaCorScreenshotTest_Dark Mode_c7acffac_0.png

Escolha da cor do fundo do grupo ou dos itens.

## group-folder-editor · Pasta do grupo
- parte: Grupo e pastas
- codigo: app/src/main/java/dev/mnascimentos/aureole/feature/home/components/containers/GroupItemEditors.kt
- → folder-icons: toque em "Todos os ícones"
- → color-picker: toque no campo de cor

Edita ícone, cor e exibição de uma pasta dentro da folha do grupo.

## group-quick-button-editor · Botão rápido do grupo
- parte: Grupo e pastas
- codigo: app/src/main/java/dev/mnascimentos/aureole/feature/home/components/containers/GroupItemEditors.kt
- → color-picker: toque num campo de cor da aba Cores

Edita o ícone e as cores de um botão rápido dentro da folha do grupo.

## folder-open · Pasta aberta
- parte: Grupo e pastas
- codigo: app/src/main/java/dev/mnascimentos/aureole/feature/home/components/containers/folder/OpenedFolderPopup.kt
- print: app/src/screenshotTestDebug/reference/dev/mnascimentos/aureole/telas/container/ContainerTelaScreenshotTestKt/PastaScreenshotTest_Dark Mode_c7acffac_0.png
- → app-menu: segurar num app da pasta

Popup com os apps da pasta sobre a home.

## folder-menu · Menu da pasta
- parte: Grupo e pastas
- codigo: app/src/main/java/dev/mnascimentos/aureole/feature/home/components/containers/folder/ContainerFolderBottomSheet.kt
- print: app/src/screenshotTestDebug/reference/dev/mnascimentos/aureole/telas/menushome/MenushomeTelaScreenshotTestKt/PadraoScreenshotTest_Dark Mode_c7acffac_0.png
- → folder-apps: toque em "Editar itens da pasta"
- → folder-form: toque em "Editar pasta"
- → customize-group: toque em "Personalizar grupo"
- → customize: toque em "Personalizar home"
- → settings-root: toque no logo do Aureole
- → folder-apps-tray: toque em "Edit folder items"
- → folder-apps-look: toque em "Edit folder"

Menu da pasta, para editar os itens, a pasta e o grupo ou remover.

## folder-apps · Apps na pasta
- parte: Grupo e pastas
- codigo: app/src/main/java/dev/mnascimentos/aureole/feature/home/components/containers/folder/FolderAppPickerPanel.kt
- print: app/src/screenshotTestDebug/reference/dev/mnascimentos/aureole/telas/container/ContainerTelaScreenshotTestKt/PastaAppsScreenshotTest_Dark Mode_c7acffac_0.png
- → folder-apps-look: toque em "Look"
- → widget-picker: toque em "+ Add widget"
- → folder-apps-tray: toque em "3 in the folder"
- → folder-apps-search: toque em "Buscar"

Seletor dos apps da pasta, com busca e bandeja dos escolhidos.

## folder-form · Editar pasta
- parte: Grupo e pastas
- codigo: app/src/main/java/dev/mnascimentos/aureole/composable/dialogs/FolderFormContent.kt
- print: app/src/screenshotTestDebug/reference/dev/mnascimentos/aureole/telas/container/ContainerTelaScreenshotTestKt/PastaEditarScreenshotTest_Dark Mode_c7acffac_0.png
- → folder-icons: toque em "Todos os ícones"
- → color-picker: toque no campo de cor
- → folder-form-look: toque em "Look"
- → widget-picker: toque em "+ Add widget"

Nome, ícone, exibição e cor da pasta, com a opção de excluir.

## folder-icons · Todos os ícones
- parte: Grupo e pastas
- codigo: app/src/main/java/dev/mnascimentos/aureole/composable/dialogs/FolderFormSections.kt

Grade com todos os ícones de pasta, no lugar do formulário.

## edit-component · Grupo rolável
- parte: Grupo e pastas
- codigo: app/src/main/java/dev/mnascimentos/aureole/feature/home/grid/EditContainerDialog.kt
- print: app/src/screenshotTestDebug/reference/dev/mnascimentos/aureole/telas/container/ContainerTelaScreenshotTestKt/RolavelScreenshotTest_Dark Mode_c7acffac_0.png
- → add-component: toque em "Adicionar componente"
- → clock-editor: toque em editar no relógio
- → customize-group: toque em editar no grupo de apps
- → favorites: toque em editar na lista de apps
- → quick-button: toque em editar no botão rápido
- → widget-group-editor: toque em editar no grupo de widgets
- → customize: toque em "Personalizar home"
- → settings-root: toque no logo ou segurar a alça

Rolagem e itens do grupo rolável.

## add-component · Adicionar componente
- parte: Grupo e pastas
- codigo: app/src/main/java/dev/mnascimentos/aureole/feature/home/grid/AddContainerDialog.kt
- print: app/src/screenshotTestDebug/reference/dev/mnascimentos/aureole/telas/container/ContainerTelaScreenshotTestKt/ComponentesScreenshotTest_Dark Mode_c7acffac_0.png
- → widget-picker: toque em Widgets

Lista dos componentes que cabem no grupo rolável.

## quick-button · Botão rápido
- parte: Botão rápido
- codigo: app/src/main/java/dev/mnascimentos/aureole/feature/home/components/quickbutton/QuickButtonSettingsBottomSheet.kt
- print: app/src/screenshotTestDebug/reference/dev/mnascimentos/aureole/telas/botaorapido/BotaorapidoTelaScreenshotTestKt/PadraoScreenshotTest_Dark Mode_c7acffac_0.png
- → shortcut-selection: toque em "Atalho de clique"
- → quick-button-appearance: toque em "Aparência"
- → customize-group: toque em "Personalizar grupo"
- → customize: toque em "Personalizar home"
- → settings-root: segurar a alça

Menu do botão rápido, com a ação do clique e a aparência.

## quick-button-appearance · Botão rápido · Ícone
- parte: Botão rápido
- codigo: app/src/main/java/dev/mnascimentos/aureole/feature/home/components/quickbutton/QuickButtonAppearanceBottomSheet.kt
- print: app/src/screenshotTestDebug/reference/dev/mnascimentos/aureole/telas/botaorapidoaparencia/BotaorapidoaparenciaTelaScreenshotTestKt/PadraoScreenshotTest_Dark Mode_c7acffac_0.png
- → quick-button-colors: aba Cores

Editor do botão com prévia e catálogo de ícones.

## quick-button-colors · Botão rápido · Cores
- parte: Botão rápido
- codigo: app/src/main/java/dev/mnascimentos/aureole/feature/home/components/quickbutton/QuickButtonAppearanceSections.kt
- → color-picker: toque num campo de cor
- → quick-button-appearance: aba Ícone

Cores do ícone, do fundo e do contorno do botão, e a opção de mostrar o nome.

## shortcut-selection · Atalhos
- parte: Botão rápido
- codigo: app/src/main/java/dev/mnascimentos/aureole/feature/home/components/quickbutton/ShortcutSelectionBottomSheet.kt
- print: app/src/screenshotTestDebug/reference/dev/mnascimentos/aureole/telas/atalhos/AtalhosTelaScreenshotTestKt/PadraoScreenshotTest_Dark Mode_c7acffac_0.png
- → settings-root: segurar a alça

Escolha da ação do botão rápido, com busca.

## color-picker · Escolher cor
- parte: Seletores
- codigo: app/src/main/java/dev/mnascimentos/aureole/composable/sheets/ComponentColorSheet.kt
- print: app/src/screenshotTestDebug/reference/dev/mnascimentos/aureole/telas/relogioseletor/RelogioseletorTelaScreenshotTestKt/CorScreenshotTest_Dark Mode_c7acffac_0.png

Grade com as cores do tema e das paletas.

## favorites · Escolher favoritos
- parte: Seletores
- codigo: app/src/main/java/dev/mnascimentos/aureole/composable/favorites/FavoriteAppsDialog.kt
- print: app/src/screenshotTestDebug/reference/dev/mnascimentos/aureole/telas/favoritos/FavoritosTelaScreenshotTestKt/PadraoScreenshotTest_Dark Mode_c7acffac_0.png
- → settings-root: toque no logo ou segurar a alça

Escolha e ordem dos favoritos de uma lista de apps.

## widget-picker · Seletor de widgets
- parte: Widgets
- codigo: app/src/main/java/dev/mnascimentos/aureole/feature/home/components/widgets/WidgetPickerScreen.kt
- print: app/src/screenshotTestDebug/reference/dev/mnascimentos/aureole/telas/widgets/WidgetsTelaScreenshotTestKt/PadraoScreenshotTest_Dark Mode_c7acffac_0.png
- → widget-group-editor: toque num widget ao criar um grupo

Lista dos apps com seus widgets para escolher.

## widget-group-editor · Widgets
- parte: Widgets
- codigo: app/src/main/java/dev/mnascimentos/aureole/feature/home/components/widgets/EditWidgetGroupScreen.kt
- print: app/src/screenshotTestDebug/reference/dev/mnascimentos/aureole/telas/widgets/WidgetsTelaScreenshotTestKt/GrupoScreenshotTest_Dark Mode_c7acffac_0.png
- → widget-picker: toque no cartão de adicionar widget
- → settings-root: toque no logo ou segurar a alça

Carrossel para adicionar, mover e remover os widgets de um grupo.

## onboarding-welcome · Bem-vindo ao Aureole
- parte: Onboarding
- codigo: app/src/main/java/dev/mnascimentos/aureole/feature/home/components/onboarding/WelcomeScreen.kt
- print: app/src/screenshotTestDebug/reference/dev/mnascimentos/aureole/fluxos/onboarding/OnboardingFluxoScreenshotTestKt/P01BoasVindasScreenshotTest_Dark Mode_c7acffac_0.png
- → onboarding-default-home: toque em "Começar do zero"
- → onboarding-gesture-coach: toque em "Começar do zero", se o Aureole já é o launcher padrão
- → onboarding-presets: toque em "Usar um layout pronto"
- → onboarding-checklist: toque em "Pular introdução"

Primeira tela do app, para começar do zero, usar um layout pronto ou pular.

## onboarding-presets · Escolha um ponto de partida
- parte: Onboarding
- codigo: app/src/main/java/dev/mnascimentos/aureole/feature/home/components/onboarding/OnboardingPresetScreen.kt
- print: app/src/screenshotTestDebug/reference/dev/mnascimentos/aureole/fluxos/onboarding/OnboardingFluxoScreenshotTestKt/P18EscolhaLayoutScreenshotTest_Dark Mode_c7acffac_0.png
- → onboarding-default-home: toque em "Usar" no layout
- → onboarding-gesture-coach: toque em "Usar", se o Aureole já é o launcher padrão

Escolha de um layout pronto para a home.

## onboarding-default-home · Faça do Aureole sua casa
- parte: Onboarding
- codigo: app/src/main/java/dev/mnascimentos/aureole/feature/home/components/onboarding/DefaultHomeStepComponent.kt
- print: app/src/screenshotTestDebug/reference/dev/mnascimentos/aureole/fluxos/onboarding/OnboardingFluxoScreenshotTestKt/P02LauncherPadraoScreenshotTest_Dark Mode_c7acffac_0.png
- → onboarding-gesture-coach: definir como tela inicial ou tocar em "Agora não"

Pedido para definir o Aureole como tela inicial do aparelho.

## onboarding-gesture-coach · Treino de gestos
- parte: Onboarding
- codigo: app/src/main/java/dev/mnascimentos/aureole/feature/home/components/onboarding/GestureCoachComponent.kt
- print: app/src/screenshotTestDebug/reference/dev/mnascimentos/aureole/fluxos/onboarding/OnboardingFluxoScreenshotTestKt/P03TodosAppsScreenshotTest_Dark Mode_c7acffac_0.png
- → all-apps: deslizar para cima
- → customize: tocar e segurar
- → onboarding-checklist: concluir ou pular os gestos

Ensina os gestos da home, um de cada vez.

## onboarding-checklist · Primeiros passos
- parte: Onboarding
- codigo: app/src/main/java/dev/mnascimentos/aureole/feature/home/components/onboarding/OnboardingChecklistComponent.kt
- print: app/src/screenshotTestDebug/reference/dev/mnascimentos/aureole/fluxos/onboarding/OnboardingFluxoScreenshotTestKt/P08ChecklistInicioScreenshotTest_Dark Mode_c7acffac_0.png
- → onboarding-visual: toque na etapa do visual
- → clock-editor: toque na etapa do relógio
- → customize-group: toque na etapa do grupo
- → favorites: toque na etapa dos favoritos
- → widget-group-editor: toque na etapa dos widgets
- → home-layout-edit: toque na etapa do layout
- → settings-root: toque na etapa dos ajustes
- → onboarding-celebration: concluir todas as etapas
- → home: toque em "Dispensar guia" ou "Minimizar"

Lista de etapas para montar a home.

## onboarding-visual · Visual · Paleta
- parte: Onboarding
- codigo: app/src/main/java/dev/mnascimentos/aureole/feature/home/components/onboarding/OnboardingVisualSheetComponent.kt
- print: app/src/screenshotTestDebug/reference/dev/mnascimentos/aureole/fluxos/onboarding/OnboardingFluxoScreenshotTestKt/P12VisualPaletaScreenshotTest_Dark Mode_c7acffac_0.png
- → onboarding-visual-font: aba Fonte

Escolha da paleta de cores durante os primeiros passos.

## onboarding-visual-font · Visual · Fonte
- parte: Onboarding
- codigo: app/src/main/java/dev/mnascimentos/aureole/feature/home/components/onboarding/OnboardingVisualSheetComponent.kt
- print: app/src/screenshotTestDebug/reference/dev/mnascimentos/aureole/fluxos/onboarding/OnboardingFluxoScreenshotTestKt/P13VisualFonteScreenshotTest_Dark Mode_c7acffac_0.png
- → onboarding-visual: aba Paleta

Escolha da fonte durante os primeiros passos.

## onboarding-celebration · Tudo pronto
- parte: Onboarding
- codigo: app/src/main/java/dev/mnascimentos/aureole/feature/home/components/onboarding/OnboardingCelebrationComponent.kt
- print: app/src/screenshotTestDebug/reference/dev/mnascimentos/aureole/fluxos/onboarding/OnboardingFluxoScreenshotTestKt/P17TudoProntoScreenshotTest_Dark Mode_c7acffac_0.png
- → home: fecha sozinha

Comemoração do fim dos primeiros passos.

## settings-root · Configurações
- parte: Configurações
- codigo: app/src/main/java/dev/mnascimentos/aureole/feature/settings/screens/SettingsRootScreen.kt
- print: app/src/screenshotTestDebug/reference/dev/mnascimentos/aureole/telas/ajustes/AjustesTelaScreenshotTestKt/PadraoScreenshotTest_Dark Mode_c7acffac_0.png
- → settings-appearance: toque em "Aparência"
- → settings-behavior: toque em "Comportamento"
- → settings-advanced: toque em "Avançado"
- → release-notes: toque no logo ou na versão
- → secret-game: cinco toques em "Muito obrigado!"
- → secret-best-score: segurar "Muito obrigado!"

Tela principal das configurações, com as áreas do app.

## settings-appearance · Aparência
- parte: Configurações
- codigo: app/src/main/java/dev/mnascimentos/aureole/feature/settings/components/AppearanceAreaSheet.kt
- print: app/src/screenshotTestDebug/reference/dev/mnascimentos/aureole/telas/ajustes/AjustesTelaScreenshotTestKt/AparenciaScreenshotTest_Dark Mode_c7acffac_0.png
- → settings-palette: toque em "Paleta de cores"
- → settings-font: toque em "Alterar fonte"
- → settings-background: toque em "Definir plano de fundo"
- → cards-glass: toque em "Alterar borda" ou "Efeito de vidro"

Folha com paleta, fonte, plano de fundo, bordas e vidro.

## settings-palette · Paleta de cores
- parte: Configurações
- codigo: app/src/main/java/dev/mnascimentos/aureole/feature/settings/components/AppearancePickers.kt
- print: app/src/screenshotTestDebug/reference/dev/mnascimentos/aureole/telas/tema/TemaTelaScreenshotTestKt/PadraoScreenshotTest_Dark Mode_c7acffac_0.png

Escolha da paleta de cores do app.

## settings-font · Fonte
- parte: Configurações
- codigo: app/src/main/java/dev/mnascimentos/aureole/feature/settings/components/AppearancePickers.kt
- print: app/src/screenshotTestDebug/reference/dev/mnascimentos/aureole/telas/tema/TemaTelaScreenshotTestKt/FonteScreenshotTest_Dark Mode_c7acffac_0.png

Escolha da fonte do app.

## settings-background · Definir plano de fundo
- parte: Configurações
- codigo: app/src/main/java/dev/mnascimentos/aureole/feature/settings/components/SettingsAppearanceDialogs.kt
- print: app/src/screenshotTestDebug/reference/dev/mnascimentos/aureole/telas/ajustesfundo/AjustesfundoTelaScreenshotTestKt/PadraoScreenshotTest_Dark Mode_c7acffac_0.png
- → color-picker: toque em "Cor sólida"
- → wallpaper-editor: toque em "Editar foto" ou escolher uma foto
- → lock-screen-confirm: ligar ou desligar "Usar também na tela de bloqueio"

Escolha do fundo da home, com foto ou cor sólida.

## wallpaper-editor · Editar foto
- parte: Configurações
- codigo: app/src/main/java/dev/mnascimentos/aureole/feature/settings/components/wallpaper/WallpaperEditorOverlay.kt
- print: app/src/screenshotTestDebug/reference/dev/mnascimentos/aureole/telas/ajustesfundo/AjustesfundoTelaScreenshotTestKt/EnquadrarScreenshotTest_Dark Mode_c7acffac_0.png

Editor para enquadrar, escurecer e desfocar a foto de fundo.

## lock-screen-confirm · Usar na tela de bloqueio?
- parte: Configurações
- codigo: app/src/main/java/dev/mnascimentos/aureole/feature/settings/components/BackgroundLockScreenRow.kt
- print: app/src/screenshotTestDebug/reference/dev/mnascimentos/aureole/telas/confirmacao/ConfirmacaoTelaScreenshotTestKt/PadraoScreenshotTest_Dark Mode_c7acffac_0.png

Confirmação antes de mudar o fundo da tela de bloqueio.

## cards-glass · Cartões e vidro
- parte: Configurações
- codigo: app/src/main/java/dev/mnascimentos/aureole/feature/settings/components/CardsGlassBottomSheet.kt
- print: app/src/screenshotTestDebug/reference/dev/mnascimentos/aureole/telas/ajustesfundo/AjustesfundoTelaScreenshotTestKt/VidroScreenshotTest_Dark Mode_c7acffac_0.png
- pos: 984, 57

Ajuste da borda dos cartões e do efeito de vidro.

## settings-behavior · Comportamento
- parte: Configurações
- codigo: app/src/main/java/dev/mnascimentos/aureole/feature/settings/sections/BehaviorSections.kt
- print: app/src/screenshotTestDebug/reference/dev/mnascimentos/aureole/telas/personalizar/PersonalizarTelaScreenshotTestKt/BehaviorScreenshotTest_Dark Mode_c7acffac_0.png

Folha com as opções de comportamento do launcher.

## settings-advanced · Avançado
- parte: Configurações
- codigo: app/src/main/java/dev/mnascimentos/aureole/feature/settings/sections/AdvancedSections.kt
- print: app/src/screenshotTestDebug/reference/dev/mnascimentos/aureole/telas/ajustes/AjustesTelaScreenshotTestKt/AvancadoScreenshotTest_Dark Mode_c7acffac_0.png
- → release-notes: toque em "Novidades"
- → contributors: toque em "Colaboradores"
- → licenses: toque em "Licenças de código aberto"

Folha com opções avançadas, novidades, colaboradores e licenças.

## contributors · Colaboradores
- parte: Configurações
- codigo: app/src/main/java/dev/mnascimentos/aureole/feature/settings/components/ContributorsBottomSheet.kt
- print: app/src/screenshotTestDebug/reference/dev/mnascimentos/aureole/telas/ajustesdialogos/AjustesdialogosTelaScreenshotTestKt/PadraoScreenshotTest_Dark Mode_c7acffac_0.png

Lista de quem colaborou com o app.

## licenses · Licenças de código aberto
- parte: Configurações
- codigo: app/src/main/java/dev/mnascimentos/aureole/feature/settings/screens/SettingsLicensesScreen.kt
- print: app/src/screenshotTestDebug/reference/dev/mnascimentos/aureole/telas/licencas/LicencasTelaScreenshotTestKt/PadraoScreenshotTest_Dark Mode_c7acffac_0.png
- → license-detail: toque numa licença

Lista das bibliotecas de código aberto usadas no app.

## license-detail · Detalhe da licença
- parte: Configurações
- codigo: app/src/main/java/dev/mnascimentos/aureole/feature/settings/components/LicenseDetailBottomSheet.kt
- print: app/src/screenshotTestDebug/reference/dev/mnascimentos/aureole/telas/licencas/LicencasTelaScreenshotTestKt/DetalheScreenshotTest_Dark Mode_c7acffac_0.png

Folha com os dados da licença de uma biblioteca.

## secret-game · Jogo secreto
- parte: Jogo secreto
- codigo: app/src/main/java/dev/mnascimentos/aureole/feature/secretgame/components/SecretGameOverlay.kt
- print: app/src/screenshotTestDebug/reference/dev/mnascimentos/aureole/fluxos/jogosecreto/JogosecretoFluxoScreenshotTestKt/P03JogandoScreenshotTest_Dark Mode_c7acffac_0.png
- pos: -2, 380

Jogo escondido em que a nave desvia dos rostos que caem.

## secret-best-score · Melhor pontuação
- parte: Jogo secreto
- codigo: app/src/main/java/dev/mnascimentos/aureole/feature/secretgame/components/SecretBestScorePopup.kt
- print: app/src/screenshotTestDebug/reference/dev/mnascimentos/aureole/fluxos/jogosecreto/JogosecretoFluxoScreenshotTestKt/P06RecordeScreenshotTest_Dark Mode_c7acffac_0.png
- pos: -1, -23
- → secret-game: toque em "Jogar"

Popup com a melhor pontuação do jogo secreto e o botão de jogar.

## itens · Customize group · Items

## itens-expandida · Items expandida (prévia presa no topo)

## layout · Customize group · Layout

## aparencia · Customize group · Appearance

## oito · Grupo com 8 itens (linha encolhe)

## add-apps · Add apps

## nova-pasta · New folder (abre expandida)

## dica-1 · Grupo novo vazio · dica 1

## add-apps-novo · Add apps (grupo novo)

## dica-2 · Dica 2 · grupo já na home

## dica-3 · Dica 3 · em pé ou deitado

## paisagem · Paisagem (gire o celular)
- → nova-pasta: toque em "' + IC.pasta(24) + 'Folder"

## folder-open-one · Pasta aberta com um widget
- codigo: app/src/main/java/dev/mnascimentos/aureole/feature/home/components/containers/folder/OpenedFolderLayouts.kt

Music em Expanded: apps em cima e o widget embaixo, 16 dp acima da borda; sem título.

## folder-open-list · Pasta em lista com widget
- codigo: app/src/main/java/dev/mnascimentos/aureole/feature/home/components/containers/folder/OpenedFolderPopup.kt

Work em Popup com widget: mesmo tamanho (210 dp) e posição da lista sem widget, apps em cima e carrossel de 178 dp embaixo, sem título.

## folder-open-list-plain · Pasta em lista sem widget
- codigo: app/src/main/java/dev/mnascimentos/aureole/feature/home/components/containers/folder/OpenedFolderPopup.kt

Tools (cor Purple) abre em Popup com o fundo da lista na cor da pasta.

## folder-form-look · Nova pasta · Look
- codigo: app/src/main/java/dev/mnascimentos/aureole/composable/dialogs/FolderFormSections.kt
- → folder-form: toque em "Apps"
- → folder-form-look-popup: toque em "Popup"

"How the folder opens" vem primeiro, em Expanded por padrão; sem a parte de ícones, só "Folder color"; sem botão "Create" (fechar cria a pasta se tiver app ou widget).

## folder-form-look-popup · Nova pasta · Look · Popup
- codigo: app/src/main/java/dev/mnascimentos/aureole/composable/dialogs/FolderFormSections.kt
- → folder-form: toque em "Apps"
- → folder-form-look: toque em "Expanded"
- → folder-form-icon: toque em "Folder icon"

Tela nova: com Popup marcado aparece só a linha "Folder icon ›" (prévia + "Icon · Folder"), antes de "Folder color".

## folder-form-icon · Nova pasta · Ícone
- codigo: app/src/main/java/dev/mnascimentos/aureole/composable/dialogs/FolderFormSections.kt
- → folder-form-look-popup: back do sistema (sem botão de voltar na tela)

Tela nova: a mesma página de ícones, ao criar a pasta.

## folder-apps-look · Editar pasta · Look
- codigo: app/src/main/java/dev/mnascimentos/aureole/composable/dialogs/FolderFormSections.kt
- → folder-apps: toque em "Apps"
- → folder-apps-look-popup: toque em "Popup"

Media abre em Expanded: "How the folder opens" primeiro, "Folder color", separador a 463 dp e "Delete folder".

## folder-apps-look-popup · Editar pasta · Look · Popup
- codigo: app/src/main/java/dev/mnascimentos/aureole/composable/dialogs/FolderFormSections.kt
- → folder-apps: toque em "Apps"
- → folder-apps-look: toque em "Expanded"
- → folder-apps-icon: toque em "Folder icon"

Tela nova: o mesmo da Popup ao criar, com separador e "Delete folder" no fim (texto a 579 dp).

## folder-apps-icon · Editar pasta · Ícone
- codigo: app/src/main/java/dev/mnascimentos/aureole/composable/dialogs/FolderFormSections.kt
- → folder-apps-look-popup: back do sistema (sem botão de voltar na tela)

Tela nova: a página de ícones (a de "All icons" de hoje) no lugar da aba Look, com o segmento Apps | Icon | Letter | Emoji no topo, chips de categoria e o catálogo com os sugeridos primeiro.

## folder-apps-tray · Bandeja aberta
- codigo: app/src/main/java/dev/mnascimentos/aureole/feature/home/components/containers/folder/FolderAppPickerFooter.kt

O cartão "In the folder" nasce da pílula com animação e volta a ela em "Done".

## folder-apps-search · Busca no seletor
