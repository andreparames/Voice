package voice.features.bookOverview.deleteBook

import androidx.compose.runtime.Immutable

@Immutable
data class DeleteCompletedViewState(
  val bookCount: Int,
  val fileCount: Int,
  val deleteCheckBoxChecked: Boolean,
  val deleting: Boolean = false,
  val processedCount: Int = 0,
) {

  val confirmButtonEnabled = deleteCheckBoxChecked && !deleting

  val progress: Float
    get() = if (bookCount > 0) (processedCount.toFloat() / bookCount).coerceIn(0F, 1F) else 0F
}
