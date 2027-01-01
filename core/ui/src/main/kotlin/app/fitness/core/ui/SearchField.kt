package app.fitness.core.ui

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp

@Composable
fun ExerciseSearchField(query: String, onSearch: (String) -> Unit, modifier: Modifier = Modifier) = OutlinedTextField(
    query, onSearch, modifier.fillMaxWidth(),
    placeholder = { Text(stringResource(R.string.search_exercises)) },
    trailingIcon = if (query.isEmpty()) null else {
        { IconAction(R.drawable.ic_close, stringResource(R.string.clear_search), { onSearch("") }) }
    },
    singleLine = true, shape = RoundedCornerShape(12.dp),
)
