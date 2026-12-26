@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package voice.features.bookOverview.deleteBook

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SheetValue.Expanded
import androidx.compose.material3.SheetValue.Hidden
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import voice.core.strings.R as StringsR
import voice.core.ui.R as UiR

@Composable
internal fun DeleteCompletedSheet(
  viewState: DeleteCompletedViewState,
  onDismiss: () -> Unit,
  onConfirmDeletion: () -> Unit,
  onDeleteCheckBoxCheck: (Boolean) -> Unit,
) {
  val sheetState =
    rememberBottomSheetState(
      initialValue = Hidden,
      enabledValues = setOf(Hidden, Expanded),
    )
  val scope = rememberCoroutineScope()
  // guard: the first choice wins, so taps while the sheet slides away can't change or undo it
  var closing by remember { mutableStateOf(false) }
  val hideThen: (() -> Unit) -> Unit = { action ->
    if (!closing) {
      closing = true
      scope.launch {
        try {
          sheetState.hide()
        } finally {
          action()
        }
      }
    }
  }
  val armed = viewState.deleteCheckBoxChecked
  val colors = MaterialTheme.colorScheme
  val deleting = viewState.deleting
  ModalBottomSheet(
    onDismissRequest = { if (!closing && !deleting) onDismiss() },
    sheetState = sheetState,
  ) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .navigationBarsPadding()
          .padding(start = 24.dp, end = 24.dp, bottom = 16.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Text(
        text = stringResource(StringsR.string.book_delete_all_dialog_title),
        style = MaterialTheme.typography.headlineSmallEmphasized,
        textAlign = TextAlign.Center,
      )
      Spacer(Modifier.height(12.dp))
      Text(
        text = stringResource(StringsR.string.book_delete_dialog_message),
        style = MaterialTheme.typography.bodyMedium,
        color = colors.onSurfaceVariant,
        textAlign = TextAlign.Center,
      )
      Spacer(Modifier.height(16.dp))
      Column(
        modifier =
          Modifier.fillMaxWidth()
            .background(colors.surfaceContainerHigh, MaterialTheme.shapes.largeIncreased)
            .padding(horizontal = 16.dp, vertical = 12.dp),
      ) {
        Text(
          text =
            pluralStringResource(
              StringsR.plurals.folder_mode_book_count,
              viewState.bookCount,
              viewState.bookCount,
            ),
          style = MaterialTheme.typography.bodyMedium,
        )
        Text(
          text =
            pluralStringResource(
              StringsR.plurals.folder_type_file_count,
              viewState.fileCount,
              viewState.fileCount,
            ),
          style = MaterialTheme.typography.bodySmall,
          color = colors.onSurfaceVariant,
        )
      }
      if (deleting) {
        Spacer(Modifier.height(16.dp))
        LinearProgressIndicator(
          progress = { viewState.progress },
          modifier = Modifier.fillMaxWidth().testTag("delete_completed_progress"),
        )
      }
      Spacer(Modifier.height(12.dp))
      val confirmContainer by
        animateColorAsState(
          targetValue = if (armed) colors.errorContainer else colors.surfaceContainerHigh,
          label = "confirmContainer",
        )
      Row(
        modifier =
          Modifier.fillMaxWidth()
            .clip(MaterialTheme.shapes.largeIncreased)
            .background(confirmContainer)
            .toggleable(
              value = armed,
              enabled = !closing && !deleting,
              role = Role.Checkbox,
              onValueChange = onDeleteCheckBoxCheck,
            )
            .heightIn(min = 56.dp)
            .padding(start = 4.dp, end = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Checkbox(
          checked = armed,
          onCheckedChange = null,
          modifier = Modifier.padding(12.dp),
          colors =
            CheckboxDefaults.colors(
              checkedColor = colors.error,
              checkmarkColor = colors.onError,
            ),
        )
        Text(
          text = stringResource(StringsR.string.book_delete_dialog_confirm_files),
          style = MaterialTheme.typography.titleSmall,
          color = if (armed) colors.onErrorContainer else colors.onSurface,
        )
      }
      Spacer(Modifier.height(24.dp))
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        OutlinedButton(
          onClick = { hideThen(onDismiss) },
          enabled = !deleting,
          shapes = ButtonDefaults.shapes(),
          modifier = Modifier.weight(1F).heightIn(min = ButtonDefaults.MediumContainerHeight),
        ) {
          Text(stringResource(StringsR.string.common_dialog_cancel))
        }
        Button(
          onClick = onConfirmDeletion,
          enabled = viewState.confirmButtonEnabled,
          shapes = ButtonDefaults.shapes(),
          colors =
            ButtonDefaults.buttonColors(
              containerColor = colors.error,
              contentColor = colors.onError,
            ),
          modifier = Modifier.weight(1F).heightIn(min = ButtonDefaults.MediumContainerHeight),
        ) {
          if (deleting) {
            LoadingIndicator(
              Modifier.size(ButtonDefaults.IconSize),
              color = LocalContentColor.current,
            )
          } else {
            Icon(
              painterResource(UiR.drawable.ic_delete),
              contentDescription = null,
              modifier = Modifier.size(ButtonDefaults.IconSize),
            )
          }
          Spacer(Modifier.width(ButtonDefaults.IconSpacing))
          Text(stringResource(StringsR.string.common_action_delete))
        }
      }
    }
  }
}
