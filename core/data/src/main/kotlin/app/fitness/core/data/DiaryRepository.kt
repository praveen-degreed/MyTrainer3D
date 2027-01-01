package app.fitness.core.data

import android.content.Context
import androidx.datastore.dataStoreFile
import app.fitness.core.model.DayLog
import app.fitness.core.model.Diary
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import java.io.File
import java.time.LocalDate

/** What the user writes down each day. Create it only once. */
class DiaryRepository internal constructor(file: File, scope: CoroutineScope) {
    constructor(context: Context, scope: CoroutineScope) : this(context.dataStoreFile("diary.json"), scope)

    private val file = LiveFile(file, Diary.serializer(), Diary(), scope)
    val diary: Flow<Diary> = this.file.value

    fun change(date: LocalDate, change: (DayLog) -> DayLog) = file.update { it.change(date, change) }

    suspend fun replace(diary: Diary) = file.replace(diary)
}
