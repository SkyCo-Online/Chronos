package chronos.skyco.online.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SwapHoriz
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
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text as MaterialText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle as ComposeTextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import chronos.skyco.online.data.LanguagePreferences
import chronos.skyco.online.core.calendar.CalendarEngine
import chronos.skyco.online.core.calendar.AgeCalculation
import chronos.skyco.online.core.calendar.BsDate
import chronos.skyco.online.core.calendar.DateDifference
import chronos.skyco.online.core.calendar.DateMapping
import chronos.skyco.online.core.calendar.calculateAge
import chronos.skyco.online.core.calendar.calculateDateDifference
import java.time.LocalDate
import java.time.format.TextStyle
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlinx.coroutines.launch

private enum class AppTab(val label: String) {
    HOME("Home"), CALENDAR("Calendar"), CONVERT("Convert"), EVENTS("Events"), SETTINGS("Settings")
}

private enum class ConversionDirection { BS_TO_AD, AD_TO_BS }
private enum class DateTool(val label: String) { CONVERT("Convert"), AGE("Age"), DIFFERENCE("Difference") }
private enum class DateInputSystem(val label: String, val placeholder: String) {
    AD("AD", "2026-12-27"), BS("BS", "2083-09-12")
}

private val LocalAppLanguage = compositionLocalOf { AppLanguage.ENGLISH }

@Composable
private fun Text(
    text: String,
    modifier: Modifier = Modifier,
    style: ComposeTextStyle = LocalTextStyle.current,
    color: Color = Color.Unspecified,
    fontWeight: FontWeight? = null
) {
    MaterialText(
        text = LocalAppLanguage.current.localize(text),
        modifier = modifier,
        style = style,
        color = color,
        fontWeight = fontWeight
    )
}

private val monthNames = listOf(
    "Baisakh", "Jestha", "Ashadh", "Shrawan", "Bhadra", "Ashwin",
    "Kartik", "Mangsir", "Poush", "Magh", "Falgun", "Chaitra"
)
private val weekDays = listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")

