# Mapa: dados

Caminhos relativos a `app/src/main/java/dev/mnascimentos/aureole/` (`M/`). Não há DataStore: tudo é `SharedPreferences` (`MODE_PRIVATE`) mais Room.

## Repositórios (`core/data/repository/`)
| Arquivo | Guarda / faz |
|---|---|
| AppRepository | Apps instalados (Room `app_info`, DAO e `IconCache` injetados pelo Koin; defaults só para testes); `appsFlow`, `syncApps` (só grava e recarrega ícone e glifo temático do que mudou, por `planAppSync` em `core/data/model/AppSyncPlan.kt`; cria o glifo que faltar), `syncPackage`, `launchApp`; `app_info.lastUpdated` guarda o `lastUpdateTime` do pacote |
| ContainerRepository | Containers ("Grupo de apps e pastas" na UI) e itens (apps, pastas, quick buttons) no Room; mapeamento entidade ↔ modelo em `ContainerEntityMapping.kt`; grupo novo nasce com `newContainerColors` |
| FavoriteContainerRepository | Favoritos por container no Room |
| FolderRepository | Pastas no Room; migra o JSON legado das prefs |
| GridRepository | Layout da grade por orientação, em JSON na tabela `home_layouts`; `suspend load()` importa as preferências antigas e lê para a memória (`HomeLayoutMemory`), de onde saem as leituras síncronas; gravar muda a memória na hora e vai para a fila única `HomeWriteQueue`; `replaceHome` troca a home e relê. `readGridItems` devolve `Read`, `LastGood` ou `Default` e guarda o último layout bom e o JSON ilegível. Até `load()` acabar, o `GridGate` (`feature/home/grid/area/`) segura o que depende da grade e nada é gravado |
| HomeStateRepository | Grade, grupos, pastas e favoritos como uma coisa só: `apply(HomeChange)` grava numa transação, na mesma fila; `readGroups` apaga uma vez os grupos fora das duas orientações (`leftover_groups_erased` em `aureole_group_settings_prefs`) e tira da grade o grupo sem conteúdo (regra pura em `HomeGroupsPlan.kt`) |
| GridLayoutImport | Leva a grade de `aureole_grid_prefs` para `home_layouts` só se a tabela está vazia, confere e então apaga as chaves; não roda com a recuperação do banco em `Failed` |
| ClockConfigRepository | Config de relógio por item (JSON por `itemId`); `configs` é StateFlow |
| SettingsRepository | Fachada: entrega a classe de cada área (`clock`, `groups`, `widgets`, `appearance`, `wallpaper`, `drawer`, `system`, `secretGame`) e o `onboarding`; guarda `checkDefaultLauncher`, o reset de fábrica e o `systemWallpaper` que os testes trocam. Nenhuma preferência é lida dele |
| ClockSettings | Visual do relógio dos ajustes (o de todo relógio sem config própria e o de um relógio novo), `resetClockSettings`, extensões de `ClockSheetPreferences.kt` (aviso do editor, tamanho, preenchimento do cartão); `SettingsRepository.clock` |
| GroupSettings | Grupos de apps e pastas: ligados, fundo, célula, botão de pasta, posição, rótulos das pastas, favoritos legados (CSV), `consumeLegacyShowAllApps`, `isContainerTipsSeen` (`ContainerTipsPreferences.kt`); `SettingsRepository.groups` |
| WidgetSettings | Linha de widgets ligada, `consumeLegacyWidgetDotsOff`, `areSingleWidgetsMigrated`; `SettingsRepository.widgets` |
| AppearanceSettings | Tema, fonte, cor dinâmica e semente, vidro (`isHazeSupported`/`isHazeEnabled`/opacidade/nível), ícones temáticos, alça das folhas, cantos (`DEFAULT_CORNER_RADIUS_DP`), deslocamento do cabeçalho, `isAnimationsDisabled`, `migrateVividBackground`; `SettingsRepository.appearance` |
| WallpaperSettings | Foto do fundo (caminho, encaixe, ajustes), tela de bloqueio e aviso, salvar/limpar/restaurar o fundo, `prepareBlurredWallpaper`, `lockScreen` e `wallpaperStash`; `SettingsRepository.wallpaper` |
| DrawerSettings | Botão Home abre a gaveta, scrubber e "todos os apps ao arrastar", gestos de deslizar, botão de ajustes e barra de busca da gaveta; `SettingsRepository.drawer` |
| SystemSettings | Canhoto, update in-app, `lastSeenVersionCode`; `SettingsRepository.system` |
| SecretGameSettings | Recorde (`updateSecretBestScore`), `secretGamePlayed`, `secretSoundOn`; `SettingsRepository.secretGame` |
| SettingsAreaMigration | Copia uma vez as chaves de cada área de `aureole_settings_prefs` para o arquivo da área, no `AureoleApplication.onCreate`; confere a cópia, marca a área (`migrated_from_settings_prefs`) e só então apaga as chaves do arquivo antigo; idempotente |
| WidgetRepository | IDs de widgets, altura da linha, dots por stack; `cachedAvailableWidgets` em memória (`preloadAvailableWidgets`), o seletor abre nela e atualiza por trás |
| OnboardingPreferences | Progresso do onboarding (recebe `prefsProvider`; fica no arquivo antigo `aureole_settings_prefs`) |
| HomeBackupRepository | Cópias da home inteira (`core/data/backup/`): `latestBackup` (só a última: a manual/"Before restore" de `db-backup/latest/` ou a de antes da atualização, a mais nova), `backUpNow`, `restore` (copia antes a home em uso como "Before restore"; se falhar no meio, volta essa cópia), `export`/`import` de `.aureole` (`Uri` de `CreateDocument`/`OpenDocument` ou stream; importada fica em `db-backup/imported/` até restaurar); `onRestored` recarrega o `ClockConfigRepository` e marca `AppDatabase.markRestored` (aviso da home) |
| ReleaseNotesRepository | `object` com a estrutura das notas de versão (`ReleaseNotesData*.kt`); os textos ficam em `strings.xml` (`release_notes_<versao>_…`, só as versões 0.9). Nota nova = string en (`values/`) + pt (`values-pt-rBR/`) e entrada no `ReleaseNotesData*.kt`. "(Atual)" vem da versão instalada |
| WallpaperUndoStash, LockScreenWallpaper, SystemWallpaper | Desfazer de wallpaper, wallpaper da tela de bloqueio, interface sobre `WallpaperManager` |
- Auxiliares: `AppsListMigration`, `ClockConfigMigration`, `ContainerItemMapper`.
- Fluxo de preferência: o ViewModel lê o repositório e põe no UiState (não há Flow direto da pref).

