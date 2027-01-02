package app.fitness.core.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.fitness.core.ui.text

private val Corner = RoundedCornerShape(10.dp)
private val Whole = Regex("""\d{0,4}""")
private val Decimal = Regex("""\d{0,4}(\.\d{0,2})?""")

/** A tap selects the whole number, so typing replaces it. A [big] one has no box around it. */
@Composable
fun NumberField(value: Double?, label: String, decimal: Boolean, modifier: Modifier = Modifier, big: Boolean = false, onChange: (Double?) -> Unit) {
    var field by remember { mutableStateOf(TextFieldValue(value?.kg.orEmpty())) }
    var focused by remember { mutableStateOf(false) }
    // The value can also change from outside, such as the weight of the set above. While typing, the value comes a little later.
    if (!focused && field.text.toDoubleOrNull() != value) field = TextFieldValue(value?.kg.orEmpty())
    LaunchedEffect(focused) { if (focused) field = field.copy(selection = TextRange(0, field.text.length)) }
    val colors = MaterialTheme.colorScheme
    val style = MaterialTheme.typography.headlineMedium.let { if (big) it.copy(fontSize = 54.sp, lineHeight = 58.sp) else it }
    val line = if (focused) colors.secondary else if (big) Color.Transparent else colors.outline
    val focus = LocalFocusManager.current
    BasicTextField(
        field,
        { typed ->
            val text = typed.text.replace(',', '.')
            if ((if (decimal) Decimal else Whole).matches(text)) {
                val number = text.toDoubleOrNull()?.takeIf { decimal || it > 0 }
                field = typed.copy(text = if (number == null) "" else text)
                if (number != value) onChange(number)
            }
        },
        modifier.onFocusChanged { focused = it.isFocused }.semantics { contentDescription = label },
        textStyle = style.copy(color = colors.onSurface, textAlign = TextAlign.Center),
        keyboardOptions = KeyboardOptions(keyboardType = if (decimal) KeyboardType.Decimal else KeyboardType.Number, imeAction = ImeAction.Done),
        keyboardActions = KeyboardActions { focus.clearFocus() },
        singleLine = true, cursorBrush = SolidColor(colors.primary),
    ) { inner ->
        Box(
            Modifier.heightIn(min = 48.dp).clip(Corner).background(colors.surface).border(2.dp, line, Corner).padding(horizontal = 4.dp),
            Alignment.Center,
        ) {
            if (field.text.isEmpty() && !focused) Text("–", color = colors.onSurfaceVariant, style = if (big) style else LocalTextStyle.current)
            inner()
        }
    }
}
