package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.HomeWork
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.BiharDistrict
import com.example.data.BiharLandData
import com.example.data.ServiceKind
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.roundToLong

fun formatInr(amount: Double): String {
    val rounded = amount.roundToLong()
    val formatter = NumberFormat.getNumberInstance(Locale("en", "IN"))
    return "₹${formatter.format(rounded)}"
}

fun formatDecimal(value: Double, decimals: Int = 2): String {
    if (value.isNaN() || value.isInfinite()) return "0"
    return String.format(Locale.US, "%.${decimals}f", value).trimEnd('0').trimEnd('.')
}

fun serviceIcon(kind: ServiceKind): ImageVector = when (kind) {
    ServiceKind.PANJI_II -> Icons.Filled.Description
    ServiceKind.APNA_KHATA -> Icons.Filled.Map
    ServiceKind.DAKHIL_KHARIJ -> Icons.Filled.SwapHoriz
    ServiceKind.REGISTRY_ONLINE -> Icons.Filled.Gavel
    ServiceKind.PLOT_BUY_SELL -> Icons.Filled.HomeWork
    ServiceKind.BHU_LAGAN -> Icons.Filled.Payments
    ServiceKind.BHU_NAKSHA -> Icons.Filled.LocationOn
    ServiceKind.PARIMARJAN -> Icons.Filled.EditNote
    ServiceKind.LPC_ONLINE -> Icons.Filled.AccountBalance
    ServiceKind.RERA_BIHAR -> Icons.Filled.VerifiedUser
}

@Composable
fun DisclaimerDialog(
    isHindi: Boolean,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Filled.Info,
                contentDescription = stringResource(R.string.cd_disclaimer_info),
                tint = MaterialTheme.colorScheme.primary
            )
        },
        title = {
            Text(
                text = stringResource(
                    if (isHindi) R.string.disclaimer_title_hi else R.string.disclaimer_title_en
                ),
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = stringResource(
                        if (isHindi) R.string.disclaimer_body_hi else R.string.disclaimer_body_en
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = if (isHindi) "आधिकारिक स्रोत (Official Portals):" else "Official Public Sources:",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text("• biharbhumi.bihar.gov.in", style = MaterialTheme.typography.bodySmall)
                        Text("• bhumijankari.bihar.gov.in", style = MaterialTheme.typography.bodySmall)
                        Text("• bhulagan.bihar.gov.in", style = MaterialTheme.typography.bodySmall)
                        Text("• bhunaksha.bihar.gov.in", style = MaterialTheme.typography.bodySmall)
                        Text("• rera.bihar.gov.in", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("disclaimer_ok_button")
            ) {
                Text(if (isHindi) "समझ गया" else "Got It")
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DistrictPickerBottomSheet(
    isHindi: Boolean,
    selectedDistrict: BiharDistrict,
    onSelect: (BiharDistrict) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var query by remember { mutableStateOf("") }

    val filtered = remember(query) {
        if (query.isBlank()) {
            BiharLandData.biharDistricts
        } else {
            val q = query.trim().lowercase()
            BiharLandData.biharDistricts.filter {
                it.nameEn.lowercase().contains(q) ||
                    it.nameHi.contains(q) ||
                    it.divisionEn.lowercase().contains(q) ||
                    it.divisionHi.contains(q)
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp)
        ) {
            Text(
                text = if (isHindi) "अपना बिहार जिला चुनें (38 जिले)" else "Select Your Bihar District (38 Districts)",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = if (isHindi) {
                    "जिला चुनने पर भूमि कैलकुलेटर में स्थानीय लग्गी अपने-आप सेट हो जाएगी।"
                } else {
                    "Selecting your district auto-configures the local Laggi size for land conversion."
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("district_search_input"),
                singleLine = true,
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                placeholder = {
                    Text(if (isHindi) "जिला या प्रमंडल खोजें (जैसे पटना, गया)..." else "Search district or division...")
                },
                shape = RoundedCornerShape(14.dp)
            )
            Spacer(modifier = Modifier.height(12.dp))
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 420.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                items(filtered, key = { it.id }) { district ->
                    val isSelected = district.id == selectedDistrict.id
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (isSelected) MaterialTheme.colorScheme.primaryContainer
                                else MaterialTheme.colorScheme.surface
                            )
                            .clickable {
                                onSelect(district)
                                onDismiss()
                            }
                            .padding(horizontal = 14.dp, vertical = 12.dp)
                            .testTag("district_item_${district.id}"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(
                                    if (isSelected) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.surfaceVariant
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.LocationOn,
                                contentDescription = null,
                                tint = if (isSelected) MaterialTheme.colorScheme.onPrimary
                                else MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isHindi) "${district.nameHi} (${district.nameEn})" else "${district.nameEn} (${district.nameHi})",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer
                                else MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (isHindi) {
                                    "${district.divisionHi} • प्रचलित लग्गी: ${formatDecimal(district.commonLaggiHaath)} हाथ"
                                } else {
                                    "${district.divisionEn} • Common Laggi: ${formatDecimal(district.commonLaggiHaath)} Haath"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary
                            )
                        }
                    }
                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                    )
                }
            }
        }
    }
}