## Room (`core/data/db/`)
- `AppDatabase`: version 10, `exportSchema = true`, arquivo `aureole_app_database.db`, `RoomConverters`. Schemas em `app/schemas/` (`3.json` a `10.json`).
- Entities: `AppInfoEntity`, `HomeLayoutEntity`, `FavoriteContainerEntity`, `ContainerFavoriteItemEntity` (em db/); `ContainerEntity`, `ContainerItemEntity`, `FolderEntity`, `FolderItemEntity` (em `core/data/model/`).
- Tabelas: `app_info`, `containers`, `container_items`, `favorite_containers`, `container_favorite_items`, `folders`, `folder_items`, `home_layouts` (chave `orientation`: PORTRAIT/LANDSCAPE; `items_json`, `last_good_json`, `unreadable_json`; `items_json` nulo = nunca salva, `[]` = vazia de propósito).
- DAOs: `AppInfoDao`, `ContainerDao`, `FavoriteContainerDao`, `FolderDao`, `HomeLayoutDao`.
| Migration (`AppDatabaseMigrations.kt`) | Muda |
|---|---|
| 2→3 | `container_items` ganha `quick_button_id` e `quick_button_json` |
| 3→4 | `folders` ganha `icon_type` (padrão 'ICON') e `emoji` |
| 4→5 | `containers` ganha `background_color_ref`, `item_color_ref` (`ThemeColorRef` JSON, nulo = "Nenhuma") e `item_spacing` (padrão 'NORMAL', `ContainerItemSpacing`); o switch antigo vira cor por `migratedContainerColors` (`core/data/model/ContainerColors.kt`: `CONTAINER_BACKGROUND_THEME_REF` = SURFACE, `CONTAINER_ITEM_THEME_REF` = VARIANT). `is_background_enabled` segue gravado = fundo não nulo |
| 5→6 | `containers` ganha `background_fill` (padrão 'LAUNCHER') |
| 6→7 | `containers` ganha `item_fill` (padrão 'LAUNCHER') |
| 7→8 | `folders` ganha `widget_ids` (padrão ''): host ids dos widgets da pasta, em ordem, separados por vírgula (`encodeWidgetIds`/`parseWidgetIds` em `core/data/model/FolderWidgetIds.kt`; `AppFolder.widgetIds`). Gravado à parte (`FolderDao.updateFolderLayout` com `FolderLayoutUpdate`); `ContainerRepository.saveContainer` mantém os gravados, então uma cópia antiga da pasta não os apaga |
| 8→9 | `folders` ganha `opens_expanded` (padrão 1, `AppFolder.opensExpanded`): como a pasta abre (Expanded = popup grande no centro, Popup = lista ao lado), separado de `display_as_grid` (só o visual fechado). Migra de `display_as_grid OR containers.is_grid_folder_enabled` do grupo; o popup lê só a pasta |
| 9→10 | Cria `home_layouts`, sem dados (quem os traz é o `GridLayoutImport`) |
- Sem 1→2: só a version 1 cai em `fallbackToDestructiveMigrationFrom(dropAllTables = true, 1)`; as demais nunca apagam o banco. Se uma migração falha, `DatabaseOpenGuard` restaura da cópia feita antes (ver `core/data/backup/` abaixo). Toda version nova exige `Migration`, schema exportado e teste do passo (`agents/aureole_testing.md` §7).

