package dev.daji.designkit

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerDefaults.flingBehavior
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.stringResource
import dev.daji.designkit.catalog.CatalogDetailContent
import dev.daji.designkit.catalog.CatalogPagerScreen
import dev.daji.designkit.catalog.dkCatalogEntry
import dev.daji.designkit.core.theme.DkTheme
import dev.daji.designkit.navigation.DkRoute
import dev.daji.designkit.navigation.DkScrollPositions
import dev.daji.designkit.navigation.DkScrollPositionsSaver
import dev.daji.designkit.navigation.rememberDkNavigator
import dev.daji.designkit.screens.AboutScreen
import dev.daji.designkit.screens.HomeScreen
import dev.daji.designkit.screens.Sample
import dev.daji.designkit.screens.SampleContent
import dev.daji.designkit.screens.SearchExample
import dev.daji.designkit.screens.SettingsScreen
import dev.daji.designkit.screens.TokensContent
import dev.daji.designkit.state.Appearance
import dev.daji.designkit.state.ChangeAppearance
import dev.daji.designkit.ui.DkBottomBar
import dev.daji.designkit.ui.DkCard
import dev.daji.designkit.ui.DkChromeState
import dev.daji.designkit.ui.DkEmptyState
import dev.daji.designkit.ui.DkIconButton
import dev.daji.designkit.ui.DkIcons
import dev.daji.designkit.ui.DkLayout
import dev.daji.designkit.ui.DkMotion
import dev.daji.designkit.ui.DkNavItem
import dev.daji.designkit.ui.DkNavigationRail
import dev.daji.designkit.ui.DkScreen
import dev.daji.designkit.ui.LocalDkBackdrop
import dev.daji.designkit.ui.LocalDkBottomBarVisible
import dev.daji.designkit.ui.dkColors
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.blur.rememberLayerBackdrop
import top.yukonga.miuix.kmp.material.isRuntimeShaderSupported
import top.yukonga.miuix.kmp.utils.PagerNavigationSpringSpec

private enum class Tab(val route: DkRoute, val title: Int, val label: Int) {
    Home(DkRoute.Home, R.string.title_home, R.string.nav_home),
    Catalog(DkRoute.Catalog, R.string.title_catalog, R.string.nav_catalog),
    Settings(DkRoute.Settings, R.string.title_settings, R.string.nav_settings),
    About(DkRoute.About, R.string.title_about, R.string.nav_about);

    val icon get() = when (this) {
        Home -> DkIcons.home
        Catalog -> DkIcons.catalog
        Settings -> DkIcons.settings
        About -> DkIcons.about
    }
}

private val TabRoutes = Tab.entries.map { it.route }