@Composable
fun ChronosApp(engine: CalendarEngine?) {
    var selectedTab by remember { mutableStateOf(AppTab.HOME) }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val language by remember(context) {
        LanguagePreferences.observe(context)
    }.collectAsState(initial = AppLanguage.ENGLISH)

    CompositionLocalProvider(LocalAppLanguage provides language) {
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
                            selected = selectedTab == tab,
                            onClick = { selectedTab = tab },
                            icon = { Icon(icon, contentDescription = language.localize(tab.label)) },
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
                    AppTab.EVENTS -> PlaceholderScreen(
                        "Events",
                        "Festival listings, holiday sources, countdowns and personal events are planned for the next milestone."
                    )
                    AppTab.SETTINGS -> SettingsScreen(language) { selectedLanguage ->
                        scope.launch { LanguagePreferences.save(context, selectedLanguage) }
                    }
                }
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
        }
    }

    Column(Modifier.fillMaxSize().padding(horizontal = 18.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("Calendar", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween) {
            IconButton(onClick = { moveMonth(-1) }) {
                Icon(Icons.Default.ChevronLeft, contentDescription = LocalAppLanguage.current.localize("Previous month"))
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(monthNames[displayMonth - 1], style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold)
                Text("Bikram Sambat $displayYear", style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            IconButton(onClick = { moveMonth(1) }) {
                Icon(Icons.Default.ChevronRight, contentDescription = LocalAppLanguage.current.localize("Next month"))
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
                    Surface(
                        modifier = Modifier.fillMaxWidth().height(62.dp),
                        shape = RoundedCornerShape(13.dp),
                        color = if (isToday) MaterialTheme.colorScheme.primaryContainer
                            else MaterialTheme.colorScheme.surface
                    ) {
                        Column(Modifier.fillMaxSize().padding(6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center) {
                            Text(item.bsDate.day.toString(),
                                fontWeight = if (isToday) FontWeight.Bold else FontWeight.Medium,
                                color = if (isToday) MaterialTheme.colorScheme.onPrimaryContainer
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
    var selectedTool by remember { mutableStateOf(DateTool.CONVERT) }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(22.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Date tools", style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            DateTool.entries.forEach { tool ->
                FilterChip(
                    selected = selectedTool == tool,
                    onClick = { selectedTool = tool },
                    label = { Text(tool.label) }
                )
            }
        }

        when (selectedTool) {
            DateTool.CONVERT -> ConversionTool(engine)
            DateTool.AGE -> AgeCalculatorTool(engine)
            DateTool.DIFFERENCE -> DateDifferenceTool(engine)
        }
    }
}

@Composable
private fun ConversionTool(engine: CalendarEngine?) {
    val language = LocalAppLanguage.current
    var direction by remember { mutableStateOf(ConversionDirection.BS_TO_AD) }
    var input by remember { mutableStateOf("") }
    var output by remember { mutableStateOf<String?>(null) }
    var error by remember { mutableStateOf<String?>(null) }

    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(16.dp)) {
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
                        val parts = input.trim().toWesternDigits().split("-")
                        require(parts.size == 3) { "Use the YYYY-MM-DD format." }
                        if (direction == ConversionDirection.BS_TO_AD) {
                            val bsYear = parts[0].toInt()
                            val ad = engine.toAd(bsYear, parts[1].toInt(), parts[2].toInt())
                            "AD $ad\nWeekday: ${ad.dayOfWeek.getDisplayName(TextStyle.FULL, Locale.ENGLISH)}\nData evidence: ${engine.evidenceFor(bsYear)}\nSource references: ${engine.sourcesFor(bsYear)}"
                        } else {
                            val mapping = engine.toBs(LocalDate.parse(input.trim().toWesternDigits()))
                            val bs = mapping.bsDate
                            "BS ${bs.year}-${bs.month.toString().padStart(2, '0')}-${bs.day.toString().padStart(2, '0')}\nWeekday: ${mapping.adDate.dayOfWeek.getDisplayName(TextStyle.FULL, Locale.ENGLISH)}\nData evidence: ${mapping.evidence}\nSource references: ${mapping.sources}"
                        }
                    }.onSuccess {
                        output = it
                        error = null
                    }.onFailure {
                        output = null
                        error = localizedFailure(language, it.message, "That date could not be converted.")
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
private fun AgeCalculatorTool(engine: CalendarEngine?) {
    val language = LocalAppLanguage.current
    var inputSystem by remember { mutableStateOf(DateInputSystem.AD) }
    var birthDateInput by remember { mutableStateOf("") }
    var calculation by remember { mutableStateOf<AgeCalculation?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    val today = LocalDate.now()

    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("Age calculator", style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.SemiBold)
        Text("Calculate age as of ${formatAdDate(today)}.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
        DateInputField(
            title = "Date of birth",
            system = inputSystem,
            onSystemChange = { inputSystem = it; calculation = null; error = null },
            value = birthDateInput,
            onValueChange = { birthDateInput = it; calculation = null; error = null }
        )
        Button(
            onClick = {
                runCatching {
                    if (inputSystem == DateInputSystem.BS) {
                        val calendarEngine = engine
                            ?: throw IllegalArgumentException("Calendar data is unavailable.")
                        calculateAge(parseBsDate(birthDateInput), calendarEngine, today)
                    } else {
                        calculateAge(LocalDate.parse(birthDateInput.trim()), today)
                    }
                }.onSuccess {
                    calculation = it
                    error = null
                }.onFailure {
                    calculation = null
                    error = localizedFailure(language, it.message, "That date could not be calculated.")
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Calculate age") }

        if (error != null) {
            Text(error.orEmpty(), color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium)
        }
        calculation?.let { result ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Exact age", style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold)
                    Text("${result.years} years, ${result.months} months, ${result.days} days",
                        style = MaterialTheme.typography.bodyLarge)
                    Text("${result.totalDaysLived} days lived")
                    if (result.nextBirthday != null) {
                        Text("Next birthday: AD ${formatAdDate(result.nextBirthday)}")
                        if (inputSystem == DateInputSystem.BS && engine != null) {
                            val bsBirthday = runCatching { engine.toBs(result.nextBirthday).bsDate }.getOrNull()
                            if (bsBirthday != null) Text("BS ${formatBsDate(bsBirthday)}")
                        }
                        Text("${result.daysUntilNextBirthday} days remaining")
                    } else {
                        Text("The next BS birthday is outside the bundled calendar range, so it is not estimated.")
                    }
                }
            }
        }
        Text("Age years, months, and days use Gregorian dates. BS birthday anniversaries use only bundled year data and are not estimated beyond that range.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun DateDifferenceTool(engine: CalendarEngine?) {
    val language = LocalAppLanguage.current
    var firstSystem by remember { mutableStateOf(DateInputSystem.AD) }
    var secondSystem by remember { mutableStateOf(DateInputSystem.AD) }
    var firstInput by remember { mutableStateOf("") }
    var secondInput by remember { mutableStateOf("") }
    var difference by remember { mutableStateOf<DateDifference?>(null) }
    var error by remember { mutableStateOf<String?>(null) }

    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("Date difference", style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.SemiBold)
        DateInputField(
            title = "First date",
            system = firstSystem,
            onSystemChange = { firstSystem = it; difference = null; error = null },
            value = firstInput,
            onValueChange = { firstInput = it; difference = null; error = null }
        )
        DateInputField(
            title = "Second date",
            system = secondSystem,
            onSystemChange = { secondSystem = it; difference = null; error = null },
            value = secondInput,
            onValueChange = { secondInput = it; difference = null; error = null }
        )
        Button(
            onClick = {
                runCatching {
                    calculateDateDifference(
                        parseDateInput(firstInput, firstSystem, engine),
                        parseDateInput(secondInput, secondSystem, engine)
                    )
                }.onSuccess {
                    difference = it
                    error = null
                }.onFailure {
                    difference = null
                    error = localizedFailure(language, it.message, "Those dates could not be compared.")
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Calculate difference") }

        if (error != null) {
            Text(error.orEmpty(), color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium)
        }
        difference?.let { result ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Elapsed difference", style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold)
                    Text("${result.totalDays} days", style = MaterialTheme.typography.bodyLarge)
                    Text("${result.fullWeeks} weeks, ${result.remainingDays} days")
                    Text("${result.years} years, ${result.months} months, ${result.days} days")
                    Text("The result is absolute, regardless of input order.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
        Text("Enter each date in its selected calendar system. BS dates require a year in the bundled calendar data.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun DateInputField(
    title: String,
    system: DateInputSystem,
    onSystemChange: (DateInputSystem) -> Unit,
    value: String,
    onValueChange: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Medium)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            DateInputSystem.entries.forEach { option ->
                FilterChip(
                    selected = system == option,
                    onClick = { onSystemChange(option) },
                    label = { Text(option.label) }
                )
            }
        }
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            label = { Text("$title (${system.label})") },
            placeholder = { Text(system.placeholder) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Ascii)
        )
    }
}

private fun parseDateInput(input: String, system: DateInputSystem, engine: CalendarEngine?): LocalDate =
    when (system) {
        DateInputSystem.AD -> LocalDate.parse(input.trim().toWesternDigits())
        DateInputSystem.BS -> {
            val calendarEngine = engine
                ?: throw IllegalArgumentException("Calendar data is unavailable.")
            val date = parseBsDate(input)
            calendarEngine.toAd(date.year, date.month, date.day)
        }
    }

private fun parseBsDate(input: String): BsDate {
    val parts = input.trim().toWesternDigits().split("-")
    require(parts.size == 3) { "Use the YYYY-MM-DD format." }
    return BsDate(
        year = parts[0].toInt(),
        month = parts[1].toInt(),
        day = parts[2].toInt()
    )
}

private fun formatBsDate(date: BsDate): String {
    val monthName = monthNames.getOrNull(date.month - 1) ?: "Month ${date.month}"
    return "${date.day} $monthName ${date.year}"
}

private fun formatAdDate(date: LocalDate): String =
    date.format(DateTimeFormatter.ofPattern("d MMM yyyy", Locale.ENGLISH))

@Composable
private fun SettingsScreen(
    language: AppLanguage,
    onLanguageChange: (AppLanguage) -> Unit
) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Settings", style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold)
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Language", style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    FilterChip(
                        selected = language == AppLanguage.ENGLISH,
                        onClick = { onLanguageChange(AppLanguage.ENGLISH) },
                        label = { Text("English") }
                    )
                    FilterChip(
                        selected = language == AppLanguage.NEPALI,
                        onClick = { onLanguageChange(AppLanguage.NEPALI) },
                        label = { Text("नेपाली") }
                    )
                }
                Text("Choose the language used throughout CHRONOS.",
                    style = MaterialTheme.typography.bodyMedium)
                Text("Your choice is saved on this device.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

private fun localizedFailure(
    language: AppLanguage,
    message: String?,
    fallback: String
): String =
    if (language == AppLanguage.NEPALI) {
        language.localize("Date invalid or outside the supported calendar range.")
    } else {
        message ?: fallback
    }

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
