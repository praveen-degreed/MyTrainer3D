package app.fitness.feature.workout

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.fitness.core.model.Advice
import app.fitness.core.model.Goal
import app.fitness.core.model.hasWeight
import app.fitness.core.model.weightStep
import app.fitness.core.ui.IconAction
import app.fitness.core.ui.LinkButton
import app.fitness.core.ui.MainButton
import app.fitness.core.ui.NumberField
import app.fitness.core.ui.R as UiR
import app.fitness.core.ui.kg
import app.fitness.core.ui.range
import app.fitness.core.ui.short

/** The set to do now: its weight, its amount and why they are what they are. */
@Composable
internal fun OneSet(state: WorkoutState, model: WorkoutViewModel, modifier: Modifier) =
    Column(modifier.verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 14.dp), Arrangement.spacedBy(12.dp)) {
        val item = state.session.exercise
        val index = item.nextSet ?: return@Column
        val set = item.sets[index]
        val goal = item.goal
        Column {
            Text(state.exercise.name, Modifier.semantics { heading() }, style = MaterialTheme.typography.headlineLarge)
            val facts = listOfNotNull(
                stringResource(R.string.set_of, index + 1, item.sets.size),
                if (goal.min != goal.max) stringResource(R.string.goal, goal.range) else null,
                if (goal.eachSide) stringResource(UiR.string.each_side) else null,
            )
            Text(facts.joinToString(" · "), color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        val timer = state.session.timer
        if (timer != null) {
            Countdown(timer, MaterialTheme.colorScheme.onSurface, Modifier.fillMaxWidth())
            return@Column
        }
        if (state.exercise.hasWeight) {
            val weight = set.weight ?: 0.0
            BigStepper(
                set.weight, stringResource(UiR.string.kg), true, { kg -> model.change { it.setWeight(index, kg) } },
                less = (weight - weightStep(weight, up = false)).takeIf { it >= 0 }, more = weight + weightStep(weight),
            )
        }
        BigStepper(
            set.amount.toDouble().takeIf { it > 0 }, goal.unit.word(), false, { amount -> model.change { it.setAmount(index, amount?.toInt() ?: 0) } },
            less = (set.amount - goal.unit.step).takeIf { it > 0 }?.toDouble(), more = (set.amount + goal.unit.step).toDouble(),
        )
        // The line keeps its place when the reason goes away, so the buttons do not jump.
        Row(Modifier.fillMaxWidth().heightIn(min = 28.dp), Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally), Alignment.CenterVertically) {
            val advice = item.advice ?: return@Row
            if (advice.isMore) Icon(painterResource(R.drawable.ic_arrow_up), null, tint = MaterialTheme.colorScheme.primary)
            Text(advice.sentence(state.exercise.hasWeight), textAlign = TextAlign.Center)
        }
    }

/** A set that is counted in time starts its timer first. */
@Composable
internal fun SetButtons(state: WorkoutState, model: WorkoutViewModel) = Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 10.dp).navigationBarsPadding()) {
    val item = state.session.exercise
    val set = item.sets[item.nextSet ?: return@Column]
    val done = stringResource(R.string.set_done)
    val button = Modifier.fillMaxWidth().heightIn(min = 64.dp)
    when {
        item.goal.unit == Goal.Unit.Reps -> MainButton(done, model::setDone, button, set.amount > 0)
        state.session.timer == null -> {
            MainButton(stringResource(R.string.start_timer, "${set.amount}${item.goal.unit.short}"), model::startTimer, button, set.amount > 0)
            LinkButton(done, { if (set.amount > 0) model.setDone() }, Modifier.fillMaxWidth())
        }
        else -> {
            MainButton(done, model::setDone, button)
            LinkButton(stringResource(R.string.timer_stop), { model.change { it.stopTimer() } }, Modifier.fillMaxWidth())
        }
    }
}

/** A big number between a minus and a plus button. A tap on the number lets the user type. */
@Composable
private fun BigStepper(value: Double?, unit: String, decimal: Boolean, onChange: (Double?) -> Unit, less: Double?, more: Double) =
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        val focus = LocalFocusManager.current
        StepButton(UiR.drawable.ic_minus, stringResource(UiR.string.less, unit), less != null) { focus.clearFocus(); onChange(less) }
        Column(Modifier.weight(1f).padding(horizontal = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            NumberField(value, unit, decimal, Modifier.fillMaxWidth(), big = true, onChange = onChange)
            Text(unit, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        StepButton(UiR.drawable.ic_plus, stringResource(UiR.string.more, unit), true) { focus.clearFocus(); onChange(more) }
    }

@Composable
private fun StepButton(icon: Int, label: String, enabled: Boolean, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    IconAction(
        icon, label, onClick, Modifier.size(64.dp).clip(RoundedCornerShape(16.dp)).background(colors.surfaceVariant),
        tint = if (enabled) colors.onSurface else colors.outline, enabled = enabled,
    )
}

@Composable
internal fun Goal.Unit.word() = stringResource(
    when (this) {
        Goal.Unit.Reps -> R.string.reps
        Goal.Unit.Seconds -> R.string.seconds
        Goal.Unit.Minutes -> R.string.minutes
    },
)

@Composable
private fun Advice.sentence(hasWeight: Boolean) = when (reason) {
    Advice.Reason.FirstTime -> stringResource(if (hasWeight) R.string.why_first else R.string.why_first_free)
    Advice.Reason.MoreWeight -> stringResource(R.string.why_weight, by.kg)
    Advice.Reason.MoreReps -> stringResource(R.string.why_rep)
    Advice.Reason.MoreTime -> stringResource(R.string.why_time, by.toInt())
    Advice.Reason.Missed -> pluralStringResource(R.plurals.why_missed, by.toInt(), by.toInt())
    Advice.Reason.Same -> stringResource(R.string.why_same)
}