@Composable
internal fun DesignKitApp(appearance: Appearance, languageTag: String, change: ChangeAppearance) {
    val config = appearance.config(isSystemInDarkTheme())
    val glass = appearance.glass
    val width = with(LocalDensity.current) { LocalWindowInfo.current.containerSize.width.toDp() }
    val rail = width >= DkLayout.railBreakpoint
    val expanded = width >= DkLayout.splitBreakpoint

    val navigator = rememberDkNavigator()
    val pagerState = rememberPagerState(pageCount = { TabRoutes.size })
    val scope = rememberCoroutineScope()
    val rootState = rememberSaveableStateHolder()
    val catalogQuery = rememberSaveable { mutableStateOf("") }
    var requestedTab by remember { mutableStateOf<Int?>(null) }
    // Only the active page controls the visible dock, even during a fling on an adjacent page.
    val tabChrome = remember { TabRoutes.map { DkChromeState() } }
    val chromeState = tabChrome[pagerState.currentPage]
    val scrollPositions = rememberSaveable(saver = DkScrollPositionsSaver) {
        DkScrollPositions()
    }
    val backdrop = if (!rail && glass && isRuntimeShaderSupported()) rememberLayerBackdrop() else null

    // A settled swipe updates the navigation root; selecting a tab animates the pager and lets the
    // settle effect update the root, so the back stack never grows for tab switches.
    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.settledPage }.collect { page ->
            val route = TabRoutes[page]
            if (!navigator.canGoBack && navigator.root != route) navigator.selectTab(route)
            tabChrome[page].bottomBarVisible = true
        }
    }

    fun goToTab(index: Int) {
        if (requestedTab == index || (pagerState.settledPage == index && !pagerState.isScrollInProgress)) return
        requestedTab = index
        tabChrome[index].bottomBarVisible = true
        chromeState.bottomBarVisible = true
        scope.launch {
            try {
                if (appearance.reducedMotion) pagerState.scrollToPage(index)
                else pagerState.animateScrollToPage(index, animationSpec = PagerNavigationSpringSpec)
            } finally {
                if (requestedTab == index) requestedTab = null
            }
        }
    }

    BackHandler(enabled = navigator.canGoBack || pagerState.currentPage != 0) {
        if (navigator.canGoBack) {
            chromeState.bottomBarVisible = true
            navigator.pop()
        } else goToTab(0)
    }

    DkTheme(uiMode = appearance.style, config = config) {
        val colors = dkColors()
        val navItems = Tab.entries.map { DkNavItem(stringResource(it.label), it.icon) }
        val detail = navigator.current.takeIf { navigator.canGoBack }
        val split = expanded && detail is DkRoute.Component
        fun closeDetail() {
            chromeState.bottomBarVisible = true
            navigator.pop()
        }
        Row(Modifier.fillMaxSize().background(colors.background)) {
            if (rail) DkNavigationRail(
                items = navItems,
                selectedIndex = requestedTab ?: pagerState.currentPage,
                onSelect = { index ->
                    if (navigator.canGoBack) closeDetail()
                    goToTab(index)
                },
            )
            AnimatedContent(
                targetState = if (split) null else detail,
                transitionSpec = {
                    if (appearance.reducedMotion) return@AnimatedContent EnterTransition.None togetherWith ExitTransition.None
                    val forward = targetState != null
                    val direction = if (forward) AnimatedContentTransitionScope.SlideDirection.Start
                        else AnimatedContentTransitionScope.SlideDirection.End
                    val enter = slideIntoContainer(direction, tween(DkMotion.Medium)) {
                        if (forward) it / 4 else it / 10
                    } + fadeIn(tween(200))
                    val exit = slideOutOfContainer(direction, tween(DkMotion.Medium)) {
                        if (forward) it / 10 else it / 4
                    } + fadeOut(tween(DkMotion.Short))
                    enter togetherWith exit
                },
                modifier = Modifier.weight(if (split) 0.85f else 1f).fillMaxHeight(),
                label = "DesignKit detail",
            ) { screen ->
                if (screen != null) {
                    SecondaryPage(
                        route = screen,
                        scrollPositions = scrollPositions,
                        onBack = ::closeDetail,
                    )
                } else {
                    rootState.SaveableStateProvider("tabs") {
                        Box(Modifier.fillMaxSize()) {
                            HorizontalPager(
                                state = pagerState,
                                userScrollEnabled = !split,
                                flingBehavior = flingBehavior(
                                    state = pagerState,
                                    snapAnimationSpec = PagerNavigationSpringSpec,
                                ),
                                modifier = Modifier.fillMaxSize()
                                    .then(if (backdrop != null) Modifier.layerBackdrop(backdrop) else Modifier)
                                    .background(colors.background),
                                key = { TabRoutes[it].key },
                            ) { page ->
                                TabPage(
                                    tab = Tab.entries[page],
                                    scrollPositions = scrollPositions,
                                    chromeState = tabChrome[page].takeUnless { rail },
                                    catalogQuery = catalogQuery,
                                    appearance = appearance,
                                    change = change,
                                    languageTag = languageTag,
                                    onOpenCatalog = { goToTab(Tab.Catalog.ordinal) },
                                    onOpenSettings = { goToTab(Tab.Settings.ordinal) },
                                    onOpenComponent = { navigator.showDetail(DkRoute.Component(it)) },
                                    onExample = { navigator.showDetail(DkRoute.Example(it)) },
                                    onTokens = { navigator.showDetail(DkRoute.Tokens) },
                                    onOpenAbout = { navigator.showDetail(DkRoute.About) },
                                )
                            }

                            if (!rail) CompositionLocalProvider(
                                LocalDkBackdrop provides backdrop,
                                LocalDkBottomBarVisible provides (chromeState.bottomBarVisible && !WindowInsets.isImeVisible),
                            ) {
                                PagerDock(
                                    pagerState, requestedTab, navItems, ::goToTab, glass,
                                    Modifier.align(Alignment.BottomCenter),
                                )
                            }
                        }
                    }
                }
            }
            if (split) {
                Box(Modifier.weight(1.15f).fillMaxHeight()) {
                    androidx.compose.runtime.key(detail.key) {
                        SecondaryPage(detail, scrollPositions, ::closeDetail)
                    }
                }
            }
        }
    }
}