## Preferências (constantes `KEY_*` no `companion object` de cada repositório)
| Arquivo de prefs | Dono | Chaves (resumo) |
|---|---|---|
| aureole_appearance_settings_prefs | AppearanceSettings | use_wallpaper_colors, manual_seed_color, selected_theme, selected_font, haze_enabled/opacity/blur_level, corner_radius_dp, use_themed_app_icons, hide_sheet_handle, header_offset_percent, animations_disabled, vivid_background_migrated, migrated_from_settings_prefs |
| aureole_wallpaper_settings_prefs | WallpaperSettings | is_custom_wallpaper_set, custom_wallpaper_path, wallpaper_scale_type, wallpaper_adjustments (JSON), apply_to_lock_screen, lock_screen_notice_seen, migrated_from_settings_prefs |
| aureole_drawer_settings_prefs | DrawerSettings | home_opens_all_apps, disable_alphabet_scrubber, all_apps_while_scrubbing, swipe_down_notifications, swipe_up_all_apps (padrão false; quem já salvou mantém o valor; deslizar para baixo abre as notificações, para cima puxa a gaveta), show_settings_button_in_all_apps, settings_button_position, show_search_bar_in_all_apps, search_icon_position, migrated_from_settings_prefs |
| aureole_system_settings_prefs | SystemSettings | left_handed_mode, in_app_update_enabled, last_seen_version_code, migrated_from_settings_prefs |
| aureole_secret_game_settings_prefs | SecretGameSettings | secret_game_best_score, secret_game_played (padrão: recorde > 0), secret_game_sound_on (padrão true), migrated_from_settings_prefs |
| aureole_clock_settings_prefs | ClockSettings | clock_* (style = chave de `ClockLayout`, message, custom_greeting, alignment, font_family (chave do catálogo ou `Launcher`; antiga migra na leitura), font_bold, text_size, card_fill, time/date_format, text_color, text_color_ref, background_color, background_color_ref; sem cartão = ref nula; `clock_background_enabled` só é lido uma vez por `migrateClockCard` e apagado), clock_save_hint_dismissed ("Entendi" do aviso da sheet do relógio), migrated_from_settings_prefs |
| aureole_group_settings_prefs | GroupSettings | container_enabled, container_background_enabled, container_expand_cell, show_container_add_folder_button, container_position, show_folder_labels, favorite_apps (CSV), show_all_apps_on_home (legado, apagado ao ler), container_tips_seen (dicas do primeiro grupo vistas/puladas; `GroupsUiState.isContainerTipsSeen`), migrated_from_settings_prefs |
| aureole_widget_settings_prefs | WidgetSettings | widget_row_enabled, show_widget_dots (legado, apagado ao ler), single_widgets_migrated (widget de um item vira grupo "Widgets" uma vez), migrated_from_settings_prefs |
| aureole_settings_prefs | OnboardingPreferences | onboarding_stage, onboarding_completed_steps/tasks, onboarding_skipped_tasks (CSV), onboarding_checklist_collapsed, onboarding_applied_preset (nome do `LayoutPreset`, ausente = nenhum). `CHOOSE_PALETTE`/`CHOOSE_FONT` antigos viram `CHOOSE_VISUAL` na leitura (`migrateOnboardingTasks`, `core/data/model/OnboardingTaskMigration.kt`) |
| aureole_grid_prefs | legado (lido pelo `GridLayoutImport` e por restaurar cópia com version < 10) | grid_items_json, grid_items_portrait_json, grid_items_landscape_json, grid_items_portrait_last_good_json / grid_items_landscape_last_good_json, grid_items_portrait_unreadable_json / grid_items_landscape_unreadable_json; apagadas depois de importadas |
| aureole_prefs | WidgetRepository | top_widget_ids_list, widget_ids_stack_<id> (`dropStack` apaga a pilha e os pontos de um grupo removido), widget_row_height, widget_dots_stack_<key> |
| aureole_clock_prefs | ClockConfigRepository | clock_config_<itemId> (JSON; `style` = chave de `ClockLayout`, `message`; estilo antigo lido por `withMigratedLayout`; `fontFamily` + `isFontBold`, fonte antiga lida por `withMigratedFont`; `textSize` (chave de `ClockTextSize`, sem o campo ou desconhecida = MEDIUM); `isBackgroundEnabled` antigo vira `backgroundColorRef` por `withMigratedCard` (`core/data/model/ClockCardMigration.kt`) e não é mais escrito), migrated_from_globals |
| aureole_folders_prefs | FolderRepository | folders_list (legado, removido após migrar) |
- `performFactoryReset` chama `LocalDataWiper` (`core/data/LocalDataWiper.kt`, single no Koin; banco e liberação do host entram como funções, o teste troca) e reinicia o processo. O Reset zera todo arquivo de prefs da lista `prefsFileNames` (nomes vindos dos `PREFS_NAME` dos repositórios, de `SettingsAreaMigration.areaPrefsNames` e de `PreferencesSnapshot.homePrefsFiles`, as mesmas que a cópia da home guarda, mais o arquivo padrão do app), apaga os dois bancos (`aureole_app_database.db`, `aureole_folders.db`; `clearAllTables` e `deleteDatabase`), o cache, a foto do fundo e o blur, o desfazer de wallpaper, `wallpaper_blur.key`, `restore-pending`, `restore-running` e `db-backup/imported/`, e libera no sistema os ids do host de widgets 1024 (`deleteHost`). Fica o resto de `filesDir/db-backup/` (inclusive `latest/` e `before-update/`), para "Backup & restore" ainda ter o que restaurar. Falha num item é logada e os outros seguem. **Preferência nova entra na lista do wiper** (o `LocalDataWiperTest` cobra, inclusive arquivo de prefs fora da lista). As regras de backup (`backup_rules.xml`, `data_extraction_rules.xml`) excluem os arquivos das áreas como o antigo.
- Ids de widgets: tirar widget ou grupo (home, pasta, grupo rolável) devolve os ids ao sistema quando o "Desfazer" acaba (até lá ficam em `widgetIdsAwaitingUndo`); ids citados em `latest`, `before-update` e `imported` nunca são apagados (cópia ilegível segura todos); ao abrir, `releaseOrphanWidgetIds` (ao ler os widgets) e `releaseStrayWidgets` (uma vez por processo, também apaga listas e pontos de grupos que nenhum layout tem) liberam os ids que nenhum lugar usa.

