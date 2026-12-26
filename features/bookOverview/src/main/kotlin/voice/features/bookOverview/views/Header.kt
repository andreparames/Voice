@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package voice.features.bookOverview.views

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import java.text.NumberFormat
import voice.core.data.BookCategory
import voice.core.strings.R as StringsR
import voice.core.ui.R as UiR
import voice.features.bookOverview.overview.nameRes

@Composable
internal fun Header(
  category: BookCategory,
  count: Int,
  onDeleteClick: (() -> Unit)?,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier = modifier,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Row(
      modifier = Modifier.semantics(mergeDescendants = true) { heading() },
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(
        text = stringResource(id = category.nameRes),
        style = MaterialTheme.typography.titleLargeEmphasized,
      )
      Spacer(Modifier.width(10.dp))
      Text(
        modifier =
          Modifier.background(MaterialTheme.colorScheme.secondaryContainer, CircleShape)
            .padding(horizontal = 10.dp, vertical = 2.dp),
        text = remember(count) { NumberFormat.getIntegerInstance().format(count) },
        style = MaterialTheme.typography.labelLargeEmphasized,
        color = MaterialTheme.colorScheme.onSecondaryContainer,
      )
    }
    if (onDeleteClick != null) {
      Spacer(Modifier.weight(1f))
      TextButton(
        onClick = onDeleteClick,
        shapes = ButtonDefaults.shapes(),
        colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
      ) {
        Icon(
          painter = painterResource(UiR.drawable.ic_delete),
          contentDescription = null,
          modifier = Modifier.size(ButtonDefaults.IconSize),
        )
        Spacer(Modifier.width(ButtonDefaults.IconSpacing))
        Text(stringResource(StringsR.string.library_completed_delete_all))
      }
    }
  }
}
