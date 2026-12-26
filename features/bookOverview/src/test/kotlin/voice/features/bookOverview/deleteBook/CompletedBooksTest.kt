package voice.features.bookOverview.deleteBook

import kotlin.test.Test
import kotlin.test.assertEquals
import voice.core.data.BookCategory
import voice.core.data.BookId
import voice.features.bookOverview.book

class CompletedBooksTest {

  @Test
  fun `only local completed books are offered for deletion`() {
    val finished = book(status = BookCategory.FINISHED)
    val current = book(status = BookCategory.CURRENT)
    val notStarted = book(status = BookCategory.NOT_STARTED)
    val remote = book(id = BookId("abs://item/dune"), status = BookCategory.FINISHED)
    val audioSeries = book(id = BookId("podcast://series/emma"), status = BookCategory.FINISHED)

    assertEquals(
      expected = listOf(finished),
      actual = listOf(finished, current, notStarted, remote, audioSeries).completedBooksToDelete(),
    )
  }
}
