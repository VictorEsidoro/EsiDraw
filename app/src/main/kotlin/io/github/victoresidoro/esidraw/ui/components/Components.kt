package io.github.victoresidoro.esidraw.ui.components

import io.github.victoresidoro.esiapps.ui.designsystem.EsiSpacing
import io.github.victoresidoro.esiapps.ui.designsystem.EsiIconSize
import io.github.victoresidoro.esiapps.ui.designsystem.EsiRadius
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.style.TextAlign
import io.github.victoresidoro.esidraw.domain.model.Participant

@Composable
fun ScreenHeader(title: String, subtitle: String? = null, modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxWidth().padding(horizontal = EsiSpacing.XSmall, vertical = EsiSpacing.Small)) {
        Text(title, style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.onBackground)
        if (subtitle != null) {

        }
    }
}

/** Card branco com o ícone azul de traço fino ao lado do título. */
@Composable
fun SectionCard(
    title: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHighest),
    ) {
        Column(modifier = Modifier.padding(EsiSpacing.Large), verticalArrangement = Arrangement.spacedBy(EsiSpacing.Medium)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(EsiIconSize.Standard))
                Spacer(Modifier.width(EsiSpacing.Snug))
                Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
            }
            content()
        }
    }
}

/** Caixa colorida de aviso (erro, atenção, sucesso). */
@Composable
fun NoticeCard(
    icon: ImageVector,
    container: Color,
    content: Color,
    modifier: Modifier = Modifier,
    body: @Composable ColumnScope.() -> Unit,
) {
    Card(modifier = modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = container, contentColor = content)) {
        Row(modifier = Modifier.padding(EsiSpacing.Large), horizontalArrangement = Arrangement.spacedBy(EsiSpacing.Medium)) {
            Icon(icon, contentDescription = null, tint = content, modifier = Modifier.size(EsiIconSize.Standard))
            Column(verticalArrangement = Arrangement.spacedBy(EsiSpacing.Compact), content = body)
        }
    }
}

@Composable
fun StatusBadge(text: String, container: Color, content: Color, modifier: Modifier = Modifier) {
    Surface(shape = EsiRadius.Capsule, color = container, contentColor = content, modifier = modifier) {
        Text(
            text,
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.padding(horizontal = EsiSpacing.Snug, vertical = EsiSpacing.XSmall),
        )
    }
}

/** Botão que abre uma lista de pessoas; [excludeId] some da lista (ex.: quem já foi escolhido do outro lado). */
@Composable
fun PersonPicker(
    label: String,
    people: List<Participant>,
    selectedId: Long?,
    onSelect: (Long) -> Unit,
    modifier: Modifier = Modifier,
    excludeId: Long? = null,
) {
    var expanded by remember { mutableStateOf(false) }
    val selected = people.firstOrNull { it.id == selectedId }
    Box(modifier = modifier) {
        OutlinedButton(onClick = { expanded = true }, modifier = Modifier.fillMaxWidth()) {
            Text(
                selected?.name ?: label,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                color = if (selected == null) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
            )
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            people.filter { it.id != excludeId }.forEach { person ->
                DropdownMenuItem(
                    text = { Text(person.name) },
                    onClick = {
                        onSelect(person.id)
                        expanded = false
                    },
                )
            }
        }
    }
}

/** Campo de texto com cantos bem arredondados: o padrão visual dos apps (nada de caixa reta). */
@Composable
fun RoundedTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: @Composable (() -> Unit)? = null,
    placeholder: @Composable (() -> Unit)? = null,
    supportingText: @Composable (() -> Unit)? = null,
    isError: Boolean = false,
    singleLine: Boolean = false,
    minLines: Int = 1,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        label = label,
        placeholder = placeholder,
        supportingText = supportingText,
        isError = isError,
        singleLine = singleLine,
        minLines = minLines,
        keyboardOptions = keyboardOptions,
        shape = EsiRadius.InnerShape,
    )
}
