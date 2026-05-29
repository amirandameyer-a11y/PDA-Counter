package com.example.ui

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import com.example.data.AppConfig
import com.example.data.User
import com.example.ui.AppScreen
import kotlin.random.Random
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScanScreen(
    viewModel: ScanViewModel,
    modifier: Modifier = Modifier
) {
    val config by viewModel.appConfig.collectAsStateWithLifecycle()
    val uniqueCount by viewModel.uniqueScanCount.collectAsStateWithLifecycle()
    val allScans by viewModel.allScans.collectAsStateWithLifecycle()
    val clockTime by viewModel.clockState.collectAsStateWithLifecycle()
    val currentDateString = remember { SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date()) }
    
    val focusManager = LocalFocusManager.current
    var isBlurred by remember { mutableStateOf(false) }
    var showResetConfirmDialog by remember { mutableStateOf(false) }
    var showProfileDialog by remember { mutableStateOf(false) }
    var showHistoryDialog by remember { mutableStateOf(false) }
    var selectedMood by remember { mutableStateOf(2) }

    val currentScreen by viewModel.currentScreen.collectAsStateWithLifecycle()
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    
    // Custom TextFieldValues for Meta and Master inputs to keep cursor at the end
    val metaText = if (config.meta == 0) "" else config.meta.toString()
    var metaValueState by remember { mutableStateOf(TextFieldValue(metaText, TextRange(metaText.length))) }
    LaunchedEffect(metaText) {
        if (metaValueState.text != metaText) {
            metaValueState = TextFieldValue(metaText, TextRange(metaText.length))
        }
    }

    val masterText = if (config.master == 0) "" else config.master.toString()
    var masterValueState by remember { mutableStateOf(TextFieldValue(masterText, TextRange(masterText.length))) }
    LaunchedEffect(masterText) {
        if (masterValueState.text != masterText) {
            masterValueState = TextFieldValue(masterText, TextRange(masterText.length))
        }
    }
    
    // UI Theme Palette
    val darkBackground = Color(0xFF1C1B1F)
    val cardBackground = Color(0xFF2B2930)
    val dividerColor = Color(0xFF49454F)
    val primaryColor = Color(0xFF39FF14) // Neon Fluorescent Green
    val secondaryText = Color(0xFF938F99)
    val textColor = Color(0xFFE6E1E5)
    val innerDark = Color(0xFF1D1B20)

    // Option lists for Linha and Posicao
    val linhaOptions = listOf("", "L01", "L02")
    val posicaoOptions = listOf(
        "", "P01", "P02", "P03", "P04", "P05", "P06", "P07", "P08", "P09", "P10", 
        "P11", "P12", "RX", "M1", "M2", "COR"
    )

    when (currentScreen) {
        AppScreen.LOGIN -> {
            LoginScreen(
                viewModel = viewModel,
                darkBackground = darkBackground,
                cardBackground = cardBackground,
                dividerColor = dividerColor,
                primaryColor = primaryColor,
                secondaryText = secondaryText,
                textColor = textColor,
                innerDark = innerDark
            )
        }
        AppScreen.REGISTER -> {
            RegisterScreen(
                viewModel = viewModel,
                darkBackground = darkBackground,
                cardBackground = cardBackground,
                dividerColor = dividerColor,
                primaryColor = primaryColor,
                secondaryText = secondaryText,
                textColor = textColor,
                innerDark = innerDark,
                onBack = { viewModel.navigateTo(AppScreen.LOGIN) }
            )
        }
        AppScreen.MAIN_SCAN -> {
            Box(
                modifier = modifier
                    .fillMaxSize()
                    .background(darkBackground)
            ) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = darkBackground,
            contentWindowInsets = WindowInsets.safeDrawing
        ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .background(darkBackground)
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(primaryColor),
                    contentAlignment = Alignment.Center
                ) {
                    // Custom Barcode Scanner Icon with glowing red Laser line
                    Box(
                        modifier = Modifier.size(28.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        // Barcode lines
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 2.dp, vertical = 5.dp),
                            horizontalArrangement = Arrangement.spacedBy(1.5.dp, Alignment.CenterHorizontally)
                        ) {
                            val lineDarkColor = Color(0xFF002204)
                            Box(modifier = Modifier.width(2.dp).fillMaxHeight().background(lineDarkColor))
                            Box(modifier = Modifier.width(1.dp).fillMaxHeight().background(lineDarkColor))
                            Box(modifier = Modifier.width(3.dp).fillMaxHeight().background(lineDarkColor))
                            Box(modifier = Modifier.width(1.dp).fillMaxHeight().background(lineDarkColor))
                            Box(modifier = Modifier.width(2.dp).fillMaxHeight().background(lineDarkColor))
                            Box(modifier = Modifier.width(4.dp).fillMaxHeight().background(lineDarkColor))
                        }
                        // Red laser line across
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(2.5.dp)
                                .background(Color(0xFFE53935))
                        )
                    }
                }
                
                Spacer(modifier = Modifier.weight(1.0f))

                // Top Actions: Account, History, Ocultar, and Reset buttons with compact styling
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { showProfileDialog = true },
                        modifier = Modifier.testTag("account_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = "Dados da Conta",
                            tint = primaryColor
                        )
                    }
                    IconButton(
                        onClick = { showHistoryDialog = true },
                        modifier = Modifier.testTag("history_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.History,
                            contentDescription = "Histórico de Leituras",
                            tint = primaryColor
                        )
                    }
                    IconButton(
                        onClick = { isBlurred = true },
                        modifier = Modifier.testTag("ocultar_button")
                    ) {
                        Icon(
                            imageVector = if (isBlurred) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                            contentDescription = "Ocultar Tela",
                            tint = if (isBlurred) primaryColor else secondaryText
                        )
                    }
                    IconButton(
                        onClick = { showResetConfirmDialog = true },
                        modifier = Modifier.testTag("reset_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Zerar Tudo",
                            tint = Color(0xFFFFB4AB)
                        )
                    }
                    IconButton(
                        onClick = { viewModel.logout() },
                        modifier = Modifier.testTag("logout_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.ExitToApp,
                            contentDescription = "Sair da Conta",
                            tint = Color(0xFFFF8A80)
                        )
                    }
                }
            }
            // Setup Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = cardBackground),
                border = BorderStroke(1.dp, dividerColor)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // OPERADOR and DATA side-by-side with asymmetric proportion (weight 1.3 vs 0.7)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // OPERADOR (Operator - automatizado por login) - weight 1.3f
                        val operatorName = currentUser?.name ?: config.operatorId

                        Column(
                            modifier = Modifier.weight(1.3f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "OPERADOR",
                                color = primaryColor,
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(8.dp, 8.dp, 0.dp, 0.dp))
                                    .background(innerDark)
                                    .border(
                                        width = 1.dp,
                                        color = dividerColor,
                                        shape = RoundedCornerShape(8.dp, 8.dp, 0.dp, 0.dp)
                                    )
                                    .padding(horizontal = 12.dp)
                                    .testTag("operador_input"),
                                contentAlignment = Alignment.CenterStart
                            ) {
                                Text(
                                    text = operatorName.ifEmpty { "Selecione" },
                                    color = if (operatorName.isEmpty()) secondaryText else textColor,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }

                        // DATA (System live date displayed beautifully) - weight 0.7f
                        Column(
                            modifier = Modifier.weight(0.7f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "DATA",
                                color = primaryColor,
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(8.dp, 8.dp, 0.dp, 0.dp))
                                    .background(innerDark)
                                    .border(
                                        width = 1.dp,
                                        color = dividerColor,
                                        shape = RoundedCornerShape(8.dp, 8.dp, 0.dp, 0.dp)
                                    )
                                    .padding(horizontal = 12.dp),
                                contentAlignment = Alignment.CenterStart
                            ) {
                                Text(
                                    text = currentDateString,
                                    color = textColor,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }

                    // Linha and POS custom select dropdowns side-by-side
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // LINHA Dropdown
                        var linhaExpanded by remember { mutableStateOf(false) }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "LINHA",
                                color = primaryColor,
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(innerDark)
                                    .border(1.dp, dividerColor, RoundedCornerShape(8.dp))
                                    .clickable { linhaExpanded = true }
                                    .padding(horizontal = 12.dp),
                                contentAlignment = Alignment.CenterStart
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = if (config.linha.isEmpty()) "[Vazia]" else config.linha,
                                        color = if (config.linha.isEmpty()) secondaryText else textColor,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                    Icon(
                                        imageVector = Icons.Default.ArrowDropDown,
                                        contentDescription = "Arrow Drop Down",
                                        tint = secondaryText
                                    )
                                }
                                DropdownMenu(
                                    expanded = linhaExpanded,
                                    onDismissRequest = { linhaExpanded = false },
                                    modifier = Modifier
                                        .background(cardBackground)
                                        .border(1.dp, dividerColor)
                                ) {
                                    linhaOptions.forEach { option ->
                                        DropdownMenuItem(
                                            text = {
                                                Text(
                                                    text = if (option.isEmpty()) "[Vazia]" else option,
                                                    color = if (option.isEmpty()) secondaryText else textColor,
                                                    fontSize = 12.sp
                                                )
                                            },
                                            onClick = {
                                                viewModel.setLinha(option)
                                                linhaExpanded = false
                                            }
                                        )
                                    }
                                }
                            }
                        }

                        // POS (Position) Dropdown
                        var posExpanded by remember { mutableStateOf(false) }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "POSIÇÃO",
                                color = primaryColor,
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(innerDark)
                                    .border(1.dp, dividerColor, RoundedCornerShape(8.dp))
                                    .clickable { posExpanded = true }
                                    .padding(horizontal = 12.dp),
                                contentAlignment = Alignment.CenterStart
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = if (config.posicao.isEmpty()) "[Vazia]" else config.posicao,
                                        color = if (config.posicao.isEmpty()) secondaryText else textColor,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                    Icon(
                                        imageVector = Icons.Default.ArrowDropDown,
                                        contentDescription = "Arrow Drop Down",
                                        tint = secondaryText
                                    )
                                }
                                DropdownMenu(
                                    expanded = posExpanded,
                                    onDismissRequest = { posExpanded = false },
                                    modifier = Modifier
                                        .background(cardBackground)
                                        .border(1.dp, dividerColor)
                                ) {
                                    posicaoOptions.forEach { option ->
                                        DropdownMenuItem(
                                            text = {
                                                Text(
                                                    text = if (option.isEmpty()) "[Vazia]" else option,
                                                    color = textColor,
                                                    fontSize = 12.sp
                                                )
                                            },
                                            onClick = {
                                                viewModel.setPosicao(option)
                                                posExpanded = false
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Mood Selector / Barra de Humor Card
            val moodIcons = listOf(
                Icons.Outlined.SentimentVeryDissatisfied,
                Icons.Outlined.SentimentDissatisfied,
                Icons.Outlined.SentimentNeutral,
                Icons.Outlined.SentimentSatisfied,
                Icons.Outlined.SentimentVerySatisfied
            )
            val moodColors = listOf(
                Color(0xFFE53935), // Red
                Color(0xFFFB8C00), // Orange
                Color(0xFFFDD835), // Yellow
                Color(0xFF7CB342), // Light Green
                Color(0xFF39FF14)  // Vibrant Neon Green
            )
            val moodLabels = listOf("Péssimo", "Ruim", "Normal", "Bom", "Excelente")
            
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("mood_bar_card"),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = cardBackground),
                border = BorderStroke(1.dp, dividerColor)
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "ACOMPANHAMENTO DE HUMOR",
                            color = primaryColor,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                        Text(
                            text = moodLabels[selectedMood],
                            color = moodColors[selectedMood],
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        moodIcons.forEachIndexed { index, icon ->
                            val isSelected = selectedMood == index
                            val activeColor = moodColors[index]
                            val iconColor = if (isSelected) activeColor else Color(0x4DFFFFFF) // dimmed off grey
                            val borderColor = if (isSelected) activeColor else Color(0x1AFFFFFF) // very subtle border when off
                            val bgColor = if (isSelected) activeColor.copy(alpha = 0.15f) else Color.Transparent
                            
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(bgColor)
                                    .border(
                                        width = if (isSelected) 2.dp else 1.dp,
                                        color = borderColor,
                                        shape = CircleShape
                                    )
                                    .clickable { selectedMood = index }
                                    .testTag("mood_option_$index"),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = moodLabels[index],
                                    tint = iconColor,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Counting Display Card
            val cardGlow = Brush.radialGradient(
                colors = listOf(primaryColor.copy(alpha = 0.15f), Color.Transparent),
                radius = 400f
            )
            
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1.0f),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = cardBackground),
                border = BorderStroke(1.dp, primaryColor.copy(alpha = 0.2f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(cardGlow)
                        .padding(12.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.SpaceBetween,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Top row with Title at start and Mood & Active Time indicators at end
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Text(
                                text = "LEITURAS TOTAIS",
                                color = primaryColor,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 2.sp,
                                modifier = Modifier.padding(top = 4.dp)
                            )

                            Column(
                                horizontalAlignment = Alignment.End,
                                verticalArrangement = Arrangement.spacedBy(1.dp)
                            ) {
                                val idx = selectedMood.coerceIn(0, 4)
                                Icon(
                                    imageVector = moodIcons[idx],
                                    contentDescription = moodLabels[idx],
                                    tint = moodColors[idx],
                                    modifier = Modifier.size(34.dp)
                                )
                                Text(
                                    text = clockTime,
                                    color = primaryColor,
                                    fontSize = 17.sp,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.testTag("system_clock_totals_card")
                                )
                                val statusText = if (config.isRunning) "ATIVO" else "PAUSADO"
                                val statusColor = if (config.isRunning) primaryColor else Color(0xFFFF9800)
                                Text(
                                    text = statusText,
                                    color = statusColor,
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.sp
                                )
                            }
                        }

                        // Monospace Counter with Glow (polished 56.sp size)
                        val counterString = "%06d".format(uniqueCount)
                        Text(
                            text = counterString,
                            color = Color.White,
                            fontSize = 56.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 0.dp)
                        )

                        // Entrega Progress Section
                        val safeMeta = maxOf(config.meta, 1)
                        val progressFraction = (uniqueCount.toFloat() / safeMeta.toFloat()).coerceIn(0f, 1f)
                        val displayPercentage = (progressFraction * 100f)

                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Bottom
                              ) {
                                Text(
                                    text = "ENTREGA",
                                    color = secondaryText,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.sp
                                )
                                Row(verticalAlignment = Alignment.Bottom) {
                                    Text(
                                        text = "%.1f".format(displayPercentage),
                                        color = primaryColor,
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "%",
                                        color = primaryColor,
                                        fontSize = 13.sp,
                                        modifier = Modifier.padding(bottom = 2.dp, start = 1.dp)
                                    )
                                }
                            }
                            
                            // Progress Bar
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(CircleShape)
                                    .background(dividerColor)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxHeight()
                                        .fillMaxWidth(progressFraction)
                                        .clip(CircleShape)
                                        .background(primaryColor)
                                )
                            }
                        }
                    }
                }
            }

            // Bottom Meta/Master Section
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = cardBackground),
                border = BorderStroke(1.dp, dividerColor)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Meta & Master Inputs
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // META
                        Column {
                            Text(
                                text = "META",
                                color = primaryColor,
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                BasicTextField(
                                    value = metaValueState,
                                    onValueChange = { newValue ->
                                        val filtered = newValue.text.filter { it.isDigit() }.take(8)
                                        metaValueState = TextFieldValue(filtered, TextRange(filtered.length))
                                        viewModel.setMeta(filtered)
                                    },
                                    textStyle = TextStyle(
                                        color = textColor,
                                        fontSize = 13.sp,
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    keyboardOptions = KeyboardOptions(
                                        keyboardType = KeyboardType.Number,
                                        imeAction = ImeAction.Next
                                    ),
                                    singleLine = true,
                                    modifier = Modifier
                                        .width(76.dp)
                                        .testTag("meta_input"),
                                    decorationBox = @Composable { innerTextField: @Composable () -> Unit ->
                                        if (config.meta == 0) {
                                            Text(
                                                text = "0",
                                                color = secondaryText,
                                                fontSize = 13.sp,
                                                fontFamily = FontFamily.Monospace,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                        innerTextField()
                                    }
                                )
                            }
                        }
                        
                        // Separator line
                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .height(24.dp)
                                .background(dividerColor)
                        )

                        // MASTER
                        Column {
                            Text(
                                text = "MASTER",
                                color = primaryColor,
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                BasicTextField(
                                    value = masterValueState,
                                    onValueChange = { newValue ->
                                        val filtered = newValue.text.filter { it.isDigit() }.take(2)
                                        masterValueState = TextFieldValue(filtered, TextRange(filtered.length))
                                        viewModel.setMaster(filtered)
                                    },
                                    textStyle = TextStyle(
                                        color = textColor,
                                        fontSize = 13.sp,
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    keyboardOptions = KeyboardOptions(
                                        keyboardType = KeyboardType.Number,
                                        imeAction = ImeAction.Done
                                    ),
                                    keyboardActions = KeyboardActions(
                                        onDone = { focusManager.clearFocus() }
                                    ),
                                    singleLine = true,
                                    modifier = Modifier
                                        .width(28.dp)
                                        .testTag("master_input"),
                                    decorationBox = @Composable { innerTextField: @Composable () -> Unit ->
                                        if (config.master == 0) {
                                            Text(
                                                text = "0",
                                                color = secondaryText,
                                                fontSize = 13.sp,
                                                fontFamily = FontFamily.Monospace,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                        innerTextField()
                                    }
                                )
                            }
                        }
                    }

                    // Clock & Circular Play/Pause button
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Clock time
                        Column(
                            horizontalAlignment = Alignment.End
                        ) {
                            Text(
                                text = clockTime,
                                color = textColor,
                                fontSize = 13.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.testTag("system_clock")
                            )
                            Text(
                                text = "TEMPO ATIVO",
                                color = secondaryText,
                                fontSize = 7.sp,
                                letterSpacing = 1.sp
                            )
                        }

                        // Play/Pause button: green in play, orange in pause
                        val playPauseBg = if (config.isRunning) Color(0xFF39FF14) else Color(0xFFFF9800)
                        val playPauseContent = if (config.isRunning) Color(0xFF002204) else Color(0xFF3B1E00)

                        Box(
                            modifier = Modifier
                                .shadow(4.dp, CircleShape)
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(playPauseBg)
                                .clickable { viewModel.toggleRunning() }
                                .testTag("play_pause_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            if (config.isRunning) {
                                // Draw elegant custom double vertical Bars for Pause
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .width(3.dp)
                                            .height(12.dp)
                                            .clip(RoundedCornerShape(1f))
                                            .background(playPauseContent)
                                    )
                                    Box(
                                        modifier = Modifier
                                            .width(3.dp)
                                            .height(12.dp)
                                            .clip(RoundedCornerShape(1f))
                                            .background(playPauseContent)
                                    )
                                }
                            } else {
                                Icon(
                                    imageVector = Icons.Default.PlayArrow,
                                    contentDescription = "Play",
                                    tint = playPauseContent,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Pure Black Privacy Screen with Pin Unlock Keypad
    if (isBlurred) {
        var pinInput by remember { mutableStateOf("") }
        var showIncorrectFeedback by remember { mutableStateOf(false) }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF000000)) // Pure total darkness pitch-black
                .clickable { /* Prevents dismissal by simple clicks */ }
                .testTag("privacy_blackout_overlay"),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(24.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(32.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = "Tela Bloqueada por Privacidade",
                    tint = primaryColor.copy(alpha = 0.4f),
                    modifier = Modifier.size(48.dp)
                )

                Text(
                    text = "TELA CONFIGURADA EM PRIVACIDADE",
                    color = Color.White.copy(alpha = 0.7f),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                    textAlign = TextAlign.Center
                )

                // PIN indicators (represented by dots)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(4) { idx ->
                        val filled = idx < pinInput.length
                        Box(
                            modifier = Modifier
                                .size(16.dp)
                                .clip(CircleShape)
                                .background(
                                    if (showIncorrectFeedback) Color(0xFFFF5252)
                                    else if (filled) primaryColor else Color(0x33FFFFFF)
                                )
                                .border(1.dp, Color.White.copy(alpha = 0.1f), CircleShape)
                        )
                    }
                }

                if (showIncorrectFeedback) {
                    Text(
                        text = "PIN Incorreto",
                        color = Color(0xFFFF5252),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Discrete Dark Keypad
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    val keys = listOf(
                        listOf("1", "2", "3"),
                        listOf("4", "5", "6"),
                        listOf("7", "8", "9"),
                        listOf("C", "0", "⌫")
                    )

                    keys.forEach { rowKeys ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(20.dp),
                            verticalAlignment = Alignment.CenterVertically
                                ) {
                                    rowKeys.forEach { key ->
                                        Box(
                                            modifier = Modifier
                                                .size(60.dp)
                                                .clip(CircleShape)
                                                .background(Color(0xFF1E1E1E))
                                                .border(1.dp, Color.White.copy(alpha = 0.05f), CircleShape)
                                                .clickable {
                                                    showIncorrectFeedback = false
                                                    when (key) {
                                                        "C" -> pinInput = ""
                                                        "⌫" -> if (pinInput.isNotEmpty()) pinInput = pinInput.dropLast(1)
                                                        else -> {
                                                            if (pinInput.length < 4) {
                                                                val nextPin = pinInput + key
                                                                pinInput = nextPin
                                                                if (nextPin.length == 4) {
                                                                    // Check current user's PIN to unlock
                                                                    val correctPin = currentUser?.pin ?: "1234"
                                                                    if (nextPin == correctPin) {
                                                                        isBlurred = false
                                                                        pinInput = ""
                                                                    } else {
                                                                        showIncorrectFeedback = true
                                                                        pinInput = ""
                                                                    }
                                                                }
                                                            }
                                                        }
                                                    }
                                                },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = key,
                                                color = if (key == "C" || key == "⌫") primaryColor.copy(alpha = 0.8f) else Color.White,
                                                fontSize = 18.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Sair da Conta (Logout) button to allow recovery or escape
                        TextButton(
                            onClick = {
                                viewModel.logout()
                                isBlurred = false
                                pinInput = ""
                            },
                            colors = ButtonDefaults.textButtonColors(contentColor = Color(0xFFFF5252))
                        ) {
                            Text("Sair da Conta (Logout)", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }

            // Reset Confirmation Dialog Popup
            if (showResetConfirmDialog) {
                AlertDialog(
                    onDismissRequest = { showResetConfirmDialog = false },
                    title = {
                        Text(
                            text = "Zerar Leituras e Campos?",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                    },
                    text = {
                        Text(
                            text = "Esta ação salvará o seu progresso diário no Histórico de Leituras e redefinirá os campos e leituras. Deseja continuar?",
                            color = Color(0xFFE6E1E5),
                            fontSize = 14.sp
                        )
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                viewModel.saveSessionToHistory(selectedMood)
                                viewModel.resetAllState()
                                showResetConfirmDialog = false
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = primaryColor,
                                contentColor = Color(0xFF002204)
                            )
                        ) {
                            Text("Sim, Zerar", fontWeight = FontWeight.Bold)
                        }
                    },
                    dismissButton = {
                        TextButton(
                            onClick = { showResetConfirmDialog = false },
                            colors = ButtonDefaults.textButtonColors(contentColor = primaryColor)
                        ) {
                            Text("Cancelar")
                        }
                    },
                    containerColor = Color(0xFF2B2930),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.testTag("reset_confirm_dialog")
                )
            }

            // Profile and Unified User Database Management Dialog
            if (showProfileDialog) {
                ProfileAndUserManagementDialog(
                    viewModel = viewModel,
                    cardBackground = cardBackground,
                    dividerColor = dividerColor,
                    primaryColor = primaryColor,
                    secondaryText = secondaryText,
                    textColor = textColor,
                    innerDark = innerDark,
                    onDismiss = { showProfileDialog = false }
                )
            }

            // Reader History Dialog
            if (showHistoryDialog) {
                HistoryLogDialog(
                    viewModel = viewModel,
                    cardBackground = cardBackground,
                    dividerColor = dividerColor,
                    primaryColor = primaryColor,
                    secondaryText = secondaryText,
                    textColor = textColor,
                    innerDark = innerDark,
                    onDismiss = { showHistoryDialog = false }
                )
            }
        } // Close MAIN_SCAN Box
    } // Close MAIN_SCAN branch
} // Close when(currentScreen) block
} // Close ScanScreen function block


// ==========================================
// COMPOSABLES SECTION
// ==========================================

@Composable
fun LoginScreen(
    viewModel: ScanViewModel,
    darkBackground: Color,
    cardBackground: Color,
    dividerColor: Color,
    primaryColor: Color,
    secondaryText: Color,
    textColor: Color,
    innerDark: Color
) {
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf("") }
    var showForgotPassword by remember { mutableStateOf(false) }

    if (showForgotPassword) {
        ForgotPasswordDialog(
            viewModel = viewModel,
            cardBackground = cardBackground,
            dividerColor = dividerColor,
            primaryColor = primaryColor,
            secondaryText = secondaryText,
            textColor = textColor,
            innerDark = innerDark,
            onDismiss = { showForgotPassword = false }
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(darkBackground)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .statusBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Spacer(modifier = Modifier.weight(1f))

            // Logo & Application Name styled asymmetrically side-by-side (centered)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(primaryColor),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier.size(44.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 3.dp, vertical = 7.dp),
                            horizontalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterHorizontally)
                        ) {
                            val lineDarkColor = Color(0xFF002204)
                            Box(modifier = Modifier.width(2.5.dp).fillMaxHeight().background(lineDarkColor))
                            Box(modifier = Modifier.width(1.5.dp).fillMaxHeight().background(lineDarkColor))
                            Box(modifier = Modifier.width(3.5.dp).fillMaxHeight().background(lineDarkColor))
                            Box(modifier = Modifier.width(1.dp).fillMaxHeight().background(lineDarkColor))
                            Box(modifier = Modifier.width(2.5.dp).fillMaxHeight().background(lineDarkColor))
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(3.5.dp)
                                .background(Color(0xFFE53935))
                        )
                    }
                }

                Spacer(modifier = Modifier.width(16.dp))

                Column(
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                    horizontalAlignment = Alignment.Start
                ) {
                    Text(
                        text = "PDA Counter",
                        color = textColor,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-0.5).sp
                    )

                    Text(
                        text = "Coletor PDA Newland MT90",
                        color = secondaryText,
                        fontSize = 13.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Credentials Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = cardBackground),
                border = BorderStroke(1.dp, dividerColor)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "ACESSO",
                        color = primaryColor,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )

                    OutlinedTextField(
                        value = username,
                        onValueChange = { username = it },
                        label = { Text("Nome de Usuário", color = secondaryText) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = textColor,
                            unfocusedTextColor = textColor,
                            focusedBorderColor = primaryColor,
                            unfocusedBorderColor = dividerColor,
                            focusedLabelColor = primaryColor,
                            unfocusedLabelColor = secondaryText
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("Senha", color = secondaryText) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = textColor,
                            unfocusedTextColor = textColor,
                            focusedBorderColor = primaryColor,
                            unfocusedBorderColor = dividerColor,
                            focusedLabelColor = primaryColor,
                            unfocusedLabelColor = secondaryText
                        ),
                        visualTransformation = androidx.compose.ui.text.input.PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (errorMsg.isNotEmpty()) {
                        Text(
                            text = errorMsg,
                            color = Color(0xFFFFB4AB),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    Button(
                        onClick = {
                            viewModel.login(
                                username = username,
                                password = password,
                                onSuccess = { errorMsg = "" },
                                onError = { errorMsg = it }
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = primaryColor),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Text(
                            text = "ENTRAR",
                            color = Color(0xFF002204),
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Additional Links
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = { viewModel.navigateTo(AppScreen.REGISTER) },
                    colors = ButtonDefaults.textButtonColors(contentColor = primaryColor)
                ) {
                    Text("Cadastrar usuário", fontSize = 13.sp)
                }

                TextButton(
                    onClick = { showForgotPassword = true },
                    colors = ButtonDefaults.textButtonColors(contentColor = primaryColor)
                ) {
                    Text("Esqueci minha senha", fontSize = 13.sp)
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            // Version number at the very bottom
            Text(
                text = "Versão 1.5.0",
                color = secondaryText,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(bottom = 8.dp)
            )
        }
    }
}

@Composable
fun ForgotPasswordDialog(
    viewModel: ScanViewModel,
    cardBackground: Color,
    dividerColor: Color,
    primaryColor: Color,
    secondaryText: Color,
    textColor: Color,
    innerDark: Color,
    onDismiss: () -> Unit
) {
    var username by remember { mutableStateOf("") }
    var pin by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var msg by remember { mutableStateOf("") }
    var isSuccess by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Recuperar Senha",
                color = textColor,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Utilize seu PIN de 4 dígitos cadastrado para criar uma nova senha de acesso.",
                    color = secondaryText,
                    fontSize = 12.sp
                )

                OutlinedTextField(
                    value = username,
                    onValueChange = { username = it },
                    label = { Text("Nome de Usuário", color = secondaryText) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = textColor,
                        unfocusedTextColor = textColor,
                        focusedBorderColor = primaryColor,
                        unfocusedBorderColor = dividerColor,
                        focusedLabelColor = primaryColor,
                        unfocusedLabelColor = secondaryText
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = pin,
                    onValueChange = { if (it.length <= 4 && it.all { c -> c.isDigit() }) pin = it },
                    label = { Text("PIN de Desbloqueio (4 dígitos)", color = secondaryText) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = textColor,
                        unfocusedTextColor = textColor,
                        focusedBorderColor = primaryColor,
                        unfocusedBorderColor = dividerColor,
                        focusedLabelColor = primaryColor,
                        unfocusedLabelColor = secondaryText
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = newPassword,
                    onValueChange = { newPassword = it },
                    label = { Text("Nova Senha", color = secondaryText) },
                    singleLine = true,
                    visualTransformation = androidx.compose.ui.text.input.PasswordVisualTransformation(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = textColor,
                        unfocusedTextColor = textColor,
                        focusedBorderColor = primaryColor,
                        unfocusedBorderColor = dividerColor,
                        focusedLabelColor = primaryColor,
                        unfocusedLabelColor = secondaryText
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                if (msg.isNotEmpty()) {
                    Text(
                        text = msg,
                        color = if (isSuccess) primaryColor else Color(0xFFFFB4AB),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    viewModel.forgotPassword(
                        username = username,
                        pin = pin,
                        newPass = newPassword,
                        onSuccess = {
                            msg = "Senha redefinida com sucesso!"
                            isSuccess = true
                        },
                        onError = {
                            msg = it
                            isSuccess = false
                        }
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = primaryColor),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("Redefinir Senha", color = Color(0xFF002204), fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                colors = ButtonDefaults.textButtonColors(contentColor = primaryColor)
            ) {
                Text("Fechar")
            }
        },
        containerColor = cardBackground,
        shape = RoundedCornerShape(16.dp)
    )
}

@Composable
fun RegisterScreen(
    viewModel: ScanViewModel,
    darkBackground: Color,
    cardBackground: Color,
    dividerColor: Color,
    primaryColor: Color,
    secondaryText: Color,
    textColor: Color,
    innerDark: Color,
    onBack: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var role by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var accountType by remember { mutableStateOf("OPER") } // "OPER" or "ADMIN"
    var password by remember { mutableStateOf("") }
    var pin by remember { mutableStateOf("") }
    var equipe by remember { mutableStateOf("") }
    var tecnico by remember { mutableStateOf("") }
    var supervisor by remember { mutableStateOf("") }
    var equipeExpanded by remember { mutableStateOf(false) }
    var msg by remember { mutableStateOf("") }
    var isSuccess by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(darkBackground)
            .padding(24.dp)
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Start
            ) {
                IconButton(onClick = onBack) {
                    Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Voltar", tint = primaryColor)
                }
                Text(
                    text = "Cadastro de Conta",
                    color = textColor,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(start = 8.dp)
                )
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = cardBackground),
                border = BorderStroke(1.dp, dividerColor)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "DADOS PESSOAIS E SEGURANÇA",
                        color = primaryColor,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )

                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Nome Completo", color = secondaryText) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = textColor,
                            unfocusedTextColor = textColor,
                            focusedBorderColor = primaryColor,
                            unfocusedBorderColor = dividerColor,
                            focusedLabelColor = primaryColor,
                            unfocusedLabelColor = secondaryText
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = role,
                        onValueChange = { role = it },
                        label = { Text("Função", color = secondaryText) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = textColor,
                            unfocusedTextColor = textColor,
                            focusedBorderColor = primaryColor,
                            unfocusedBorderColor = dividerColor,
                            focusedLabelColor = primaryColor,
                            unfocusedLabelColor = secondaryText
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("E-mail", color = secondaryText) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = textColor,
                            unfocusedTextColor = textColor,
                            focusedBorderColor = primaryColor,
                            unfocusedBorderColor = dividerColor,
                            focusedLabelColor = primaryColor,
                            unfocusedLabelColor = secondaryText
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Tipo de Conta: Row of Choices
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "TIPO DE CONTA",
                            color = primaryColor,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            listOf("OPER", "ADMIN").forEach { type ->
                                val selected = accountType == type
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(44.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (selected) primaryColor.copy(alpha = 0.2f) else innerDark)
                                        .border(
                                            width = if (selected) 2.dp else 1.dp,
                                            color = if (selected) primaryColor else dividerColor,
                                            shape = RoundedCornerShape(8.dp)
                                        )
                                        .clickable { accountType = type },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = if (type == "OPER") "Operador (OPER)" else "Administrador (ADMIN)",
                                        color = if (selected) primaryColor else textColor,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }

                    // Equipe Selector Dropdown (Equipe A Diurna, Equipe B Noturna, Equipe C Diurna, Equipe D Noturna, ADM Diurna)
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "EQUIPE",
                            color = primaryColor,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(innerDark)
                                .border(1.dp, dividerColor, RoundedCornerShape(8.dp))
                                .clickable { equipeExpanded = true }
                                .padding(horizontal = 16.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (equipe.isEmpty()) "Selecione a Equipe" else equipe,
                                    color = if (equipe.isEmpty()) secondaryText else textColor,
                                    fontSize = 14.sp
                                )
                                Icon(
                                    imageVector = Icons.Default.ArrowDropDown,
                                    contentDescription = null,
                                    tint = primaryColor
                                )
                            }
                            
                            DropdownMenu(
                                expanded = equipeExpanded,
                                onDismissRequest = { equipeExpanded = false },
                                modifier = Modifier
                                    .fillMaxWidth(0.85f)
                                    .background(cardBackground)
                                    .border(1.dp, dividerColor, RoundedCornerShape(8.dp))
                            ) {
                                val options = listOf(
                                    "Equipe A Diurna",
                                    "Equipe B Noturna",
                                    "Equipe C Diurna",
                                    "Equipe D Noturna",
                                    "ADM Diurna"
                                )
                                options.forEach { option ->
                                    DropdownMenuItem(
                                        text = { Text(option, color = textColor, fontSize = 14.sp) },
                                        onClick = {
                                            equipe = option
                                            equipeExpanded = false
                                            
                                            // Auto-fill Técnico & Supervisor
                                            when (option) {
                                                "Equipe A Diurna" -> {
                                                    tecnico = "Fernando"
                                                    supervisor = "Rodrigo"
                                                }
                                                "Equipe B Noturna" -> {
                                                    tecnico = "Dileno"
                                                    supervisor = "Mota"
                                                }
                                                "Equipe C Diurna" -> {
                                                    tecnico = "Bastos"
                                                    supervisor = "Sérgio"
                                                }
                                                "Equipe D Noturna" -> {
                                                    tecnico = "Jeferson"
                                                    supervisor = "Adriano"
                                                }
                                                else -> {
                                                    tecnico = ""
                                                    supervisor = ""
                                                }
                                            }
                                        }
                                    )
                                }
                            }
                        }
                    }

                    // Técnico Field (Autofilled & displayed as clearly visible)
                    OutlinedTextField(
                        value = tecnico,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Técnico (Preenchido Automatically)", color = secondaryText) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = textColor,
                            unfocusedTextColor = textColor,
                            focusedBorderColor = primaryColor,
                            unfocusedBorderColor = dividerColor,
                            focusedLabelColor = primaryColor,
                            unfocusedLabelColor = secondaryText,
                            focusedContainerColor = innerDark.copy(alpha = 0.3f),
                            unfocusedContainerColor = innerDark.copy(alpha = 0.3f)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Supervisor Field (Autofilled & displayed as clearly visible)
                    OutlinedTextField(
                        value = supervisor,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Supervisor (Preenchido Automatically)", color = secondaryText) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = textColor,
                            unfocusedTextColor = textColor,
                            focusedBorderColor = primaryColor,
                            unfocusedBorderColor = dividerColor,
                            focusedLabelColor = primaryColor,
                            unfocusedLabelColor = secondaryText,
                            focusedContainerColor = innerDark.copy(alpha = 0.3f),
                            unfocusedContainerColor = innerDark.copy(alpha = 0.3f)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("Senha", color = secondaryText) },
                        singleLine = true,
                        visualTransformation = androidx.compose.ui.text.input.PasswordVisualTransformation(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = textColor,
                            unfocusedTextColor = textColor,
                            focusedBorderColor = primaryColor,
                            unfocusedBorderColor = dividerColor,
                            focusedLabelColor = primaryColor,
                            unfocusedLabelColor = secondaryText
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = pin,
                        onValueChange = { if (it.length <= 4 && it.all { c -> c.isDigit() }) pin = it },
                        label = { Text("PIN de Desbloqueio (4 dígitos)", color = secondaryText) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = textColor,
                            unfocusedTextColor = textColor,
                            focusedBorderColor = primaryColor,
                            unfocusedBorderColor = dividerColor,
                            focusedLabelColor = primaryColor,
                            unfocusedLabelColor = secondaryText
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (msg.isNotEmpty()) {
                        Text(
                            text = msg,
                            color = if (isSuccess) primaryColor else Color(0xFFFFB4AB),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    Button(
                        onClick = {
                            viewModel.registerUser(
                                name = name,
                                role = role,
                                email = email,
                                accountType = accountType,
                                password = password,
                                pin = pin,
                                equipe = equipe,
                                tecnico = tecnico,
                                supervisor = supervisor,
                                onSuccess = {
                                    msg = "Cadastro realizado! Voltando ao login em instantes..."
                                    isSuccess = true
                                    name = ""
                                    role = ""
                                    email = ""
                                    password = ""
                                    pin = ""
                                    equipe = ""
                                    tecnico = ""
                                    supervisor = ""
                                },
                                onError = {
                                    msg = it
                                    isSuccess = false
                                }
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = primaryColor),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Text(
                            text = "CADASTRAR E SALVAR",
                            color = Color(0xFF002204),
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ProfileAndUserManagementDialog(
    viewModel: ScanViewModel,
    cardBackground: Color,
    dividerColor: Color,
    primaryColor: Color,
    secondaryText: Color,
    textColor: Color,
    innerDark: Color,
    onDismiss: () -> Unit
) {
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val allUsers by viewModel.allUsers.collectAsStateWithLifecycle()

    var activeTab by remember { mutableStateOf("PROFILE") } // "PROFILE" or "ADMIN_USERS"
    
    var editingUser by remember { mutableStateOf<User?>(null) }
    var showAddUserForm by remember { mutableStateOf(false) }

    var dialogMsg by remember { mutableStateOf("") }
    var isSuccessMsg by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = null,
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 500.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if (currentUser?.accountType == "ADMIN") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TabSelectionButton(
                            text = "Meus Dados",
                            selected = activeTab == "PROFILE",
                            onClick = {
                                activeTab = "PROFILE"
                                editingUser = null
                                showAddUserForm = false
                                dialogMsg = ""
                            },
                            primaryColor = primaryColor,
                            textColor = textColor,
                            modifier = Modifier.weight(1f)
                        )
                        TabSelectionButton(
                            text = "Gerenciar Contas",
                            selected = activeTab == "ADMIN_USERS",
                            onClick = {
                                activeTab = "ADMIN_USERS"
                                editingUser = null
                                showAddUserForm = false
                                dialogMsg = ""
                            },
                            primaryColor = primaryColor,
                            textColor = textColor,
                            modifier = Modifier.weight(1f)
                        )
                    }
                } else {
                    Text(
                        text = "Configurações da Conta",
                        color = textColor,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                }

                if (activeTab == "PROFILE") {
                    currentUser?.let { user ->
                        var nameInput by remember { mutableStateOf(user.name) }
                        var roleInput by remember { mutableStateOf(user.role) }
                        var emailInput by remember { mutableStateOf(user.email) }
                        var passwordInput by remember { mutableStateOf(user.password) }
                        var pinInput by remember { mutableStateOf(user.pin) }

                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                text = "DADOS CADASTRAIS",
                                color = primaryColor,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )

                            OutlinedTextField(
                                value = nameInput,
                                onValueChange = { nameInput = it },
                                label = { Text("Nome", color = secondaryText) },
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = textColor,
                                    unfocusedTextColor = textColor,
                                    focusedBorderColor = primaryColor,
                                    unfocusedBorderColor = dividerColor,
                                    focusedLabelColor = primaryColor
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )

                            OutlinedTextField(
                                value = roleInput,
                                onValueChange = { roleInput = it },
                                label = { Text("Função", color = secondaryText) },
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = textColor,
                                    unfocusedTextColor = textColor,
                                    focusedBorderColor = primaryColor,
                                    unfocusedBorderColor = dividerColor,
                                    focusedLabelColor = primaryColor
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )

                            OutlinedTextField(
                                value = emailInput,
                                onValueChange = { emailInput = it },
                                label = { Text("E-mail", color = secondaryText) },
                                singleLine = true,
                                enabled = false,
                                colors = OutlinedTextFieldDefaults.colors(
                                    disabledTextColor = secondaryText,
                                    disabledBorderColor = dividerColor,
                                    disabledLabelColor = secondaryText
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )

                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "SEGURANÇA (ALTERAR SENHA E PIN)",
                                color = primaryColor,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )

                            OutlinedTextField(
                                value = passwordInput,
                                onValueChange = { passwordInput = it },
                                label = { Text("Senha de Acesso", color = secondaryText) },
                                singleLine = true,
                                visualTransformation = androidx.compose.ui.text.input.PasswordVisualTransformation(),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = textColor,
                                    unfocusedTextColor = textColor,
                                    focusedBorderColor = primaryColor,
                                    unfocusedBorderColor = dividerColor,
                                    focusedLabelColor = primaryColor
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )

                            OutlinedTextField(
                                value = pinInput,
                                onValueChange = { if (it.length <= 4 && it.all { c -> c.isDigit() }) pinInput = it },
                                label = { Text("PIN de Desbloqueio (4 dígitos)", color = secondaryText) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = textColor,
                                    unfocusedTextColor = textColor,
                                    focusedBorderColor = primaryColor,
                                    unfocusedBorderColor = dividerColor,
                                    focusedLabelColor = primaryColor
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )

                            if (dialogMsg.isNotEmpty()) {
                                Text(
                                    text = dialogMsg,
                                    color = if (isSuccessMsg) primaryColor else Color(0xFFFFB4AB),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }

                            Button(
                                onClick = {
                                    val updatedUser = user.copy(
                                        name = nameInput.trim(),
                                        role = roleInput.trim(),
                                        password = passwordInput,
                                        pin = pinInput
                                    )
                                    viewModel.updateUserData(
                                        user = updatedUser,
                                        onSuccess = {
                                            dialogMsg = "Dados cadastrais atualizados com sucesso!"
                                            isSuccessMsg = true
                                        },
                                        onError = {
                                            dialogMsg = it
                                            isSuccessMsg = false
                                        }
                                    )
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = primaryColor),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 8.dp)
                            ) {
                                Text("SALVAR ALTERAÇÕES", color = Color(0xFF002204), fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                } else if (activeTab == "ADMIN_USERS") {
                    if (editingUser == null && !showAddUserForm) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "CONTA ADMIN: USUÁRIOS (${allUsers.size})",
                                    color = primaryColor,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )

                                Button(
                                    onClick = {
                                        dialogMsg = ""
                                        showAddUserForm = true
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = primaryColor),
                                    shape = RoundedCornerShape(6.dp),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                    modifier = Modifier.height(30.dp)
                                ) {
                                    Icon(Icons.Default.Add, contentDescription = "Add", tint = Color(0xFF002204), modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Novo", color = Color(0xFF002204), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(max = 280.dp)
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    allUsers.forEach { user ->
                                        Card(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable {
                                                    dialogMsg = ""
                                                    editingUser = user
                                                },
                                            colors = CardDefaults.cardColors(containerColor = innerDark),
                                            border = BorderStroke(1.dp, dividerColor)
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(12.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = user.name,
                                                        color = textColor,
                                                        fontSize = 13.sp,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                    Text(
                                                        text = "${user.role} • ${user.email}",
                                                        color = secondaryText,
                                                        fontSize = 11.sp
                                                    )
                                                }
                                                
                                                val labelBg = if (user.accountType == "ADMIN") primaryColor.copy(alpha = 0.2f) else dividerColor.copy(alpha = 0.3f)
                                                val labelColor = if (user.accountType == "ADMIN") primaryColor else secondaryText
                                                
                                                Box(
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(4.dp))
                                                        .background(labelBg)
                                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                                ) {
                                                    Text(
                                                        text = user.accountType,
                                                        color = labelColor,
                                                        fontSize = 9.sp,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    } else if (showAddUserForm) {
                        var newName by remember { mutableStateOf("") }
                        var newRole by remember { mutableStateOf("") }
                        var newEmail by remember { mutableStateOf("") }
                        var newType by remember { mutableStateOf("OPER") }
                        var newPassword by remember { mutableStateOf("") }
                        var newPin by remember { mutableStateOf("") }
                        var newEquipe by remember { mutableStateOf("") }
                        var newTecnico by remember { mutableStateOf("") }
                        var newSupervisor by remember { mutableStateOf("") }
                        var newEquipeExpanded by remember { mutableStateOf(false) }

                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconButton(onClick = { showAddUserForm = false }) {
                                    Icon(Icons.Default.ArrowBack, contentDescription = "Voltar", tint = primaryColor)
                                }
                                Text(
                                    text = "Criar Nova Conta",
                                    color = textColor,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            OutlinedTextField(
                                value = newName,
                                onValueChange = { newName = it },
                                label = { Text("Nome Completo", color = secondaryText) },
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(focusedTextColor = textColor, unfocusedTextColor = textColor, focusedBorderColor = primaryColor),
                                modifier = Modifier.fillMaxWidth()
                            )

                            OutlinedTextField(
                                value = newRole,
                                onValueChange = { newRole = it },
                                label = { Text("Função", color = secondaryText) },
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(focusedTextColor = textColor, unfocusedTextColor = textColor, focusedBorderColor = primaryColor),
                                modifier = Modifier.fillMaxWidth()
                            )

                            OutlinedTextField(
                                value = newEmail,
                                onValueChange = { newEmail = it },
                                label = { Text("E-mail", color = secondaryText) },
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(focusedTextColor = textColor, unfocusedTextColor = textColor, focusedBorderColor = primaryColor),
                                modifier = Modifier.fillMaxWidth()
                            )

                            Column {
                                Text("TIPO DE CONTA", color = primaryColor, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    listOf("OPER", "ADMIN").forEach { t ->
                                        val sel = newType == t
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(36.dp)
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(if (sel) primaryColor.copy(alpha = 0.2f) else innerDark)
                                                .border(1.dp, if (sel) primaryColor else dividerColor, RoundedCornerShape(6.dp))
                                                .clickable { newType = t },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(t, color = if (sel) primaryColor else textColor, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }

                            // Equipe Selector Dropdown (Admin Create Form)
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = "EQUIPE",
                                    color = primaryColor,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(44.dp)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(innerDark)
                                        .border(1.dp, dividerColor, RoundedCornerShape(6.dp))
                                        .clickable { newEquipeExpanded = true }
                                        .padding(horizontal = 12.dp),
                                    contentAlignment = Alignment.CenterStart
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = if (newEquipe.isEmpty()) "Selecione a Equipe" else newEquipe,
                                            color = if (newEquipe.isEmpty()) secondaryText else textColor,
                                            fontSize = 12.sp
                                        )
                                        Icon(
                                            imageVector = Icons.Default.ArrowDropDown,
                                            contentDescription = null,
                                            tint = primaryColor,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    
                                    DropdownMenu(
                                        expanded = newEquipeExpanded,
                                        onDismissRequest = { newEquipeExpanded = false },
                                        modifier = Modifier
                                            .fillMaxWidth(0.7f)
                                            .background(cardBackground)
                                            .border(1.dp, dividerColor, RoundedCornerShape(6.dp))
                                    ) {
                                        val options = listOf(
                                            "Equipe A Diurna",
                                            "Equipe B Noturna",
                                            "Equipe C Diurna",
                                            "Equipe D Noturna",
                                            "ADM Diurna"
                                        )
                                        options.forEach { option ->
                                            DropdownMenuItem(
                                                text = { Text(option, color = textColor, fontSize = 12.sp) },
                                                onClick = {
                                                    newEquipe = option
                                                    newEquipeExpanded = false
                                                    
                                                    // Auto-fill Técnico & Supervisor
                                                    when (option) {
                                                        "Equipe A Diurna" -> {
                                                            newTecnico = "Fernando"
                                                            newSupervisor = "Rodrigo"
                                                        }
                                                        "Equipe B Noturna" -> {
                                                            newTecnico = "Dileno"
                                                            newSupervisor = "Mota"
                                                        }
                                                        "Equipe C Diurna" -> {
                                                            newTecnico = "Bastos"
                                                            newSupervisor = "Sérgio"
                                                        }
                                                        "Equipe D Noturna" -> {
                                                            newTecnico = "Jeferson"
                                                            newSupervisor = "Adriano"
                                                        }
                                                        else -> {
                                                            newTecnico = ""
                                                            newSupervisor = ""
                                                        }
                                                    }
                                                }
                                            )
                                        }
                                    }
                                }
                            }

                            // Técnico (Técnico)
                            OutlinedTextField(
                                value = newTecnico,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Técnico (Automático)", color = secondaryText) },
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = textColor,
                                    unfocusedTextColor = textColor,
                                    focusedBorderColor = primaryColor,
                                    unfocusedBorderColor = dividerColor,
                                    focusedContainerColor = innerDark.copy(alpha = 0.3f),
                                    unfocusedContainerColor = innerDark.copy(alpha = 0.3f)
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )

                            // Supervisor
                            OutlinedTextField(
                                value = newSupervisor,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Supervisor (Automático)", color = secondaryText) },
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = textColor,
                                    unfocusedTextColor = textColor,
                                    focusedBorderColor = primaryColor,
                                    unfocusedBorderColor = dividerColor,
                                    focusedContainerColor = innerDark.copy(alpha = 0.3f),
                                    unfocusedContainerColor = innerDark.copy(alpha = 0.3f)
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )

                            OutlinedTextField(
                                value = newPassword,
                                onValueChange = { newPassword = it },
                                label = { Text("Senha", color = secondaryText) },
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(focusedTextColor = textColor, unfocusedTextColor = textColor, focusedBorderColor = primaryColor),
                                modifier = Modifier.fillMaxWidth()
                            )

                            OutlinedTextField(
                                value = newPin,
                                onValueChange = { if (it.length <= 4 && it.all { c -> c.isDigit() }) newPin = it },
                                label = { Text("PIN de Desbloqueio (4 dígitos)", color = secondaryText) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                colors = OutlinedTextFieldDefaults.colors(focusedTextColor = textColor, unfocusedTextColor = textColor, focusedBorderColor = primaryColor),
                                modifier = Modifier.fillMaxWidth()
                            )

                            if (dialogMsg.isNotEmpty()) {
                                Text(
                                    text = dialogMsg,
                                    color = if (isSuccessMsg) primaryColor else Color(0xFFFFB4AB),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }

                            Button(
                                onClick = {
                                    val newUser = User(
                                        name = newName.trim(),
                                        role = newRole.trim(),
                                        email = newEmail.trim(),
                                        accountType = newType,
                                        password = newPassword,
                                        pin = newPin,
                                        equipe = newEquipe,
                                        tecnico = newTecnico,
                                        supervisor = newSupervisor
                                    )
                                    viewModel.registerFromAdminUser(
                                        user = newUser,
                                        onSuccess = {
                                            dialogMsg = "Conta criada com sucesso!"
                                            isSuccessMsg = true
                                            showAddUserForm = false
                                        },
                                        onError = {
                                            dialogMsg = it
                                            isSuccessMsg = false
                                        }
                                    )
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = primaryColor),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("CRIAR USUÁRIO", color = Color(0xFF002204), fontWeight = FontWeight.Bold)
                            }
                        }
                    } else if (editingUser != null) {
                        val userToEdit = editingUser!!
                        var nameEd by remember { mutableStateOf(userToEdit.name) }
                        var roleEd by remember { mutableStateOf(userToEdit.role) }
                        var typeEd by remember { mutableStateOf(userToEdit.accountType) }
                        var passEd by remember { mutableStateOf(userToEdit.password) }
                        var pinEd by remember { mutableStateOf(userToEdit.pin) }
                        var equipeEd by remember { mutableStateOf(userToEdit.equipe) }
                        var tecnicoEd by remember { mutableStateOf(userToEdit.tecnico) }
                        var supervisorEd by remember { mutableStateOf(userToEdit.supervisor) }
                        var equipeExpandedEd by remember { mutableStateOf(false) }

                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconButton(onClick = { editingUser = null }) {
                                    Icon(Icons.Default.ArrowBack, contentDescription = "Voltar", tint = primaryColor)
                                }
                                Text(
                                    text = "Alterar Conta",
                                    color = textColor,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            OutlinedTextField(
                                value = nameEd,
                                onValueChange = { nameEd = it },
                                label = { Text("Nome Completo", color = secondaryText) },
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(focusedTextColor = textColor, unfocusedTextColor = textColor, focusedBorderColor = primaryColor),
                                modifier = Modifier.fillMaxWidth()
                            )

                            OutlinedTextField(
                                value = roleEd,
                                onValueChange = { roleEd = it },
                                label = { Text("Função", color = secondaryText) },
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(focusedTextColor = textColor, unfocusedTextColor = textColor, focusedBorderColor = primaryColor),
                                modifier = Modifier.fillMaxWidth()
                            )

                            Column {
                                Text("TIPO DE CONTA", color = primaryColor, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    listOf("OPER", "ADMIN").forEach { t ->
                                        val sel = typeEd == t
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(36.dp)
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(if (sel) primaryColor.copy(alpha = 0.2f) else innerDark)
                                                .border(1.dp, if (sel) primaryColor else dividerColor, RoundedCornerShape(6.dp))
                                                .clickable { typeEd = t },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(t, color = if (sel) primaryColor else textColor, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }

                            // Equipe Selector Dropdown (Admin Edit Form)
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = "EQUIPE",
                                    color = primaryColor,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(44.dp)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(innerDark)
                                        .border(1.dp, dividerColor, RoundedCornerShape(6.dp))
                                        .clickable { equipeExpandedEd = true }
                                        .padding(horizontal = 12.dp),
                                    contentAlignment = Alignment.CenterStart
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = if (equipeEd.isEmpty()) "Selecione a Equipe" else equipeEd,
                                            color = if (equipeEd.isEmpty()) secondaryText else textColor,
                                            fontSize = 12.sp
                                        )
                                        Icon(
                                            imageVector = Icons.Default.ArrowDropDown,
                                            contentDescription = null,
                                            tint = primaryColor,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    
                                    DropdownMenu(
                                        expanded = equipeExpandedEd,
                                        onDismissRequest = { equipeExpandedEd = false },
                                        modifier = Modifier
                                            .fillMaxWidth(0.7f)
                                            .background(cardBackground)
                                            .border(1.dp, dividerColor, RoundedCornerShape(6.dp))
                                    ) {
                                        val options = listOf(
                                            "Equipe A Diurna",
                                            "Equipe B Noturna",
                                            "Equipe C Diurna",
                                            "Equipe D Noturna",
                                            "ADM Diurna"
                                        )
                                        options.forEach { option ->
                                            DropdownMenuItem(
                                                text = { Text(option, color = textColor, fontSize = 12.sp) },
                                                onClick = {
                                                    equipeEd = option
                                                    equipeExpandedEd = false
                                                    
                                                    // Auto-fill Técnico & Supervisor
                                                    when (option) {
                                                        "Equipe A Diurna" -> {
                                                            tecnicoEd = "Fernando"
                                                            supervisorEd = "Rodrigo"
                                                        }
                                                        "Equipe B Noturna" -> {
                                                            tecnicoEd = "Dileno"
                                                            supervisorEd = "Mota"
                                                        }
                                                        "Equipe C Diurna" -> {
                                                            tecnicoEd = "Bastos"
                                                            supervisorEd = "Sérgio"
                                                        }
                                                        "Equipe D Noturna" -> {
                                                            tecnicoEd = "Jeferson"
                                                            supervisorEd = "Adriano"
                                                        }
                                                        else -> {
                                                            tecnicoEd = ""
                                                            supervisorEd = ""
                                                        }
                                                    }
                                                }
                                            )
                                        }
                                    }
                                }
                            }

                            // Técnico (Técnico)
                            OutlinedTextField(
                                value = tecnicoEd,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Técnico (Automático)", color = secondaryText) },
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = textColor,
                                    unfocusedTextColor = textColor,
                                    focusedBorderColor = primaryColor,
                                    unfocusedBorderColor = dividerColor,
                                    focusedContainerColor = innerDark.copy(alpha = 0.3f),
                                    unfocusedContainerColor = innerDark.copy(alpha = 0.3f)
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )

                            // Supervisor
                            OutlinedTextField(
                                value = supervisorEd,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Supervisor (Automático)", color = secondaryText) },
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = textColor,
                                    unfocusedTextColor = textColor,
                                    focusedBorderColor = primaryColor,
                                    unfocusedBorderColor = dividerColor,
                                    focusedContainerColor = innerDark.copy(alpha = 0.3f),
                                    unfocusedContainerColor = innerDark.copy(alpha = 0.3f)
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )

                            OutlinedTextField(
                                value = passEd,
                                onValueChange = { passEd = it },
                                label = { Text("Senha", color = secondaryText) },
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(focusedTextColor = textColor, unfocusedTextColor = textColor, focusedBorderColor = primaryColor),
                                modifier = Modifier.fillMaxWidth()
                            )

                            OutlinedTextField(
                                value = pinEd,
                                onValueChange = { if (it.length <= 4 && it.all { c -> c.isDigit() }) pinEd = it },
                                label = { Text("PIN (4 dígitos)", color = secondaryText) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                colors = OutlinedTextFieldDefaults.colors(focusedTextColor = textColor, unfocusedTextColor = textColor, focusedBorderColor = primaryColor),
                                modifier = Modifier.fillMaxWidth()
                            )

                            if (dialogMsg.isNotEmpty()) {
                                Text(
                                    text = dialogMsg,
                                    color = if (isSuccessMsg) primaryColor else Color(0xFFFFB4AB),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(11.dp)
                            ) {
                                Button(
                                    onClick = {
                                        val targetUpdated = userToEdit.copy(
                                            name = nameEd.trim(),
                                            role = roleEd.trim(),
                                            accountType = typeEd,
                                            password = passEd,
                                            pin = pinEd,
                                            equipe = equipeEd,
                                            tecnico = tecnicoEd,
                                            supervisor = supervisorEd
                                        )
                                        viewModel.updateUserData(
                                            user = targetUpdated,
                                            onSuccess = {
                                                dialogMsg = "Conta alterada com sucesso!"
                                                isSuccessMsg = true
                                                editingUser = null
                                            },
                                            onError = {
                                                dialogMsg = it
                                                isSuccessMsg = false
                                            }
                                        )
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = primaryColor),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("SALVAR", color = Color(0xFF002204), fontWeight = FontWeight.Bold)
                                }

                                Button(
                                    onClick = {
                                        viewModel.deleteUser(editingUser!!)
                                        editingUser = null
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFA8071A)),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.weight(1.5f)
                                ) {
                                    Text("EXCLUIR", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = onDismiss,
                colors = ButtonDefaults.textButtonColors(contentColor = primaryColor)
            ) {
                Text("Fechar")
            }
        },
        containerColor = cardBackground,
        shape = RoundedCornerShape(20.dp)
    )
}

@Composable
fun TabSelectionButton(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    primaryColor: Color,
    textColor: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .height(40.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(if (selected) primaryColor.copy(alpha = 0.15f) else Color.Transparent)
            .border(
                width = 1.dp,
                color = if (selected) primaryColor else Color(0x33FFFFFF),
                shape = RoundedCornerShape(8.dp)
            )
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = if (selected) primaryColor else textColor,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun HistoryLogDialog(
    viewModel: ScanViewModel,
    cardBackground: Color,
    dividerColor: Color,
    primaryColor: Color,
    secondaryText: Color,
    textColor: Color,
    innerDark: Color,
    onDismiss: () -> Unit
) {
    val allHistory by viewModel.allHistory.collectAsStateWithLifecycle()
    val moodIcons = listOf(
        Icons.Outlined.SentimentVeryDissatisfied,
        Icons.Outlined.SentimentDissatisfied,
        Icons.Outlined.SentimentNeutral,
        Icons.Outlined.SentimentSatisfied,
        Icons.Outlined.SentimentVerySatisfied
    )
    val moodColors = listOf(
        Color(0xFFE53935), // Red
        Color(0xFFFB8C00), // Orange
        Color(0xFFFDD835), // Yellow
        Color(0xFF7CB342), // Light Green
        Color(0xFF39FF14)  // Vibrant Neon Green
    )
    val moodLabels = listOf("Péssimo", "Ruim", "Normal", "Bom", "Excelente")

    val selectedRecordIds = remember { mutableStateOf(emptySet<Long>()) }

    LaunchedEffect(allHistory) {
        selectedRecordIds.value = allHistory.map { it.id }.toSet()
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = null,
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 550.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.History,
                            contentDescription = null,
                            tint = primaryColor,
                            modifier = Modifier.size(24.dp)
                        )
                        Text(
                            text = "Histórico de Leituras",
                            color = textColor,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Fechar",
                            tint = secondaryText
                        )
                    }
                }

                HorizontalDivider(color = dividerColor, thickness = 1.dp)

                // Selection toggle buttons
                if (allHistory.isNotEmpty()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Button(
                            onClick = {
                                selectedRecordIds.value = allHistory.map { it.id }.toSet()
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = primaryColor.copy(alpha = 0.15f),
                                contentColor = primaryColor
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f).height(38.dp)
                        ) {
                            Text("Marcar Todos", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = {
                                selectedRecordIds.value = emptySet()
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = innerDark,
                                contentColor = secondaryText
                            ),
                            border = BorderStroke(1.dp, dividerColor.copy(alpha = 0.3f)),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f).height(38.dp)
                        ) {
                            Text("Desmarcar Todos", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                if (allHistory.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Nenhum dia de trabalho registrado ainda.\n\nO histórico das suas leituras é salvo automaticamente sempre que você confirma a ação 'Zerar Tudo' no painel principal.",
                            color = secondaryText,
                            fontSize = 13.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(allHistory) { record ->
                            val isSelected = selectedRecordIds.value.contains(record.id)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        selectedRecordIds.value = if (isSelected) {
                                            selectedRecordIds.value - record.id
                                        } else {
                                            selectedRecordIds.value + record.id
                                        }
                                    },
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Checkbox(
                                    checked = isSelected,
                                    onCheckedChange = { checked ->
                                        selectedRecordIds.value = if (checked == true) {
                                            selectedRecordIds.value + record.id
                                        } else {
                                            selectedRecordIds.value - record.id
                                        }
                                    },
                                    colors = CheckboxDefaults.colors(
                                        checkedColor = primaryColor,
                                        uncheckedColor = secondaryText,
                                        checkmarkColor = Color(0xFF002204)
                                    )
                                )

                                Card(
                                    modifier = Modifier.weight(1f),
                                    colors = CardDefaults.cardColors(containerColor = innerDark),
                                    border = BorderStroke(1.dp, dividerColor.copy(alpha = 0.5f)),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = record.date,
                                                color = primaryColor,
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = record.operatorName.uppercase(),
                                                color = textColor,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Medium
                                            )
                                        }

                                        HorizontalDivider(color = dividerColor.copy(alpha = 0.2f), thickness = 0.5.dp)

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                                Text("META", color = secondaryText, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                                                Text(record.meta.toString(), color = textColor, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                            }
                                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                                Text("MASTER", color = secondaryText, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                                                Text(record.master.toString(), color = textColor, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                            }
                                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                                Text("LEITURAS", color = secondaryText, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                                                Text(record.totalScans.toString(), color = textColor, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                            }
                                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                                Text("ENTREGA", color = secondaryText, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                                                Text("%.1f%%".format(record.deliveryPercentage), color = primaryColor, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                            }
                                        }

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Timer,
                                                    contentDescription = null,
                                                    tint = secondaryText,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                                Text(
                                                    text = "Ativo: ${record.activeTime}",
                                                    color = textColor,
                                                    fontSize = 11.sp,
                                                    fontFamily = FontFamily.Monospace
                                                )
                                            }

                                            val idx = record.moodIndex.coerceIn(0, 4)
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Icon(
                                                    imageVector = moodIcons[idx],
                                                    contentDescription = moodLabels[idx],
                                                    tint = moodColors[idx],
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Text(
                                                    text = moodLabels[idx],
                                                    color = moodColors[idx],
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                if (allHistory.isNotEmpty()) {
                    val context = androidx.compose.ui.platform.LocalContext.current
                    val selectedHistory = allHistory.filter { selectedRecordIds.value.contains(it.id) }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        Button(
                            onClick = { com.example.util.PdfExporter.exportHistoryToPdf(context, selectedHistory) },
                            enabled = selectedHistory.isNotEmpty(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = primaryColor,
                                disabledContainerColor = primaryColor.copy(alpha = 0.3f)
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.testTag("export_pdf_button")
                        ) {
                            Icon(Icons.Default.Share, contentDescription = null, tint = Color(0xFF002204), modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Exportar Histórico (PDF)", color = Color(0xFF002204), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        },
        confirmButton = {},
        containerColor = cardBackground,
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.testTag("history_dialog")
    )
}
