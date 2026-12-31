package chronos.skyco.online.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import chronos.skyco.online.core.calendar.CalendarEngine
import chronos.skyco.online.core.calendar.BsDate
import chronos.skyco.online.core.calendar.DateMapping
import chronos.skyco.online.data.ChronosDatabase
import chronos.skyco.online.data.PersonalEventCalendar
import chronos.skyco.online.data.PersonalEventEntity
import chronos.skyco.online.data.PersonalEventRepository
import chronos.skyco.online.data.PublicHoliday
import chronos.skyco.online.data.PublicHolidayCoverage
import chronos.skyco.online.data.PublicHolidayDateStatus
import chronos.skyco.online.data.parsePersonalEventDate
import java.time.LocalDate
import java.time.format.TextStyle
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

private enum class AppTab(val label: String) {
    HOME("Home"), CALENDAR("Calendar"), CONVERT("Convert"), EVENTS("Events"), SETTINGS("Settings")
}

private enum class ConversionDirection { BS_TO_AD, AD_TO_BS }

private val monthNames = listOf(
    "Baisakh", "Jestha", "Ashadh", "Shrawan", "Bhadra", "Ashwin",
    "Kartik", "Mangsir", "Poush", "Magh", "Falgun", "Chaitra"
)
private val weekDays = listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")