## Koin (`di/AppModule.kt`, módulo único `appModule`)
| Tipo | O que registra |
|---|---|
| single | `AppDatabase`, os DAOs e `IconCache`; App, Widget, Settings, Folder, FavoriteContainer, Container, Grid, ClockConfig, HomeState repositories; `HomeWriteQueue`; uma classe por área (`ClockSettings`, `GroupSettings`, `WidgetSettings`, `AppearanceSettings`, `WallpaperSettings`, `DrawerSettings`, `SystemSettings`, `SecretGameSettings`), cada uma vinda de `SettingsRepository` (as classes se criam por dentro dele, junto com a migração); `DefaultTelemetryLogger` (bind `TelemetryLogger`), `SpkiPinValidator`, `ApiClient` |
| factory | `HomeRepositories` (agrupa os 8 repositórios e as classes de cada área, todas pedidas ao Koin), `UndoController` |
| viewModel | `HomeViewModel`, `SettingsViewModel`, `WidgetPickerViewModel` |
- `AureoleApplication.onCreate` chama `startKoin` (se `GlobalContext` nulo), configura Crashlytics (coleta off em DEBUG) e Timber: `DebugTree` em DEBUG e `util/WarnLogTree` (só warning e error no logcat) em release.

## Lifecycle observers (`core/lifecycle/`)
| Arquivo | O que faz | Registrado em |
|---|---|---|
| MainLifecycleObserver | onStart: orientação; onResume: recarrega settings/apps/grid, onboarding, release notes; onPause: `onHomeHidden` | MainActivity |
| UpdateLifecycleObserver | Listener de install state, checa update in-app no onResume | MainActivity |
| WidgetLifecycleObserver | `appWidgetHost.startListening/stopListening` | MainActivity |
| SettingsLifecycleObserver | onResume: `checkDefaultLauncher` e `loadSettings` | SettingsActivity |
| MotionLifecycleObserver | onCreate/onStart: relê a escala de animação do sistema (`AppMotion`) | MainActivity, SettingsActivity |
- `OrientationChange.kt` (`OrientationSync`) não é observer. `SecretGameOverlay.kt` registra outro observer.

