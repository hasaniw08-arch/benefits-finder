package com.benefitsfinder.app.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.List
import androidx.compose.material.icons.outlined.LocalHospital
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.WorkspacePremium
import androidx.compose.ui.graphics.vector.ImageVector

fun BenefitCategory.icon(): ImageVector = when (this) {
    BenefitCategory.BENEFITS -> Icons.Outlined.List
    BenefitCategory.PAY -> Icons.Outlined.Payments
    BenefitCategory.COMPENSATION -> Icons.Outlined.WorkspacePremium
    BenefitCategory.MEDICAL -> Icons.Outlined.LocalHospital
}
