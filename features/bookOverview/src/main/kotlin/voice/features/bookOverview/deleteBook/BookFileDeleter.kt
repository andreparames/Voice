package voice.features.bookOverview.deleteBook

import android.app.Application
import androidx.core.net.toUri
import androidx.documentfile.provider.DocumentFile
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import kotlinx.coroutines.withContext
import voice.core.common.DispatcherProvider
import voice.core.data.BookId

@SingleIn(AppScope::class)
@Inject
class BookFileDeleter(
  private val application: Application,
  private val dispatcherProvider: DispatcherProvider,
) {

  suspend fun delete(id: BookId): Boolean =
    withContext(dispatcherProvider.io) {
      DocumentFile.fromSingleUri(application, id.toUri())?.delete() == true
    }
}