## Outros
| Onde | O que |
|---|---|
| core/data/receiver/PackageReceiver | Receiver (manifest) de PACKAGE_ADDED/REMOVED/CHANGED/REPLACED; chama `syncPackage`/`removePackage` |
| core/data/cache/IconCache | LruCache de 100 + PNG em `cacheDir`; é a `ThemedGlyphSource` dos apps: o glifo temático de cada um fica em `ThemedGlyphStore` (`cache/ThemedGlyphStore.kt`, `<pacote>.glyph5.png` + memória), desenhado uma vez do ícone do sistema por `ThemedGlyphRenderer`; regra pura em `core/data/model/ThemedGlyph.kt` (o que se destaca do fundo, placa descontada, segundo tom) com `GlyphPalette`, `GlyphCut` e `GlyphTones` |
| core/image/ | `BlurredWallpaperCache`, `StackBlur`, `WallpaperPreviewBlur`, `PreviewBlurMath`, `WallpaperRenderer` |
| core/network/ | `ApiClient` (TLS pinning), `SpkiPinValidator`, `model/TlsPinConfig.kt` |
| core/data/backup/ | Cópia da home antes de migrar (`HomeBackupStore`, `filesDir/db-backup/before-update/`: banco + `-wal`/`-shm`, `preferences.json` de `PreferencesSnapshot`, `wallpaper.jpg`, `manifest.json` de `HomeBackupManifest`; só a última). `DatabaseOpenGuard` abre o `AppDatabase`: copia quando o arquivo está numa version mais antiga, força a migração e, se falhar, abre um banco novo e traz as linhas coluna a coluna (`DatabaseRowRestorer`). Estado em `AppDatabase.recovery` (`DatabaseRecoveryState`: Unchanged, Restored, Failed); `AppDatabase.retryRestore`/`startFresh`; restauração que falhou repete na próxima abertura (`restore-pending`). `HomeBackupStore` tem vagas (`before-update`, `latest`, `imported`) e grava em duas etapas (`stage`/`commitStaged`). `HomeRestorer` põe a cópia de volta: banco (migrado numa base temporária; se falhar, coluna a coluna), preferências (`PreferencesSnapshot.write`, mantendo `last_seen_version_code`), foto e widgets sem provider fora (`withBoundWidgetsOnly`). `HomeBackupArchive`: o zip `.aureole` (só nomes conhecidos, até 256 MB); `exportFileName` = `aureole-backup-AAAA-MM-DD.aureole`. Restaurar troca grade, grupos, pastas e favoritos numa transação (cópia com version < 10: grade lida do `preferences.json`). Marca `db-backup/restore-running` (`HomeRestoreMarker`, etapas `restoring`/`applied`; separada de `restore-pending`): se o app morrer no meio, `finishInterruptedRestore` (`HomeRestoreRun`, no início do `AureoleApplication`) refaz a mesma cópia ou volta a de antes; com a marca, `isRestorePending` segura a limpeza de widgets |
| core/telemetry/TelemetryLogger | Interface + `DefaultTelemetryLogger`; `logDatabaseRecovery` manda non-fatal (`DatabaseRecoveryException`) só com versions e tipo do erro |
| core/search/SearchRanking | `normalizeForSearch`, `rankByQuery` |
| core/coroutines/LatestJobRunner | Mantém só o job mais recente |
| core/undo/UndoController | Ver `componentes.md` |
| core/launch/AppLauncher | Ponto único para abrir app, atalho do app, assistente e atalho do sistema (`AndroidLaunchSystem`, `LaunchModels.kt`); trata intent nulo, `ActivityNotFoundException` e `SecurityException` e devolve `Opened`, `Uninstalled` ou `Failed`; quem chama mostra o aviso (`LaunchNotice`) |
| core/save/SaveOrOfferRetry | `saveOrOfferRetry`: grava e só então atualiza a tela; recusa vira non-fatal e aviso com "Try again" |
