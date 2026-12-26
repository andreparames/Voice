package voice.features.bookOverview.deleteBook

import voice.core.data.Book
import voice.core.data.BookCategory
import voice.core.data.category
import voice.core.data.isStreamed

internal fun List<Book>.completedBooksToDelete(): List<Book> = filter {
  it.category == BookCategory.FINISHED && !it.id.isStreamed
}
