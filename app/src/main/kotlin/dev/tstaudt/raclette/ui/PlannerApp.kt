package dev.tstaudt.raclette.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.BottomSheetScaffold
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberBottomSheetScaffoldState
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.tstaudt.raclette.R
import dev.tstaudt.raclette.model.Food
import dev.tstaudt.raclette.model.RaclettePlan
import dev.tstaudt.raclette.ui.art.AdultPlate
import dev.tstaudt.raclette.ui.art.ChildPlate
import dev.tstaudt.raclette.ui.art.VegetarianPlate
import kotlinx.coroutines.launch

typealias PlanUpdate = ((RaclettePlan) -> RaclettePlan) -> Unit

private val TopBarHeight = 72.dp
private val DragHandleHeight = 48.dp

/**
 * One screen around the pan. The guests open in a sheet from the top bar. The bar at the bottom always shows how much
 * to buy, and is the top of the shopping list: pull it up.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlannerApp(plan: RaclettePlan, update: PlanUpdate, welcomed: Boolean, onWelcomed: () -> Unit) {
    var showGuests by rememberSaveable { mutableStateOf(!welcomed) }
    // asked once when the guests become all vegetarian, not again every time their sheet closes
    var knewAboutMeat by rememberSaveable { mutableStateOf(false) }
    var showSettings by rememberSaveable { mutableStateOf(false) }
    var askAboutMeat by rememberSaveable { mutableStateOf(false) }
    val sheet = rememberBottomSheetState(
        if (plan.isShopping) SheetValue.Expanded else SheetValue.PartiallyExpanded,
        setOf(SheetValue.PartiallyExpanded, SheetValue.Expanded),
    )
    val listOpen = sheet.targetValue == SheetValue.Expanded
    val scope = rememberCoroutineScope()
    BackHandler(enabled = listOpen) { scope.launch { sheet.partialExpand() } }

    val insets = WindowInsets.safeDrawing.asPaddingValues()
    // the summary grows with the system text size, and the peeking part with it
    val summaryHeight = 56.dp * LocalDensity.current.fontScale.coerceAtLeast(1f)

    BoxWithConstraints(Modifier.fillMaxSize()) {
        val listHeight = maxHeight - insets.calculateTopPadding() - TopBarHeight
        BottomSheetScaffold(
            sheetContent = {
                ShoppingSheet(
                    plan = plan,
                    update = update,
                    open = listOpen,
                    onToggleOpen = { scope.launch { if (listOpen) sheet.partialExpand() else sheet.expand() } },
                    summaryHeight = summaryHeight,
                    height = listHeight - DragHandleHeight,
                    bottomInset = insets.calculateBottomPadding(),
                )
            },
            scaffoldState = rememberBottomSheetScaffoldState(sheet),
            sheetPeekHeight = DragHandleHeight + summaryHeight + insets.calculateBottomPadding(),
            sheetShape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
            sheetContainerColor = MaterialTheme.colorScheme.secondaryContainer,
            sheetContentColor = MaterialTheme.colorScheme.onSecondaryContainer,
            sheetDragHandle = { BottomSheetDefaults.DragHandle(color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.4f)) },
            containerColor = MaterialTheme.colorScheme.surface,
        ) { padding ->
            Column(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal))) {
                TopBar(plan, onSettings = { showSettings = true }) {
                    knewAboutMeat = plan.unwantedMeat.isNotEmpty()
                    showGuests = true
                }
                PanScreen(plan, update, covered = listOpen || showGuests || showSettings, PaddingValues(bottom = padding.calculateBottomPadding()))
            }
        }
    }
    if (showGuests) {
        GuestsSheet(plan, update, stringResource(if (listOpen) R.string.done else R.string.fill_pan)) {
            showGuests = false
            askAboutMeat = plan.unwantedMeat.isNotEmpty() && !knewAboutMeat
            onWelcomed()
        }
    }
    val motion = MaterialTheme.motionScheme
    AnimatedVisibility(
        showSettings,
        enter = slideInHorizontally(motion.defaultSpatialSpec()) { it } + fadeIn(motion.defaultEffectsSpec()),
        exit = slideOutHorizontally(motion.fastSpatialSpec()) { it } + fadeOut(motion.fastEffectsSpec()),
    ) { SettingsScreen(plan.formula, { formula -> update { it.copy(formula = formula) } }) { showSettings = false } }
    if (askAboutMeat) MeatDialog(plan.unwantedMeat, onRemove = { update { it.without(it.unwantedMeat) } }, onClose = { askAboutMeat = false })
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun MeatDialog(meat: List<Food>, onRemove: () -> Unit, onClose: () -> Unit) = AlertDialog(
    onDismissRequest = onClose,
    icon = {
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            meat.forEach { Image(painterResource(it.image), contentDescription = null, Modifier.weight(1f, fill = false).size(48.dp)) }
        }
    },
    title = { Text(stringResource(R.string.meat_title), textAlign = TextAlign.Center) },
    text = { Text(stringResource(R.string.meat_text, meat.map { stringResource(it.label) }.joinToString())) },
    confirmButton = {
        Button(onClick = { onRemove(); onClose() }, shapes = ButtonDefaults.shapes()) { Text(stringResource(R.string.meat_remove)) }
    },
    dismissButton = { TextButton(onClick = onClose, shapes = ButtonDefaults.shapes()) { Text(stringResource(R.string.meat_keep)) } },
)

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun TopBar(plan: RaclettePlan, onSettings: () -> Unit, onGuests: () -> Unit) {
    val context = LocalContext.current
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        GuestsButton(plan, Modifier.weight(1f), onGuests)
        FilledTonalIconButton(
            onClick = { context.sharePoll(plan) },
            shapes = IconButtonDefaults.shapes(),
            modifier = Modifier.size(56.dp),
            enabled = plan.picks.size > 1,
            colors = IconButtonDefaults.filledTonalIconButtonColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainer,
                contentColor = MaterialTheme.colorScheme.onSurface,
            ),
        ) { Icon(painterResource(R.drawable.ic_poll), contentDescription = stringResource(R.string.share_poll)) }
        FilledTonalIconButton(
            onClick = onSettings,
            shapes = IconButtonDefaults.shapes(),
            modifier = Modifier.size(56.dp),
            colors = IconButtonDefaults.filledTonalIconButtonColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainer,
                contentColor = MaterialTheme.colorScheme.onSurface,
            ),
        ) { Icon(painterResource(R.drawable.ic_settings), contentDescription = stringResource(R.string.settings)) }
    }
}

@Composable
private fun GuestsButton(plan: RaclettePlan, modifier: Modifier, onClick: () -> Unit) {
    val title = pluralStringResource(R.plurals.guests_count, plan.people, plan.people)
    val note =
        if (plan.vegetarians > 0) pluralStringResource(R.plurals.vegetarians_count, plan.vegetarians, plan.vegetarians)
        else if (plan.hungry > 0) stringResource(R.string.hungry_count, plan.hungry)
        else stringResource(R.string.appetite_normal_note)
    val description = stringResource(R.string.change_guests, title, note)
    Surface(onClick, modifier, shape = CircleShape, color = MaterialTheme.colorScheme.surfaceContainer) {
        Row(
            Modifier.heightIn(min = 56.dp).padding(start = 8.dp, end = 16.dp).clearAndSetSemantics { contentDescription = description },
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy((-24).dp)) {
                if (plan.vegetarians > 0) MiniPlate(VegetarianPlate, R.drawable.food_broccoli)
                if (plan.vegetarians < plan.adults) MiniPlate(AdultPlate, R.drawable.food_raclette)
                if (plan.children > 0) MiniPlate(ChildPlate, R.drawable.food_raclette)
            }
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(note, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            // very large text needs the room
            if (LocalDensity.current.fontScale < 1.3f) Icon(painterResource(R.drawable.ic_chevron_up), contentDescription = null, Modifier.rotate(180f))
        }
    }
}

@Composable
private fun MiniPlate(rim: Color, food: Int) {
    Box(Modifier.size(40.dp).background(rim, CircleShape).padding(6.dp).background(Color.White, CircleShape), contentAlignment = Alignment.Center) {
        Image(painterResource(food), contentDescription = null, Modifier.size(24.dp))
    }
}