@Composable
fun ChronosApp(engine: CalendarEngine?, publicHolidays: List<PublicHoliday> = emptyList()) {
    val appContext = LocalContext.current.applicationContext
    val personalEventsRepository = remember(appContext) {
        PersonalEventRepository(ChronosDatabase.getInstance(appContext).personalEventDao())
    }
    var selectedTab by remember { mutableStateOf(AppTab.HOME) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            NavigationBar {
                AppTab.entries.forEach { tab ->
                    val icon = when (tab) {
                        AppTab.HOME -> Icons.Default.Home
                        AppTab.CALENDAR -> Icons.Default.CalendarMonth
                        AppTab.CONVERT -> Icons.Default.SwapHoriz
                        AppTab.EVENTS -> Icons.Default.Event
                        AppTab.SETTINGS -> Icons.Default.Settings
                    }
                    NavigationBarItem(
                        modifier = Modifier.testTag("tab-${tab.name.lowercase()}"),
                        selected = selectedTab == tab,
                        onClick = { selectedTab = tab },
                        icon = { Icon(icon, contentDescription = tab.label) },
                        label = { Text(tab.label) }
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(Modifier.fillMaxSize().padding(innerPadding)) {
            when (selectedTab) {
                AppTab.HOME -> HomeScreen(engine)
                AppTab.CALENDAR -> CalendarScreen(engine)
                AppTab.CONVERT -> ConverterScreen(engine)
                AppTab.EVENTS -> EventsScreen(publicHolidays, engine, personalEventsRepository)
                AppTab.SETTINGS -> PlaceholderScreen(
                    "Settings",
                    "Language, appearance, privacy and local backup controls will be added in a later milestone."
                )
            }
        }
    }
}

@Composable
private fun HomeScreen(engine: CalendarEngine?) {
    val today = LocalDate.now()
    val mapping = remember(engine, today) { runCatching { engine?.toBs(today) }.getOrNull() }

    Column(
        modifier = Modifier.fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 22.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text("CHRONOS", style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Text("Your Calendar. Your Time. Your World.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
        ) {
            Column(Modifier.padding(22.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("TODAY", style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onPrimaryContainer)
                Text(today.format(DateTimeFormatter.ofPattern("EEEE", Locale.ENGLISH)),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onPrimaryContainer)
                Text(today.format(DateTimeFormatter.ofPattern("d MMMM yyyy", Locale.ENGLISH)),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer)
                Surface(
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.72f),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(Modifier.fillMaxWidth().padding(14.dp)) {
                        Text("BIKRAM SAMBAT", style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                        if (mapping != null) {
                            val bs = mapping.bsDate
                            Text("${bs.day} ${monthNames[bs.month - 1]} ${bs.year}",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.SemiBold)
                            Text("Data evidence: ${mapping.evidence}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("Source references: ${mapping.sources}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                            if (mapping.notes.isNotBlank()) {
                                Text(mapping.notes,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        } else {
                            Text(
                                if (engine == null) "Calendar data unavailable" else "Date mapping unavailable",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                if (engine == null) {
                                    "The bundled calendar table could not be loaded; BS conversion is disabled."
                                } else {
                                    "This Gregorian date is outside the bundled BS range ( ${engine.firstYear}–${engine.lastYear} )."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        Card(modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Calendar coverage", style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold)
                Text(
                    engine?.let { "BS ${it.firstYear}–${it.lastYear}" } ?: "Calendar data could not be loaded",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    "Coverage is evidence-labelled. Some years are consensus or disputed, so the app does not describe every historical mapping as officially verified.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Text("More tools and personal calendar features are being built for CHRONOS.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun CalendarScreen(engine: CalendarEngine?) {
    if (engine == null) {
        PlaceholderScreen("Calendar", "The bundled calendar data could not be loaded.")
        return
    }

    val today = LocalDate.now()
    val todayMapping = remember(engine, today) { runCatching { engine.toBs(today) }.getOrNull() }
    var displayYear by remember(engine) {
        mutableIntStateOf(todayMapping?.bsDate?.year ?: engine.lastYear)
    }
    var displayMonth by remember(engine) {
        mutableIntStateOf(todayMapping?.bsDate?.month ?: 1)
    }
    var selectedAdDate by remember(engine) {
        mutableStateOf(todayMapping?.adDate ?: engine.toAd(engine.lastYear, 1, 1))
    }
    val selectedMapping = remember(engine, selectedAdDate) {
        runCatching { engine.toBs(selectedAdDate) }.getOrNull()
    }

    val monthDates = remember(engine, displayYear, displayMonth) {
        runCatching { engine.datesInMonth(displayYear, displayMonth) }.getOrDefault(emptyList())
    }
    val leadingBlanks = monthDates.firstOrNull()?.adDate?.dayOfWeek?.value?.rem(7) ?: 0
    val cells = remember(monthDates, leadingBlanks) {
        buildList<DateMapping?> {
            repeat(leadingBlanks) { add(null) }
            addAll(monthDates)
        }
    }

    fun moveMonth(delta: Int) {
        val absoluteMonth = displayYear * 12 + (displayMonth - 1) + delta
        val newYear = Math.floorDiv(absoluteMonth, 12)
        val newMonth = Math.floorMod(absoluteMonth, 12) + 1
        if (newYear in engine.firstYear..engine.lastYear) {
            displayYear = newYear
            displayMonth = newMonth
            selectedAdDate = engine.toAd(newYear, newMonth, 1)
        }
    }

    Column(Modifier.fillMaxSize().padding(horizontal = 18.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("Calendar", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween) {
            IconButton(onClick = { moveMonth(-1) }) {
                Icon(Icons.Default.ChevronLeft, contentDescription = "Previous month")
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(monthNames[displayMonth - 1], style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold)
                Text("Bikram Sambat $displayYear", style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            IconButton(onClick = { moveMonth(1) }) {
                Icon(Icons.Default.ChevronRight, contentDescription = "Next month")
            }
        }

        selectedMapping?.let { selected ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    Modifier.fillMaxWidth().padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        "SELECTED DATE",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        "${selected.bsDate.day} ${monthNames[selected.bsDate.month - 1]} ${selected.bsDate.year} BS",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        selected.adDate.format(DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", Locale.ENGLISH)),
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        "Data: ${selected.evidence} · Source: ${selected.sources}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (selected.notes.isNotBlank()) {
                        Text(
                            selected.notes,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            weekDays.forEach { day ->
                Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                    Text(day, style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        LazyVerticalGrid(
            columns = GridCells.Fixed(7),
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            items(cells) { item ->
                if (item == null) {
                    Spacer(Modifier.fillMaxWidth().height(62.dp))
                } else {
                    val isToday = item.adDate == today
                    val isSelected = item.adDate == selectedAdDate
                    Surface(
                        modifier = Modifier.fillMaxWidth().height(62.dp)
                            .clickable { selectedAdDate = item.adDate },
                        shape = RoundedCornerShape(13.dp),
                        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer
                            else MaterialTheme.colorScheme.surface
                    ) {
                        Column(Modifier.fillMaxSize().padding(6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center) {
                            Text(item.bsDate.day.toString(),
                                fontWeight = if (isToday || isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer
                                    else MaterialTheme.colorScheme.onSurface)
                            Text(item.adDate.dayOfMonth.toString(),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }

        Text("BS day shown first; Gregorian day shown below. Dates use the bundled evidence-labelled mapping.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun ConverterScreen(engine: CalendarEngine?) {
    var direction by remember { mutableStateOf(ConversionDirection.BS_TO_AD) }
    var input by remember { mutableStateOf("") }
    var output by remember { mutableStateOf<String?>(null) }
    var error by remember { mutableStateOf<String?>(null) }

    Column(Modifier.fillMaxSize().padding(22.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text("Date converter", style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold)
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            FilterChip(
                selected = direction == ConversionDirection.BS_TO_AD,
                onClick = { direction = ConversionDirection.BS_TO_AD; input = ""; output = null; error = null },
                label = { Text("BS to AD") }
            )
            FilterChip(
                selected = direction == ConversionDirection.AD_TO_BS,
                onClick = { direction = ConversionDirection.AD_TO_BS; input = ""; output = null; error = null },
                label = { Text("AD to BS") }
            )
        }
        Text(
            if (direction == ConversionDirection.BS_TO_AD) "Enter a Bikram Sambat date as YYYY-MM-DD."
            else "Enter a Gregorian date as YYYY-MM-DD.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        OutlinedTextField(
            value = input,
            onValueChange = { input = it; output = null; error = null },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            label = { Text(if (direction == ConversionDirection.BS_TO_AD) "BS date" else "AD date") },
            placeholder = { Text(if (direction == ConversionDirection.BS_TO_AD) "2083-09-12" else "2026-12-27") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Ascii)
        )
        Button(
            onClick = {
                if (engine == null) {
                    error = "Calendar data is unavailable."
                    output = null
                } else {
                    runCatching {
                        val parts = input.trim().split("-")
                        require(parts.size == 3) { "Use the YYYY-MM-DD format." }
                        if (direction == ConversionDirection.BS_TO_AD) {
                            val bsYear = parts[0].toInt()
                            val ad = engine.toAd(bsYear, parts[1].toInt(), parts[2].toInt())
                            "AD $ad\nWeekday: ${ad.dayOfWeek.getDisplayName(TextStyle.FULL, Locale.ENGLISH)}\nData evidence: ${engine.evidenceFor(bsYear)}\nSource references: ${engine.sourcesFor(bsYear)}"
                        } else {
                            val mapping = engine.toBs(LocalDate.parse(input.trim()))
                            val bs = mapping.bsDate
                            "BS ${bs.year}-${bs.month.toString().padStart(2, '0')}-${bs.day.toString().padStart(2, '0')}\nWeekday: ${mapping.adDate.dayOfWeek.getDisplayName(TextStyle.FULL, Locale.ENGLISH)}\nData evidence: ${mapping.evidence}\nSource references: ${mapping.sources}"
                        }
                    }.onSuccess {
                        output = it
                        error = null
                    }.onFailure {
                        output = null
                        error = it.message ?: "That date could not be converted."
                    }
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Convert date") }

        if (error != null) {
            Text(error.orEmpty(), color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium)
        }
        if (output != null) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Result", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Text(output.orEmpty(), style = MaterialTheme.typography.bodyLarge)
                }
            }
        }
        Text(
            "Only dates inside the bundled calendar range can be converted. No future month lengths are guessed.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}


@Composable
private fun EventsScreen(
    publicHolidays: List<PublicHoliday>,
    engine: CalendarEngine?,
    personalEventsRepository: PersonalEventRepository
) {
    val eventsFlow = remember(personalEventsRepository) { personalEventsRepository.observeAll() }
    val personalEvents by eventsFlow.collectAsState(initial = emptyList())
    val coroutineScope = rememberCoroutineScope()
    var eventTitle by remember { mutableStateOf("") }
    var dateInput by remember { mutableStateOf("") }
    var dateCalendar by remember { mutableStateOf(PersonalEventCalendar.BS) }
    var eventError by remember { mutableStateOf<String?>(null) }
    var isSaving by remember { mutableStateOf(false) }
    var eventToDelete by remember { mutableStateOf<PersonalEventEntity?>(null) }

    Column(Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item(key = "personal-events-title") {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Personal dates", style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold)
                    Text("Saved on this device and available offline.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            item(key = "personal-events-form") {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.fillMaxWidth().padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = eventTitle,
                            onValueChange = { eventTitle = it.take(80) },
                            modifier = Modifier.fillMaxWidth().testTag("personal-event-title"),
                            singleLine = true,
                            label = { Text("Event name") },
                            placeholder = { Text("Birthday or important date") }
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = dateCalendar == PersonalEventCalendar.BS,
                                onClick = { dateCalendar = PersonalEventCalendar.BS; dateInput = ""; eventError = null },
                                label = { Text("BS date") }
                            )
                            FilterChip(
                                modifier = Modifier.testTag("personal-event-calendar-ad"),
                                selected = dateCalendar == PersonalEventCalendar.AD,
                                onClick = { dateCalendar = PersonalEventCalendar.AD; dateInput = ""; eventError = null },
                                label = { Text("AD date") }
                            )
                        }
                        OutlinedTextField(
                            value = dateInput,
                            onValueChange = { dateInput = it.take(20); eventError = null },
                            modifier = Modifier.fillMaxWidth().testTag("personal-event-date"),
                            singleLine = true,
                            label = {
                                Text(if (dateCalendar == PersonalEventCalendar.BS) {
                                    "Bikram Sambat date (YYYY-MM-DD)"
                                } else {
                                    "Gregorian date (YYYY-MM-DD)"
                                })
                            },
                            placeholder = {
                                Text(if (dateCalendar == PersonalEventCalendar.BS) "2083-01-01" else "2026-04-14")
                            },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Ascii)
                        )
                        Button(
                            onClick = {
                                val parsedDate = runCatching {
                                    parsePersonalEventDate(dateInput, dateCalendar, engine)
                                }
                                val date = parsedDate.getOrNull()
                                if (date == null) {
                                    eventError = parsedDate.exceptionOrNull()?.message ?: "Enter a valid date."
                                } else {
                                    val titleToSave = eventTitle.trim()
                                    coroutineScope.launch {
                                        isSaving = true
                                        eventError = null
                                        try {
                                            personalEventsRepository.add(titleToSave, date)
                                            eventTitle = ""
                                            dateInput = ""
                                        } catch (cancelled: CancellationException) {
                                            throw cancelled
                                        } catch (_: Exception) {
                                            eventError = "Could not save this personal date."
                                        } finally {
                                            isSaving = false
                                        }
                                    }
                                }
                            },
                            enabled = eventTitle.isNotBlank() && !isSaving &&
                                (dateCalendar == PersonalEventCalendar.AD || engine != null),
                            modifier = Modifier.fillMaxWidth().testTag("save-personal-event")
                        ) { Text(if (isSaving) "Saving…" else "Save personal date") }
                        eventError?.let { message ->
                            Text(message, color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
            item(key = "personal-events-list-title") {
                Text("Your saved dates", style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold)
            }
            if (personalEvents.isEmpty()) {
                item(key = "personal-events-empty") {
                    Text("No personal dates saved yet.", style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            } else {
                items(personalEvents, key = { "personal-${it.id}" }) { event ->
                    PersonalEventCard(event, engine) { eventToDelete = it }
                }
            }
            item(key = "official-holidays-title") {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Government & public holidays",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold)
                    Text("2083 BS · Nepal Ministry of Home Affairs",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary)
                    Text(
                        "This notice applies to government offices and public entities. Some holidays are limited by location or eligibility; Saturdays are not listed.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            if (engine == null) {
                item(key = "official-holidays-calendar-unavailable") {
                    Text(
                        "Calendar conversion data is unavailable; the published date references are still shown below.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
            if (publicHolidays.isEmpty()) {
                item(key = "official-holidays-empty") {
                    Text("The bundled public-holiday catalogue could not be loaded.",
                        style = MaterialTheme.typography.bodyMedium)
                }
            } else {
                items(publicHolidays, key = { "holiday-${it.id}" }) { holiday ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(Modifier.fillMaxWidth().padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            Text(holiday.name, style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold)
                            val dateLabel = when (holiday.dateStatus) {
                                PublicHolidayDateStatus.TO_BE_ANNOUNCED ->
                                    "Date to be announced by the Government"
                                PublicHolidayDateStatus.FIXED -> {
                                    val bsStart = requireNotNull(holiday.bsStart)
                                    val bsEnd = requireNotNull(holiday.bsEnd)
                                    val adStart = requireNotNull(holiday.adStart)
                                    val adEnd = requireNotNull(holiday.adEnd)
                                    val bsLabel = if (bsStart == bsEnd) formatBsDate(bsStart)
                                        else "${formatBsDate(bsStart)} – ${formatBsDate(bsEnd)}"
                                    val adLabel = if (adStart == adEnd) formatAdDate(adStart)
                                        else "${formatAdDate(adStart)} – ${formatAdDate(adEnd)}"
                                    "${bsLabel} · ${adLabel}"
                                }
                            }
                            Text(dateLabel, style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.primary)
                            val coverageLabel = when (holiday.coverage) {
                                PublicHolidayCoverage.NATIONAL -> "Nationwide"
                                PublicHolidayCoverage.REGIONAL -> "Regional"
                                PublicHolidayCoverage.LIMITED -> "Limited audience or location"
                            }
                            Text("${coverageLabel} · ${holiday.remark}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("Source: ${holiday.sourceId}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
            item(key = "official-holidays-sources") {
                Text(
                    "Source IDs identify the original federal notice and later government, provincial or published calendar updates.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }

    eventToDelete?.let { event ->
        AlertDialog(
            onDismissRequest = { eventToDelete = null },
            title = { Text("Delete personal date?") },
            text = { Text("${event.title} will be removed from this device.") },
            confirmButton = {
                TextButton(modifier = Modifier.testTag("confirm-delete-personal-event"), onClick = {
                    eventToDelete = null
                    coroutineScope.launch {
                        try {
                            personalEventsRepository.delete(event.id)
                        } catch (cancelled: CancellationException) {
                            throw cancelled
                        } catch (_: Exception) {
                            eventError = "Could not delete this personal date."
                        }
                    }
                }) { Text("Delete") }
            },
            dismissButton = {
                TextButton(modifier = Modifier.testTag("cancel-delete-personal-event"), onClick = { eventToDelete = null }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun PersonalEventCard(
    event: PersonalEventEntity,
    engine: CalendarEngine?,
    onDelete: (PersonalEventEntity) -> Unit
) {
    val adDate = remember(event.dateEpochDay) { LocalDate.ofEpochDay(event.dateEpochDay) }
    val bsDate = remember(engine, adDate) {
        runCatching { engine?.toBs(adDate)?.bsDate }.getOrNull()
    }
    val dateLabel = bsDate?.let { "${formatBsDate(it)} · ${formatAdDate(adDate)}" }
        ?: "AD ${formatAdDate(adDate)} · BS date unavailable"

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            Modifier.fillMaxWidth().padding(start = 14.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(Modifier.weight(1f).padding(vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(event.title, style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold)
                Text(dateLabel, style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            IconButton(modifier = Modifier.testTag("delete-personal-event-${event.title}"), onClick = { onDelete(event) }) {
                Icon(Icons.Default.Delete, contentDescription = "Delete event")
            }
        }
    }
}

private fun formatBsDate(date: BsDate): String {
    val monthName = monthNames.getOrNull(date.month - 1) ?: "Month ${date.month}"
    return "${date.day} $monthName ${date.year} BS"
}

private fun formatAdDate(date: LocalDate): String =
    date.format(DateTimeFormatter.ofPattern("d MMM yyyy", Locale.ENGLISH))

@Composable
private fun PlaceholderScreen(title: String, description: String) {
    Column(Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(title, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("In development", style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary)
                Text(description, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}
