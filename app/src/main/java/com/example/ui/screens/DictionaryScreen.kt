package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.model.NativeLanguage
import com.example.domain.model.SurvivalPhrase
import com.example.ui.components.SpeakerButton
import com.example.ui.theme.BengaliFontFamily
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.KoreanFontFamily
import com.example.ui.theme.PrimaryBlue
import com.example.ui.theme.PrimaryBlueDeep
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RoyalViolet
import com.example.ui.theme.SoftEmeraldContainer
import com.example.ui.theme.SoftSkyContainer
import com.example.ui.theme.SoftVioletContainer
import com.example.ui.theme.SurfacePorcelain
import com.example.ui.theme.WarmAmber
import com.example.ui.theme.EmeraldForest
import com.example.ui.viewmodel.PhraseTypeFilter

private val DictionaryCategories = listOf(
    "All", "Greetings", "Food", "Shopping", "Transit", "Immigration", "Campus", "Emergency", "Numbers", "Custom",
)

@Composable
fun DictionaryScreen(
    searchQuery: String,
    selectedCategory: String,
    selectedPhraseType: PhraseTypeFilter,
    phrases: List<SurvivalPhrase>,
    totalPhrasesCount: Int,
    nativeLanguage: NativeLanguage,
    onSearchQueryChange: (String) -> Unit,
    onCategorySelect: (String) -> Unit,
    onPhraseTypeSelect: (PhraseTypeFilter) -> Unit,
    onSpeakKorean: (String, String, String) -> Unit,
    onSuggestWord: (String, String, String, String, String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var showSuggestDialog by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(PureWhite),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(SurfacePorcelain)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Trilingual Survival Dictionary",
                        style = MaterialTheme.typography.titleLarge,
                        color = InkPrimary,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "Search instantly across 한글 (Korean), English & বাংলা (Bengali)",
                        style = MaterialTheme.typography.bodyMedium,
                        fontFamily = BengaliFontFamily,
                        color = InkSecondary,
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                FilledTonalButton(
                    onClick = { showSuggestDialog = true },
                    modifier = Modifier.testTag("dictionary_add_phrase_button"),
                ) {
                    Icon(
                        imageVector = Icons.Default.AddCircleOutline,
                        contentDescription = "Add custom phrase",
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Add", fontWeight = FontWeight.SemiBold)
                }
            }
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchQueryChange,
                placeholder = { Text("Try '식당', 'খাবার', or 'Restaurant'…") },
                leadingIcon = {
                    Icon(Icons.Default.Search, contentDescription = "Search dictionary")
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchQueryChange("") }) {
                            Icon(Icons.Default.Clear, contentDescription = "Clear search")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .background(PureWhite, RoundedCornerShape(16.dp))
                    .testTag("dictionary_search_input"),
            )

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(DictionaryCategories) { category ->
                    FilterChip(
                        selected = selectedCategory == category,
                        onClick = { onCategorySelect(category) },
                        label = { Text(category) },
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                PhraseTypeFilter.entries.forEach { filter ->
                    FilterChip(
                        selected = selectedPhraseType == filter,
                        onClick = { onPhraseTypeSelect(filter) },
                        label = {
                            Text(
                                text = filter.label,
                                fontFamily = BengaliFontFamily,
                            )
                        },
                        modifier = Modifier.testTag("dict_type_${filter.name.lowercase()}"),
                    )
                }
            }
        }

        HorizontalDivider(color = BorderHairline)

        if (phrases.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center,
            ) {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = PureWhite),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, BorderHairline, RoundedCornerShape(22.dp)),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Default.Translate,
                            contentDescription = null,
                            tint = PrimaryBlueDeep,
                            modifier = Modifier.size(48.dp),
                        )
                        Text(
                            text = stringResource(R.string.no_phrases_found),
                            style = MaterialTheme.typography.titleLarge,
                            color = InkPrimary,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "Add '$searchQuery' to your offline dictionary & SRS deck with Gemini AI translation.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = InkSecondary,
                        )
                        Button(
                            onClick = { showSuggestDialog = true },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = PrimaryBlue,
                                contentColor = Color.White,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("suggest_word_button"),
                        ) {
                            Icon(Icons.Default.AddCircleOutline, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(stringResource(R.string.suggest_word), fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(118.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .border(1.dp, BorderHairline, RoundedCornerShape(18.dp)),
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_dictionary_campus),
                            contentDescription = "Korean phrasebook & campus dictionary banner",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.62f)),
                                    ),
                                ),
                        )
                        Text(
                            text = "${phrases.size} of $totalPhrasesCount • 20 Words & 20 Daily Sentences / Topic",
                            style = MaterialTheme.typography.titleSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(14.dp),
                        )
                    }
                }

                items(phrases, key = { it.id }) { phrase ->
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = PureWhite),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, BorderHairline, RoundedCornerShape(18.dp))
                            .testTag("dict_card_${phrase.id}"),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(50))
                                            .background(SoftSkyContainer)
                                            .padding(horizontal = 8.dp, vertical = 2.dp),
                                    ) {
                                        Text(
                                            text = phrase.category,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = PrimaryBlueDeep,
                                            fontWeight = FontWeight.SemiBold,
                                        )
                                    }
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(50))
                                            .background(
                                                if (phrase.isSentence) SoftVioletContainer else SoftEmeraldContainer,
                                            )
                                            .padding(horizontal = 8.dp, vertical = 2.dp),
                                    ) {
                                        Text(
                                            text = if (phrase.isSentence) "Sentence • বাক্য" else "Word • শব্দ",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontFamily = BengaliFontFamily,
                                            color = if (phrase.isSentence) RoyalViolet else EmeraldForest,
                                            fontWeight = FontWeight.SemiBold,
                                        )
                                    }
                                    Text(
                                        text = phrase.romanization,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = InkSecondary,
                                    )
                                }

                                Text(
                                    text = phrase.hangul,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontFamily = KoreanFontFamily,
                                    color = InkPrimary,
                                    fontWeight = FontWeight.Bold,
                                )

                                // Side-by-side English & Bengali meaning (REQ-6.2)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "EN",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = PrimaryBlueDeep,
                                            fontWeight = FontWeight.Bold,
                                        )
                                        Text(
                                            text = phrase.english,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = InkPrimary,
                                            fontWeight = if (nativeLanguage == NativeLanguage.EN) FontWeight.SemiBold else FontWeight.Normal,
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "বাংলা",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontFamily = BengaliFontFamily,
                                            color = WarmAmber,
                                            fontWeight = FontWeight.Bold,
                                        )
                                        Text(
                                            text = phrase.bengali,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontFamily = BengaliFontFamily,
                                            color = WarmAmber,
                                            fontWeight = if (nativeLanguage == NativeLanguage.BN) FontWeight.SemiBold else FontWeight.Medium,
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            SpeakerButton(
                                onClick = {
                                    onSpeakKorean(phrase.hangul, phrase.english, phrase.bengali)
                                },
                            )
                        }
                    }
                }
            }
        }
    }

    if (showSuggestDialog) {
        SuggestWordDialog(
            initialQuery = searchQuery,
            onDismiss = { showSuggestDialog = false },
            onSubmit = { raw, hangul, en, bn, cat ->
                onSuggestWord(raw, hangul, en, bn, cat)
                showSuggestDialog = false
            },
        )
    }
}

