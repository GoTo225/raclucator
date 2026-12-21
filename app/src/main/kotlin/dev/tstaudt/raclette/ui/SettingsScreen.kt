package dev.tstaudt.raclette.ui

import androidx.activity.compose.BackHandler
import androidx.annotation.StringRes
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.core.os.LocaleListCompat
import dev.tstaudt.raclette.R
import dev.tstaudt.raclette.model.Formula
import dev.tstaudt.raclette.model.Portion

private enum class Language(val tag: String, @StringRes val label: Int) {
    German("de", R.string.german),
    English("en", R.string.english),
}

/** The language, and how much everybody eats. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun SettingsScreen(formula: Formula, onChange: (Formula) -> Unit, onClose: () -> Unit) {
    BackHandler(onBack = onClose)
    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.surface) {
        Column(
            Modifier.windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal)),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(
                Modifier.widthIn(max = 640.dp).fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                FilledTonalIconButton(
                    onClick = onClose,
                    shapes = IconButtonDefaults.shapes(),
                    modifier = Modifier.size(56.dp),
                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainer,
                        contentColor = MaterialTheme.colorScheme.onSurface,
                    ),
                ) { Icon(painterResource(R.drawable.ic_back), contentDescription = stringResource(R.string.back)) }
                Text(stringResource(R.string.settings), Modifier.semantics { heading() }, style = MaterialTheme.typography.headlineLarge)
            }
            Column(
                Modifier.verticalScroll(rememberScrollState()).widthIn(max = 640.dp).padding(horizontal = 16.dp).padding(bottom = 24.dp).navigationBarsPadding(),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Heading(R.string.language)
                val german = LocalConfiguration.current.locales[0].language == "de"
                ChoiceButtons(Language.entries, if (german) Language.German else Language.English, { it.label }) {
                    AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(it.tag))
                }

                val width = 72.dp * LocalDensity.current.fontScale.coerceIn(1f, 1.4f)
                Heading(R.string.amounts, R.string.amounts_note)
                Portion.entries.forEachIndexed { i, portion ->
                    val note = when (portion) {
                        Portion.Meat -> R.string.portion_meat_note
                        Portion.Tofu -> R.string.portion_tofu_note
                        Portion.Eggs -> R.string.portion_eggs_note
                        else -> null
                    }
                    Counter(
                        stringResource(portion.label), note?.let { stringResource(it) }, formula.grams(portion), Formula.GRAMS,
                        groupShape(i, Portion.entries.size), Formula.STEP, width, { stringResource(R.string.grams, it) },
                    ) { onChange(formula.with(portion, it)) }
                }

                Heading(R.string.portions, R.string.portion_percent_note)
                Counter(
                    stringResource(R.string.portion_child), null, formula.childPercent, Formula.CHILD,
                    groupShape(0, 2), Formula.STEP, width, { stringResource(R.string.percent, it) },
                ) { onChange(formula.withChildren(it)) }
                Counter(
                    stringResource(R.string.portion_hungry), null, formula.hungryPercent, Formula.HUNGRY,
                    groupShape(1, 2), Formula.STEP, width, { stringResource(R.string.percent, it) },
                ) { onChange(formula.withHungry(it)) }

                FilledTonalButton(
                    onClick = { onChange(Formula()) },
                    shapes = ButtonDefaults.shapes(),
                    modifier = Modifier.fillMaxWidth().padding(top = 16.dp).heightIn(min = 56.dp),
                    enabled = formula != Formula(),
                ) { Text(stringResource(R.string.reset_formula)) }
            }
        }
    }
}

@Composable
private fun Heading(@StringRes title: Int, @StringRes note: Int? = null) = Column(Modifier.padding(start = 4.dp, top = 16.dp, bottom = 4.dp)) {
    Text(stringResource(title), Modifier.semantics { heading() }, style = MaterialTheme.typography.titleLarge)
    if (note != null) Text(stringResource(note), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
}

private fun groupShape(i: Int, count: Int): RoundedCornerShape {
    val top = if (i == 0) 28.dp else 8.dp
    val bottom = if (i == count - 1) 28.dp else 8.dp
    return RoundedCornerShape(top, top, bottom, bottom)
}
