package voice.features.bookOverview.deleteBook

import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import io.mockk.verify
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import voice.core.data.BookId
import voice.core.data.store.CurrentBookStore
import voice.core.playback.PlayerController
import voice.core.scanner.MediaScanTrigger
import voice.features.bookOverview.MemoryDataStore
import voice.features.bookOverview.book
import voice.features.bookOverview.chapter
import voice.navigation.Destination
import voice.navigation.Navigator

class CompletedBooksDeleterTest {

  private val bookFileDeleter = mockk<BookFileDeleter>()
  private val mediaScanner = mockk<MediaScanTrigger>(relaxUnitFun = true)
  private val playerController = mockk<PlayerController>(relaxUnitFun = true)
  private val navigator = mockk<Navigator>(relaxUnitFun = true)
  private val first =
    book(
      id = BookId("content://test/document/first"),
      chapters = listOf(chapter(), chapter()),
    )
  private val second =
    book(id = BookId("content://test/document/second"), chapters = listOf(chapter()))

  @Test
  fun `deleting completed books removes their files, stops them and scans once`() = runTest {
    coEvery { bookFileDeleter.delete(first.id) } returns true
    coEvery { bookFileDeleter.delete(second.id) } returns true
    val currentBookStore = CurrentBookStore(MemoryDataStore(first.id)) { true }
    val deleter = deleter(currentBookStore)

    val progress = mutableListOf<Int>()

    val result = deleter.delete(listOf(first, second), progress::add)

    assertEquals(
      expected = DeleteCompletedResult(deletedBooks = 2, deletedFiles = 3, failedBooks = 0),
      actual = result,
    )
    assertEquals(expected = listOf(1, 2), actual = progress)
    coVerify(exactly = 1) {
      val _ = bookFileDeleter.delete(first.id)
    }
    coVerify(exactly = 1) {
      val _ = bookFileDeleter.delete(second.id)
    }
    verify { navigator.remove(Destination.Playback(first.id)) }
    verify { navigator.remove(Destination.Playback(second.id)) }
    verify { playerController.unload(first.id) }
    verify { playerController.unload(second.id) }
    verify(exactly = 1) { mediaScanner.scan(restartIfScanning = true) }
    assertNull(currentBookStore.data.first())
  }

  @Test
  fun `a book whose files fail to delete keeps its place and the current book`() = runTest {
    coEvery { bookFileDeleter.delete(first.id) } returns true
    coEvery { bookFileDeleter.delete(second.id) } returns false
    val currentBookStore = CurrentBookStore(MemoryDataStore(second.id)) { true }
    val deleter = deleter(currentBookStore)

    val result = deleter.delete(listOf(first, second)) {}

    assertEquals(
      expected = DeleteCompletedResult(deletedBooks = 1, deletedFiles = 2, failedBooks = 1),
      actual = result,
    )
    verify { navigator.remove(Destination.Playback(first.id)) }
    verify(exactly = 0) { navigator.remove(Destination.Playback(second.id)) }
    verify { playerController.unload(first.id) }
    verify(exactly = 0) { playerController.unload(second.id) }
    assertEquals(expected = second.id, actual = currentBookStore.data.first())
  }

  private fun deleter(currentBookStore: CurrentBookStore) =
    CompletedBooksDeleter(
      bookFileDeleter = bookFileDeleter,
      mediaScanner = mediaScanner,
      playerController = playerController,
      currentBookStore = currentBookStore,
      navigator = navigator,
    )
}