@Composable
private fun SuggestWordDialog(
    initialQuery: String,
    onDismiss: () -> Unit,
    onSubmit: (String, String, String, String, String) -> Unit,
) {
    var rawQuery by remember { mutableStateOf(initialQuery) }
    var hangul by remember { mutableStateOf("") }
    var english by remember { mutableStateOf("") }
    var bengali by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("Custom") }
    val selectableCategories = remember {
        DictionaryCategories.filter { it != "All" }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PureWhite,
        title = { Text("Suggest Survival Phrase", color = InkPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Enter a phrase in any language to auto-translate via Gemini AI, or fill all 3 fields manually:",
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkSecondary,
                )
                OutlinedTextField(
                    value = rawQuery,
                    onValueChange = { rawQuery = it },
                    label = { Text("Word or Phrase (AI Auto-Translate)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("suggest_raw_input"),
                )
                OutlinedTextField(
                    value = hangul,
                    onValueChange = { hangul = it },
                    label = { Text("Korean (한글) — Optional") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("suggest_hangul_input"),
                )
                OutlinedTextField(
                    value = english,
                    onValueChange = { english = it },
                    label = { Text("English — Optional") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("suggest_english_input"),
                )
                OutlinedTextField(
                    value = bengali,
                    onValueChange = { bengali = it },
                    label = { Text("Bengali (বাংলা) — Optional") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("suggest_bengali_input"),
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(selectableCategories) { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            label = { Text(cat) },
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSubmit(rawQuery, hangul, english, bengali, selectedCategory) },
                enabled = rawQuery.isNotBlank() || (hangul.isNotBlank() && english.isNotBlank() && bengali.isNotBlank()),
                colors = ButtonDefaults.buttonColors(
                    containerColor = PrimaryBlue,
                    contentColor = Color.White,
                ),
                modifier = Modifier.testTag("suggest_save_button"),
            ) {
                Text("Save Phrase")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
    )
}
