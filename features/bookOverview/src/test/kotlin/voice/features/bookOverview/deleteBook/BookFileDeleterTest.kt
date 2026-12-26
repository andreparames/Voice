package voice.features.bookOverview.deleteBook

import android.content.ContentProvider
import android.content.ContentValues
import android.database.Cursor
import android.net.Uri
import android.os.Bundle
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.asContextElement
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import voice.core.common.DispatcherProvider
import voice.core.data.BookId

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(AndroidJUnit4::class)
class BookFileDeleterTest {

  private val dispatcher = StandardTestDispatcher()
  private val deleter =
    BookFileDeleter(
      application = ApplicationProvider.getApplicationContext(),
      dispatcherProvider =
        DispatcherProvider(
          main = dispatcher,
          io = dispatcher + onIoDispatcher.asContextElement(true),
          mainImmediate = dispatcher,
        ),
    )

  @Test
  fun `a local book file is deleted on the io dispatcher`() =
    runTest(dispatcher) {
      Robolectric.setupContentProvider(DocumentsProvider::class.java, AUTHORITY)

      assertEquals(
        expected = true,
        actual = deleter.delete(BookId("content://$AUTHORITY/document/book")),
      )
    }

  @Test
  fun `a book whose file cannot be reached fails to delete`() =
    runTest(dispatcher) {
      assertEquals(
        expected = false,
        actual = deleter.delete(BookId("content://$AUTHORITY/document/missing")),
      )
    }

  class DocumentsProvider : ContentProvider() {
    override fun onCreate(): Boolean = true

    override fun call(
      method: String,
      arg: String?,
      extras: Bundle?,
    ): Bundle {
      // platform: a provider can take seconds to delete a folder, which blocks the main thread into
      // an ANR
      check(onIoDispatcher.get() == true)
      return Bundle()
    }

    override fun query(
      uri: Uri,
      projection: Array<out String>?,
      selection: String?,
      selectionArgs: Array<out String>?,
      sortOrder: String?,
    ): Cursor? = null

    override fun getType(uri: Uri): String? = null

    override fun insert(
      uri: Uri,
      values: ContentValues?,
    ): Uri? = null

    override fun delete(
      uri: Uri,
      selection: String?,
      selectionArgs: Array<out String>?,
    ): Int = 0

    override fun update(
      uri: Uri,
      values: ContentValues?,
      selection: String?,
      selectionArgs: Array<out String>?,
    ): Int = 0
  }
}

private const val AUTHORITY = "voice.test.documents"

private val onIoDispatcher = ThreadLocal.withInitial { false }
