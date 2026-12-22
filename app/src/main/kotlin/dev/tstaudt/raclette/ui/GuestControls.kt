package dev.tstaudt.raclette.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.tstaudt.raclette.R
import dev.tstaudt.raclette.model.RaclettePlan

@Composable
fun GuestControls(plan: RaclettePlan, update: PlanUpdate) = Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
    Counter(
        stringResource(R.string.adults), stringResource(R.string.adults_note), plan.adults, 1..RaclettePlan.MAX_PEOPLE - plan.children,
        RoundedCornerShape(28.dp, 28.dp, 8.dp, 8.dp),
    ) { n -> update { it.withGuests(adults = n) } }
    Counter(
        stringResource(R.string.children), if (plan.formula.childPercent == 50) stringResource(R.string.children_note) else stringResource(R.string.percent_portion, plan.formula.childPercent), plan.children, 0..RaclettePlan.MAX_PEOPLE - plan.adults,
        RoundedCornerShape(8.dp),
    ) { n -> update { it.withGuests(children = n) } }
    Counter(
        stringResource(R.string.vegetarians), stringResource(R.string.vegetarians_note), plan.vegetarians, 0..plan.people,
        RoundedCornerShape(8.dp),
    ) { n -> update { it.withGuests(vegetarians = n) } }
    Counter(
        stringResource(R.string.hungry), if (plan.formula.hungryPercent == 150) stringResource(R.string.hungry_note) else stringResource(R.string.hungry_percent, plan.formula.hungryPercent), plan.hungry, 0..plan.adults,
        RoundedCornerShape(8.dp, 8.dp, 28.dp, 28.dp),
    ) { n -> update { it.withGuests(hungry = n) } }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun Counter(
    label: String,
    note: String?,
    value: Int,
    range: IntRange,
    shape: Shape,
    step: Int = 1,
    width: Dp = 38.dp,
    text: @Composable (Int) -> String = { "$it" },
    onChange: (Int) -> Unit,
) {
    val fewer = stringResource(R.string.fewer, label)
    val more = stringResource(R.string.more, label)
    Surface(shape = shape, color = MaterialTheme.colorScheme.surfaceContainer) {
        Row(
            Modifier.heightIn(min = 68.dp).padding(start = 20.dp, end = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(label, style = MaterialTheme.typography.titleMedium)
                if (note != null) Text(note, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            FilledIconButton(
                onClick = { onChange((value - step).coerceAtLeast(range.first)) },
                shapes = IconButtonDefaults.shapes(),
                enabled = value > range.first,
                modifier = Modifier.size(48.dp).semantics { contentDescription = fewer },
                colors = IconButtonDefaults.filledIconButtonColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                ),
            ) { Text("−", fontSize = 26.sp) }
            val motion = MaterialTheme.motionScheme
            AnimatedContent(
                targetState = value,
                transitionSpec = {
                    val up = if (targetState > initialState) 1 else -1
                    slideInVertically(motion.fastSpatialSpec()) { it * up } togetherWith slideOutVertically(motion.fastSpatialSpec()) { -it * up }
                },
                label = "count",
            ) { Text(text(it), Modifier.widthIn(min = width), textAlign = TextAlign.Center, maxLines = 1, style = if (step == 1) MaterialTheme.typography.headlineMedium else MaterialTheme.typography.titleLarge) }
            FilledIconButton(
                onClick = { onChange((value + step).coerceAtMost(range.last)) },
                shapes = IconButtonDefaults.shapes(),
                enabled = value < range.last,
                modifier = Modifier.size(48.dp).semantics { contentDescription = more },
            ) { Text("+", fontSize = 26.sp) }
        }
    }
}