// Only this small scope reads the fractional position on every swipe frame.
// A tap animates directly to its destination, skipping intermediate tab selections.
@Composable
private fun PagerDock(
    pager: PagerState,
    requested: Int?,
    items: List<DkNavItem>,
    onSelect: (Int) -> Unit,
    glass: Boolean,
    modifier: Modifier,
) {
    DkBottomBar(
        items = items,
        selectedIndex = requested ?: pager.currentPage,
        pageOffset = requested?.toFloat() ?: (pager.currentPage + pager.currentPageOffsetFraction),
        onSelect = onSelect,
        glass = glass,
        modifier = modifier,
    )
}

@Composable
private fun TabPage(
    tab: Tab,
    scrollPositions: DkScrollPositions,
    chromeState: DkChromeState?,
    catalogQuery: MutableState<String>,
    appearance: Appearance,
    change: ChangeAppearance,
    languageTag: String,
    onOpenCatalog: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenComponent: (String) -> Unit,
    onOpenAbout: () -> Unit,
    onExample: (String) -> Unit,
    onTokens: () -> Unit,
) {
    val route = tab.route
    val title = stringResource(tab.title)
    val listState = rememberRouteListState(route.key, scrollPositions)

    if (route == DkRoute.Catalog) {
        CatalogPagerScreen(
            title = title,
            subtitle = "",
            query = catalogQuery.value,
            onQueryChange = { catalogQuery.value = it },
            listState = listState,
            chromeState = chromeState,
            onOpenComponent = onOpenComponent,
        )
        return
    }

    DkScreen(
        title = title,
        listState = listState,
        chromeState = chromeState,
        actions = if (route == DkRoute.Home) {
            {
                DkIconButton(
                    imageVector = DkIcons.palette,
                    contentDescription = stringResource(R.string.row_theme_title),
                    onClick = onOpenSettings,
                    tint = dkColors().onBackground,
                )
            }
        } else null,
    ) {
        when (route) {
            DkRoute.Home -> HomeScreen(appearance, change, onOpenCatalog, onOpenSettings, onExample)
            DkRoute.Settings -> SettingsScreen(appearance, change, languageTag, onOpenAbout, onTokens)
            else -> AboutScreen()
        }
    }
}

@Composable
private fun SecondaryPage(
    route: DkRoute,
    scrollPositions: DkScrollPositions,
    onBack: () -> Unit,
) {
    val sample = Sample.entries.find { it.name == (route as? DkRoute.Example)?.id }
    val component = (route as? DkRoute.Component)?.let { dkCatalogEntry(it.id) }
    val title = when (route) {
        DkRoute.Tokens -> stringResource(R.string.settings_section_tokens)
        is DkRoute.Example -> stringResource(sample?.title ?: R.string.examples)
        DkRoute.About -> stringResource(R.string.title_about)
        is DkRoute.Component -> component?.name ?: stringResource(R.string.title_component)
        else -> stringResource(R.string.title_component)
    }
    val listState = rememberRouteListState("detail:${route.key}", scrollPositions)
    if (sample == Sample.Search) {
        SearchExample(title, stringResource(R.string.back), listState, onBack)
        return
    }

    DkScreen(
        title = title,
        onBack = onBack,
        backContentDescription = stringResource(R.string.back),
        listState = listState,
    ) {
        when (route) {
            DkRoute.Tokens -> TokensContent()
            is DkRoute.Example -> SampleContent(sample ?: Sample.Detail)
            DkRoute.About -> AboutScreen()
            is DkRoute.Component -> if (component != null) {
                CatalogDetailContent(component)
            } else {
                DkCard {
                    DkEmptyState(
                        title = stringResource(R.string.component_not_found),
                        description = stringResource(R.string.component_not_found_desc),
                        icon = DkIcons.search,
                    )
                }
            }

            else -> Unit
        }
    }
}

@Composable
private fun rememberRouteListState(
    key: String,
    positions: DkScrollPositions,
): LazyListState {
    val saved = positions[key]
    val listState = remember(key) {
        LazyListState(
            firstVisibleItemIndex = saved?.first ?: 0,
            firstVisibleItemScrollOffset = saved?.second ?: 0,
        )
    }
    LaunchedEffect(key, listState) {
        snapshotFlow {
            listState.firstVisibleItemIndex to listState.firstVisibleItemScrollOffset
        }.collect { position -> positions[key] = position }
    }
    DisposableEffect(key, listState) {
        onDispose {
            positions[key] =
                listState.firstVisibleItemIndex to listState.firstVisibleItemScrollOffset
        }
    }
    return listState
}
