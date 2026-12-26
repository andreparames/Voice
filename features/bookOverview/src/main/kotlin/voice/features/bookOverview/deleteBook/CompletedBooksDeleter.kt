package voice.features.bookOverview.deleteBook

import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import voice.core.data.Book
import voice.core.data.store.CurrentBookStore
import voice.core.playback.PlayerController
import voice.core.scanner.MediaScanTrigger
import voice.features.bookOverview.di.BookOverviewScope
import voice.navigation.Destination
import voice.navigation.Navigator

@SingleIn(BookOverviewScope::class)
@Inject
class CompletedBooksDeleter(
  private val bookFileDeleter: BookFileDeleter,
  private val mediaScanner: MediaScanTrigger,
  private val playerController: PlayerController,
  private val currentBookStore: CurrentBookStore,
  private val navigator: Navigator,
) {

  @IgnorableReturnValue
  suspend fun delete(
    books: List<Book>,
    onProgress: (Int) -> Unit,
  ): DeleteCompletedResult {
    val deleted = mutableListOf<Book>()
    var failed = 0
    var processed = 0
    books.forEach { book ->
      if (bookFileDeleter.delete(book.id)) {
        deleted += book
        navigator.remove(Destination.Playback(book.id))
        // order: first, so that the player cannot load the book again before it unloads it
        currentBookStore.clearIf { it == book.id }
        playerController.unload(book.id)
      } else {
        failed++
      }
      processed++
      onProgress(processed)
    }
    if (deleted.isNotEmpty()) {
      mediaScanner.scan(restartIfScanning = true)
    }
    return DeleteCompletedResult(
      deletedBooks = deleted.size,
      deletedFiles = deleted.sumOf { it.chapters.size },
      failedBooks = failed,
    )
  }
}

data class DeleteCompletedResult(
  val deletedBooks: Int,
  val deletedFiles: Int,
  val failedBooks: Int,
)
