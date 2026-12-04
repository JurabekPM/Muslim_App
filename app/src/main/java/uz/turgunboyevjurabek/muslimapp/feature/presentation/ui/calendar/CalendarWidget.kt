package uz.turgunboyevjurabek.muslimapp.feature.presentation.ui.calendar

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

import uz.turgunboyevjurabek.muslimapp.feature.presentation.state.calendar.CalendarUiState
import java.time.YearMonth

@Composable
fun CalendarWidget(
    days: Array<String>,
    yearMonth: YearMonth,
    dates: List<CalendarUiState.Date>,
    onPreviousMonthButtonClicked: (YearMonth) -> Unit,
    onNextMonthButtonClicked: (YearMonth) -> Unit,
    dayHeight: Dp = 29.dp,
    onDateClickListener: (CalendarUiState.Date, Offset?) -> Unit,
) {
    Column(
        modifier = Modifier
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        Header(
            yearMonth = yearMonth,
            onPreviousMonthButtonClicked = onPreviousMonthButtonClicked,
            onNextMonthButtonClicked = onNextMonthButtonClicked
        )
        HorizontalDivider(
            modifier = Modifier
                .padding(horizontal = 6.dp),
            color = androidx.compose.material3.MaterialTheme.colorScheme.outlineVariant
        )
        Row {
            repeat(days.size) {
                val item = days[it]
                DayItem(item, modifier = Modifier.weight(1f))
            }
        }

        Content(
            dates = dates,
            dayHeight = dayHeight,
            onDateClickListener = onDateClickListener
        )
    }
}
