package com.outstanding.essencesuperalarm.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.outstanding.essencesuperalarm.data.model.ScanObjectDefaults
import com.outstanding.essencesuperalarm.data.model.ScanObjectItem
import com.outstanding.essencesuperalarm.ui.theme.LocalAppPalette
import com.outstanding.essencesuperalarm.ui.theme.NothingBorder
import com.outstanding.essencesuperalarm.ui.theme.NothingCardBg
import com.outstanding.essencesuperalarm.ui.theme.NothingDarkSurface
import com.outstanding.essencesuperalarm.ui.theme.NothingRedAccent
import com.outstanding.essencesuperalarm.ui.theme.NothingTextSecondary
import com.outstanding.essencesuperalarm.ui.theme.NothingTextWhite

private val StringListSaver = listSaver<List<String>, String>(
    save = { it },
    restore = { it.toList() },
)

@Composable
fun ObjectScanSelectScreen(
    currentSelectedObjects: List<String>,
    currentSavePhotoToGallery: Boolean = false,
    onObjectsSelected: (List<String>, Boolean) -> Unit,
    onBackClicked: () -> Unit,
) {
    val initialSelection = currentSelectedObjects
        .map { it.trim() }
        .filter { it.isNotEmpty() }
        .distinctBy { it.lowercase() }
        .ifEmpty { listOf("Coffee") }

    var selectedItems by rememberSaveable(stateSaver = StringListSaver) {
        mutableStateOf(initialSelection)
    }
    var savePhotoToGallery by rememberSaveable { mutableStateOf(currentSavePhotoToGallery) }
    var showPreviewTest by rememberSaveable { mutableStateOf(false) }

    if (showPreviewTest) {
        ObjectScanPreviewScreen(
            targetObjects = selectedItems,
            savePhotoToGallery = savePhotoToGallery,
            onSavePhotoToggle = { savePhotoToGallery = it },
            onBackToObjectScan = { showPreviewTest = false },
        )
        return
    }

    val palette = LocalAppPalette.current

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = palette.screenBackground,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .padding(16.dp),
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                IconButton(onClick = onBackClicked) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = NothingTextWhite,
                    )
                }
                Text(
                    text = "Object Scan",
                    color = NothingTextWhite,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                )
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(NothingCardBg)
                        .border(1.dp, NothingRedAccent.copy(alpha = 0.7f), RoundedCornerShape(10.dp))
                        .clickable { showPreviewTest = true }
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Default.CameraAlt,
                        contentDescription = "Preview object tracking",
                        tint = NothingRedAccent,
                        modifier = Modifier.size(14.dp),
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = "PREVIEW",
                        color = NothingTextWhite,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "Select 1 or more objects\nto be used for the mission",
                color = NothingTextWhite,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                lineHeight = 28.sp,
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = if (selectedItems.size == 1) {
                    "Tap more objects to randomize. When the alarm rings, scan the chosen object."
                } else {
                    "When the alarm rings, one of your ${selectedItems.size} selected objects will be chosen randomly."
                },
                color = NothingTextSecondary,
                fontSize = 13.sp,
                lineHeight = 18.sp,
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Compact Selection Summary Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(NothingDarkSurface)
                    .border(1.dp, NothingBorder, RoundedCornerShape(12.dp))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = if (selectedItems.size == 1) {
                        "SELECTED: ${selectedItems.first().uppercase()}"
                    } else {
                        "${selectedItems.size} SELECTED (RANDOM): ${selectedItems.joinToString(", ")}"
                    },
                    color = NothingRedAccent,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )

                if (selectedItems.size > 1) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "KEEP 1",
                        color = NothingTextSecondary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .clickable {
                                selectedItems = listOf(selectedItems.first())
                            }
                            .padding(horizontal = 6.dp, vertical = 2.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 3-Column Grid of Objects (Multi-select)
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(ScanObjectDefaults.objects) { objItem ->
                    val isSelected = selectedItems.any {
                        it.equals(objItem.name, ignoreCase = true) ||
                            it.equals(objItem.id, ignoreCase = true)
                    }

                    ObjectScanCard(
                        item = objItem,
                        isSelected = isSelected,
                        onClick = {
                            selectedItems = if (isSelected) {
                                // Keep at least 1 object selected
                                if (selectedItems.size > 1) {
                                    selectedItems.filterNot {
                                        it.equals(objItem.name, ignoreCase = true) ||
                                            it.equals(objItem.id, ignoreCase = true)
                                    }
                                } else {
                                    selectedItems
                                }
                            } else {
                                selectedItems + objItem.name
                            }
                        },
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Save Photo to Gallery Toggle Card (On / Off)
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { savePhotoToGallery = !savePhotoToGallery },
                colors = CardDefaults.cardColors(containerColor = NothingDarkSurface),
                shape = RoundedCornerShape(16.dp),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f),
                    ) {
                        Icon(
                            imageVector = Icons.Default.PhotoLibrary,
                            contentDescription = null,
                            tint = if (savePhotoToGallery) NothingRedAccent else NothingTextSecondary,
                            modifier = Modifier.size(22.dp),
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Save Photo to Gallery",
                                color = NothingTextWhite,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Text(
                                text = if (savePhotoToGallery) {
                                    "ON • Saves captured object photo to Pictures"
                                } else {
                                    "OFF • Scan without saving photos"
                                },
                                color = NothingTextSecondary,
                                fontSize = 12.sp,
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Switch(
                        checked = savePhotoToGallery,
                        onCheckedChange = { savePhotoToGallery = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = NothingTextWhite,
                            checkedTrackColor = NothingRedAccent,
                            uncheckedThumbColor = NothingTextSecondary,
                            uncheckedTrackColor = NothingCardBg,
                        ),
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Save Button
            Button(
                onClick = { onObjectsSelected(selectedItems, savePhotoToGallery) },
                colors = ButtonDefaults.buttonColors(containerColor = NothingCardBg),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(16.dp),
            ) {
                Text(
                    text = if (selectedItems.size == 1) {
                        "Save"
                    } else {
                        "Save (${selectedItems.size} Objects • Random)"
                    },
                    color = NothingTextWhite,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}

@Composable
fun ObjectScanCard(
    item: ScanObjectItem,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(120.dp)
            .clip(RoundedCornerShape(20.dp))
            .clickable { onClick() }
            .then(
                if (isSelected) Modifier.border(2.dp, NothingRedAccent, RoundedCornerShape(20.dp))
                else Modifier,
            ),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) NothingDarkSurface else NothingCardBg,
        ),
        shape = RoundedCornerShape(20.dp),
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            if (isSelected) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = "Selected",
                    tint = NothingRedAccent,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                        .size(18.dp),
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Box(
                    modifier = Modifier.size(50.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = item.emoji,
                        fontSize = 36.sp,
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = item.name,
                    color = if (isSelected) NothingRedAccent else NothingTextWhite,
                    fontSize = 14.sp,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
